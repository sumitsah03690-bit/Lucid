package com.sumitsah03690.lucid.spotify.library

import com.sumitsah03690.lucid.spotify.SpotifyAlbum
import com.sumitsah03690.lucid.spotify.SpotifyArtist
import com.sumitsah03690.lucid.spotify.SpotifyArtistOverview
import com.sumitsah03690.lucid.spotify.SpotifyLibraryItem
import com.sumitsah03690.lucid.spotify.SpotifyPage
import com.sumitsah03690.lucid.spotify.SpotifyPlaylistPage
import com.sumitsah03690.lucid.spotify.SpotifyTrackItem
import kotlinx.serialization.Serializable

/**
 * What shared screens may read from the user's Spotify account. Every call throws a
 * [com.sumitsah03690.lucid.spotify.SpotifyError].
 */
interface SpotifyLibrary {
    /** One level of the playlist tree: the root when [folderUri] is null, else the children of that folder. */
    suspend fun playlists(
        folderUri: String?,
        offset: Int,
    ): SpotifyPage<SpotifyLibraryItem>

    suspend fun albums(offset: Int): SpotifyPage<SpotifyAlbum>

    suspend fun artists(offset: Int): SpotifyPage<SpotifyArtist>

    /** New albums of the artists the user follows, newest first. A source without that feed has none. */
    suspend fun newReleases(offset: Int): SpotifyPage<SpotifyAlbum> = SpotifyPage(emptyList(), 0, null)

    suspend fun likedSongs(offset: Int): SpotifyPage<SpotifyTrackItem>

    suspend fun playlist(
        id: String,
        offset: Int,
    ): SpotifyPlaylistPage

    /** The album with all of its tracks. */
    suspend fun album(id: String): SpotifyAlbum

    suspend fun artist(id: String): SpotifyArtistOverview
}

/** The kinds of track list a Spotify detail screen can show. */
@Serializable
enum class SpotifyCollectionType {
    LIKED,
    PLAYLIST,
    ALBUM,
    ARTIST,

    /** A list of tracks Lucid made from the user's listening, see [SpotifyFromListening]; its id names the mix. */
    MIX,
}
