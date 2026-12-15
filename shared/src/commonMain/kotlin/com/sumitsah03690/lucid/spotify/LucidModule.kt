package com.sumitsah03690.lucid.spotify

import org.jetbrains.compose.resources.getString
import kotlinx.serialization.json.Json
import com.metrolist.shared.generated.resources.lucid_mix_unplayed_likes
import com.metrolist.shared.generated.resources.lucid_mix_of_artist
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.db.historySongStatistics
import com.sumitsah03690.lucid.spotify.library.playableTrack
import com.sumitsah03690.lucid.spotify.library.SpotifyCollectionType
import com.sumitsah03690.lucid.spotify.library.SpotifyMixTitles
import com.sumitsah03690.lucid.spotify.library.PlayedSong
import com.metrolist.shared.db.historyArtistStatistics
import com.metrolist.shared.db.MusicDatabase
import com.sumitsah03690.lucid.spotify.library.rankListenedArtists
import com.sumitsah03690.lucid.spotify.library.comparable
import com.sumitsah03690.lucid.spotify.library.SpotifyFromListening
import androidx.compose.runtime.snapshotFlow
import com.sumitsah03690.lucid.db.LucidDatabase
import com.sumitsah03690.lucid.db.SpotifyLikeDao
import com.sumitsah03690.lucid.db.SpotifyMatchDao
import com.sumitsah03690.lucid.db.buildLucidDatabase
import com.sumitsah03690.lucid.migration.adoptLegacySpotifySession
import com.sumitsah03690.lucid.spotify.download.SongDownloads
import com.sumitsah03690.lucid.spotify.download.SpotifyDownloads
import com.sumitsah03690.lucid.spotify.download.SpotifyKeptDownloads
import com.sumitsah03690.lucid.spotify.library.SessionSpotifyLibrary
import com.sumitsah03690.lucid.spotify.library.SpotifyCollectionActions
import com.sumitsah03690.lucid.spotify.library.SpotifyInAuto
import com.sumitsah03690.lucid.spotify.library.SessionSpotifyPlaylists
import com.sumitsah03690.lucid.spotify.library.SpotifyInHome
import com.sumitsah03690.lucid.spotify.library.SpotifyInLibrary
import com.sumitsah03690.lucid.spotify.library.SpotifyInSearch
import com.sumitsah03690.lucid.spotify.library.SpotifyLibrary
import com.sumitsah03690.lucid.spotify.library.SpotifyLibraryStore
import com.sumitsah03690.lucid.spotify.library.SpotifyPlaylistEditor
import com.sumitsah03690.lucid.spotify.library.SpotifyPlaylistPicker
import com.sumitsah03690.lucid.spotify.library.SpotifyPlaylistRemote
import com.sumitsah03690.lucid.spotify.likes.SessionSpotifyLikes
import com.sumitsah03690.lucid.spotify.likes.SongLikeStateLikes
import com.sumitsah03690.lucid.spotify.likes.SpotifyLikeSync
import com.sumitsah03690.lucid.spotify.likes.SpotifyLikedOrder
import com.sumitsah03690.lucid.spotify.match.SearchScope
import com.sumitsah03690.lucid.spotify.playback.ManualMatchBackup
import com.sumitsah03690.lucid.spotify.playback.SpotifyPlayback
import com.sumitsah03690.lucid.spotify.library.queueSourceContent
import com.sumitsah03690.lucid.spotify.playback.SpotifyQueueMemory
import com.sumitsah03690.lucid.spotify.playback.SpotifyQueuePlayback
import com.sumitsah03690.lucid.db.LocalSongDao
import com.sumitsah03690.lucid.local.LocalCoverFiles
import com.sumitsah03690.lucid.local.LocalCovers
import com.sumitsah03690.lucid.local.LocalFiles
import com.sumitsah03690.lucid.local.LocalFilesStore
import com.sumitsah03690.lucid.local.SpotifyPlaylistLocalSongs
import com.sumitsah03690.lucid.spotify.playback.SpotifyQueueTarget
import com.sumitsah03690.lucid.spotify.playback.SpotifyTrackResolver
import com.sumitsah03690.lucid.spotify.playback.SpotifyVersionPicker
import com.sumitsah03690.lucid.spotify.ui.SpotifySignInWindow
import com.metrolist.shared.model.SearchFilter
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.network.createHttpClient
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.state.GlobalYouTubeRepository
import com.metrolist.shared.youtube.logging.YtLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.core.scope.Scope
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.mp.KoinPlatform
import kotlin.time.Clock

/**
 * Everything Lucid registers, the same on every platform. [queueTarget] is the platform player behind a
 * [com.sumitsah03690.lucid.spotify.playback.PlayerQueueTarget], built on the scope the feeder runs on; [onLogout] lets a
 * platform drop Spotify clients it keeps alive outside the session owner. [songDownloads] is the platform's own
 * download queue; without it Spotify tracks cannot be downloaded there. [downloadedSongIds] are the songs it holds.
 * [localFiles] is the device's music collection, where the platform has one Lucid can read; [localCoverFiles]
 * is where it keeps the pictures picked as covers for those songs. [signInWindow] is the platform's login
 * window, for a host that leaves the sign-in to Lucid instead of passing its own to the settings.
 */
fun lucidModule(
    queueTarget: Scope.(CoroutineScope) -> SpotifyQueueTarget,
    onLogout: () -> Unit = {},
    songDownloads: (Scope.() -> SongDownloads)? = null,
    downloadedSongIds: (Scope.() -> Flow<Set<String>>)? = null,
    localFiles: (Scope.() -> LocalFiles)? = null,
    localCoverFiles: (Scope.() -> LocalCoverFiles)? = null,
    signInWindow: SpotifySignInWindow? = null,
): Module =
    module {
        if (signInWindow != null) single { signInWindow }
        single<LocalSongDao> { get<LucidDatabase>().localSongDao() }
        single { LocalCovers(get(), localCoverFiles?.invoke(this), CoroutineScope(SupervisorJob() + Dispatchers.Default)) }
        single { SpotifyPlaylistLocalSongs(get(), get()) }
        single { LocalFilesStore(localFiles?.invoke(this), get(), CoroutineScope(SupervisorJob() + Dispatchers.Default)) }
        single<LucidDatabase> { buildLucidDatabase() }
        single<SpotifyMatchDao> { get<LucidDatabase>().spotifyMatchDao() }
        single {
            val settings = Settings.shared
            SpotifySessionOwner(
                http = createHttpClient(),
                scope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
                loadSession = { settings.spotifySession },
                saveSession = { settings.spotifySession = it },
                loadAccount = { settings.lucidSpotifyAccount },
                saveAccount = { settings.lucidSpotifyAccount = it },
                loadHashes = { settings.lucidSpotifyHashes.ifBlank { null } },
                saveHashes = { settings.lucidSpotifyHashes = it },
                onLogout = onLogout,
                logger = { YtLogger.d("LucidSpotify", it) },
            )
        } bind SpotifyConnection::class
        single {
            ManualMatchBackup(
                dao = get(),
                load = { Settings.shared.lucidManualMatches },
                save = { Settings.shared.lucidManualMatches = it },
                now = { Clock.System.now().toEpochMilliseconds() },
            )
        }
        single {
            val backup = get<ManualMatchBackup>()
            SpotifyTrackResolver(
                dao = get(),
                search = { step ->
                    GlobalYouTubeRepository.instance
                        .searchFiltered(
                            step.text,
                            if (step.scope == SearchScope.SONGS) SearchFilter.SONG else SearchFilter.VIDEO,
                            allowOfflineFallback = false,
                        ).items
                        .filterIsInstance<SongItem>()
                },
                songsById = { GlobalYouTubeRepository.instance.getSongsMetadata(it) },
                scope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
                now = { Clock.System.now().toEpochMilliseconds() },
                onManualChange = backup::changed,
            )
        }
        single<SpotifyLibrary> { SessionSpotifyLibrary(get()) }
        single {
            SpotifyLibraryStore(get(), get(), CoroutineScope(SupervisorJob() + Dispatchers.Default), mixes = { id -> get<SpotifyFromListening>().mix(id) })
        }
        single { SpotifyInAuto(get(), getOrNull(), get<SpotifySessionOwner>()) }
        single { SpotifyInLibrary(CoroutineScope(SupervisorJob() + Dispatchers.Default), get(), get()) }
        single {
            val owner = get<SpotifySessionOwner>()
            val database = getOrNull<MusicDatabase>()
            SpotifyFromListening(
                listened = {
                    val now = Clock.System.now().toEpochMilliseconds()

                    suspend fun listenedSince(days: Int) =
                        database
                            ?.historyArtistStatistics(now - days * DAY_MILLIS, now)
                            .orEmpty()
                            .groupBy({ it.name }, { it.playTimeMs })
                            .mapValues { it.value.sum() }
                    rankListenedArtists(recent = listenedSince(RECENT_LISTENING_DAYS), longer = listenedSince(LISTENING_DAYS))
                },
                // Spotify's first artists for the name; the one written the same way is the one meant.
                findArtist = { name -> owner.call { search(name, limit = ARTIST_LOOKUP_RESULTS).artists.items.firstOrNull { it.name.comparable() == name.comparable() } } },
                artist = { id -> owner.call { artist(id) } },
                // An album and not a single of that name, by that artist among others.
                findAlbum = { name, artist ->
                    owner.call {
                        search("$name $artist", limit = ARTIST_LOOKUP_RESULTS).albums.items.firstOrNull { album ->
                            album.type == "album" && album.name.comparable() == name.comparable() && album.artists.any { it.name.comparable() == artist.comparable() }
                        }
                    }
                },
                now = { Clock.System.now().toEpochMilliseconds() },
                logger = { YtLogger.d("LucidSpotify", it) },
                played = {
                    val now = Clock.System.now().toEpochMilliseconds()
                    database?.historySongStatistics(now - LISTENING_DAYS * DAY_MILLIS, now).orEmpty().map { song ->
                        // The names as they were when the song was played, else as the library has them, in one text.
                        val artists = song.artistNamesJson?.let { runCatching { Json.decodeFromString<List<String>>(it) }.getOrNull() } ?: song.artists.split(",")
                        PlayedSong(song.title, artists.map(String::trim).filter(String::isNotBlank), song.album, song.playCount)
                    }
                },
                likedTracks = { atMost ->
                    val liked = get<SpotifyLibraryStore>().collection(SpotifyCollectionType.LIKED, "").tracks
                    while (liked.state.value.items.size < atMost && !liked.state.value.complete && liked.next()) Unit
                    liked.state.value.items.mapNotNull { it.playableTrack }.take(atMost)
                },
                // Played here: the track was matched to a song, and that song is in the listening history.
                playedHere = { tracks ->
                    val heard = database?.historySongStatistics(0, Clock.System.now().toEpochMilliseconds()).orEmpty().mapTo(hashSetOf()) { it.songId }
                    get<SpotifyMatchDao>().getAll(tracks.map { it.id }).filter { it.youtubeId in heard }.mapTo(hashSetOf()) { it.spotifyId }
                },
                titles =
                    SpotifyMixTitles(
                        unplayedLikes = { getString(Res.string.lucid_mix_unplayed_likes) },
                        ofArtist = { artist -> getString(Res.string.lucid_mix_of_artist, artist) },
                    ),
            )
        }
        single {
            val owner = get<SpotifySessionOwner>()
            SpotifyInHome(
                scope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
                connection = owner,
                enabled = snapshotFlow { Settings.shared.lucidSpotifyOnHome },
                home = { owner.call { home() } },
                newReleases = { owner.call { newReleases().items } },
                categories = { owner.call { musicCategories() } },
                browse = { uri -> owner.call { browsePage(uri) } },
                fromListening = { if (Settings.shared.lucidHomeFromListening) get<SpotifyFromListening>().shelves() else emptyList() },
            )
        }
        single {
            val owner = get<SpotifySessionOwner>()
            SpotifyInSearch(
                scope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
                connection = owner,
                find = { query, offset -> owner.call { search(query, offset) } },
                playback = getOrNull(),
            )
        }
        single<SpotifyLikeDao> { get<LucidDatabase>().spotifyLikeDao() }
        single {
            val store = get<SpotifyLibraryStore>()
            SpotifyLikeSync(
                dao = get(),
                matches = get(),
                remote = SessionSpotifyLikes(get()),
                resolver = get(),
                local = SongLikeStateLikes,
                connection = get<SpotifySessionOwner>(),
                settings = { Settings.shared },
                scope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
                now = { Clock.System.now().toEpochMilliseconds() },
                onSpotifyChanged = store::likedSongsChanged,
                logger = { YtLogger.d("LucidSpotify", it) },
                onLikeOrder = SpotifyLikedOrder::update,
            )
        }
        single<SpotifyPlaylistRemote> { SessionSpotifyPlaylists(get()) }
        // On its own scope, so an edit is sent even when the screen that made it has closed.
        single { SpotifyPlaylistEditor(get(), get(), get(), CoroutineScope(SupervisorJob() + Dispatchers.Default)) }
        single {
            SpotifyPlaylistPicker(
                store = get(),
                editor = get(),
                remote = get(),
                connection = get(),
                findOnSpotify = get<SpotifyLikeSync>()::spotifyTrackFor,
                localSongs = get(),
                scope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
            )
        }
        // The like sync runs from app start on every platform; it is built off the main thread, as it opens the session and the database.
        single(named("lucidLikeSyncStart"), createdAtStart = true) {
            CoroutineScope(Dispatchers.Default).launch { get<SpotifyLikeSync>().start() }
        }
        // After a restore the settings hold the user's own version choices and lucid.db does not: bring them in.
        single(named("lucidManualMatchesStart"), createdAtStart = true) {
            CoroutineScope(Dispatchers.Default).launch { get<ManualMatchBackup>().restore() }
        }
        // An update from the pre-KMP app: its cookie waits in the encrypted store until Spotify has answered for it.
        single(named("lucidLegacySessionStart"), createdAtStart = true) {
            CoroutineScope(Dispatchers.Default).launch { adoptLegacySpotifySession(get(), Settings.shared) }
        }
        // Created on first use, so nothing here touches the player until a Spotify track list is opened.
        // The feeder and its target share one main-thread scope: that is what keeps their queue edits in order.
        if (songDownloads != null) single { SpotifyDownloads(get(), songDownloads(), downloadedSongIds?.invoke(this) ?: flowOf(emptySet())) }
        if (songDownloads != null) {
            single {
                SpotifyKeptDownloads(
                    store = get(),
                    downloads = get(),
                    connection = get(),
                    settings = { Settings.shared },
                    scope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
                    logger = { YtLogger.d("LucidSpotify", it) },
                )
            }
            single(named("lucidKeptDownloadsStart"), createdAtStart = true) { get<SpotifyKeptDownloads>().start() }
        }
        single { SpotifyVersionPicker(get(), CoroutineScope(SupervisorJob() + Dispatchers.Default)) }
        // The player is driven from the main thread, as from the screens.
        single { SpotifyCollectionActions(get(), getOrNull(), getOrNull(), CoroutineScope(SupervisorJob() + Dispatchers.Main)) }
        single {
            val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
            val store = get<SpotifyLibraryStore>()
            val connection = get<SpotifyConnection>()
            val localSongs = get<SpotifyPlaylistLocalSongs>()
            val memory =
                SpotifyQueueMemory(
                    read = { Settings.shared.lucidSpotifyQueueSource },
                    write = { Settings.shared.lucidSpotifyQueueSource = it },
                    content = { source ->
                        // At the start of the app the session is still being checked: asking before would only fail.
                        connection.state.first { it is SpotifyConnectionState.Connected }
                        store.queueSourceContent(source) { localSongs.songs(it).first() }
                    },
                )
            SpotifyQueuePlayback(get(), queueTarget(scope), scope, memory = memory)
        } bind SpotifyPlayback::class
        // A queue of a Spotify list the app was closed on is gone on with. Only then: otherwise nothing here
        // touches the player before a Spotify track list is opened.
        single(named("lucidQueueResumeStart"), createdAtStart = true) {
            if (Settings.shared.lucidSpotifyQueueSource.isNotBlank()) CoroutineScope(Dispatchers.Main).launch { get<SpotifyQueuePlayback>().resume() }
        }
    }

/** Where upstream's playlist import saves the shared session instead of writing the setting itself. */
fun saveSpotifyGuestSession(value: String) = KoinPlatform.getKoin().get<SpotifySessionOwner>().saveFromGuest(value)

private const val DAY_MILLIS = 24L * 60 * 60 * 1000

/** The two windows of the listening history the home rows are made from, see [rankListenedArtists]. */
private const val RECENT_LISTENING_DAYS = 14
private const val LISTENING_DAYS = 90

/** How many of Spotify's artists for a name are looked at to find the one written the same way. */
private const val ARTIST_LOOKUP_RESULTS = 5
