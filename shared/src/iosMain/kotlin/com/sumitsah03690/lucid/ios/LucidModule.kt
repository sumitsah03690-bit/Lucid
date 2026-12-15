package com.sumitsah03690.lucid.ios

import com.sumitsah03690.lucid.spotify.lucidModule
import com.sumitsah03690.lucid.spotify.playback.mobileQueueTarget
import com.sumitsah03690.lucid.spotify.ui.SpotifySignInWindow
import org.koin.core.module.Module

/** What only iOS can supply to Lucid: the window Spotify is signed in through. The player is the shared mobile app's. */
val lucidModule: Module =
    lucidModule(
        queueTarget = { scope -> mobileQueueTarget(scope) },
        onLogout = ::forgetSpotifyWebSession,
        signInWindow = SpotifySignInWindow { onCookie, onDismiss -> SpotifyLoginWindow(onCookie, onDismiss) },
    )
