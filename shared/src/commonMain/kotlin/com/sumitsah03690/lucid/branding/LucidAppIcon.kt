package com.sumitsah03690.lucid.branding

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.lucid_app_icon_amber
import com.metrolist.shared.generated.resources.lucid_app_icon_crimson
import com.metrolist.shared.generated.resources.lucid_app_icon_default
import com.metrolist.shared.generated.resources.lucid_app_icon_easter_egg
import com.metrolist.shared.generated.resources.lucid_app_icon_legacy
import com.metrolist.shared.generated.resources.lucid_app_icon_monochrome
import com.metrolist.shared.generated.resources.lucid_app_icon_rainbows
import com.metrolist.shared.generated.resources.lucid_app_icon_violet
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.settings.SettingsChoice
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** The selectable app icons. The enum name is the value saved in the `appIcon` setting. */
enum class LucidAppIcon(
    val label: StringResource,
    val artwork: DrawableResource,
) {
    DEFAULT(Res.string.lucid_app_icon_default, Res.drawable.lucid_app_icon_default),
    AMBER(Res.string.lucid_app_icon_amber, Res.drawable.lucid_app_icon_amber),
    CRIMSON(Res.string.lucid_app_icon_crimson, Res.drawable.lucid_app_icon_crimson),
    MONOCHROME(Res.string.lucid_app_icon_monochrome, Res.drawable.lucid_app_icon_monochrome),
    RAINBOWS(Res.string.lucid_app_icon_rainbows, Res.drawable.lucid_app_icon_rainbows),
    VIOLET(Res.string.lucid_app_icon_violet, Res.drawable.lucid_app_icon_violet),
    LEGACY(Res.string.lucid_app_icon_legacy, Res.drawable.lucid_app_icon_legacy),
    EASTER_EGG(Res.string.lucid_app_icon_easter_egg, Res.drawable.lucid_app_icon_easter_egg),
    ;

    companion object {
        fun available(easterEggUnlocked: Boolean): List<LucidAppIcon> = entries.filter { it != EASTER_EGG || easterEggUnlocked }

        /** Any other value, such as an icon that left the set or a locked Easter Egg, is Default. */
        fun fromPreference(
            value: String,
            easterEggUnlocked: Boolean,
        ): LucidAppIcon = available(easterEggUnlocked).firstOrNull { it.name == value } ?: DEFAULT
    }
}

val Settings.lucidAppIcon: LucidAppIcon
    get() = LucidAppIcon.fromPreference(appIcon, lucidEasterEggUnlocked)

@Composable
fun lucidAppIconChoices(): List<SettingsChoice> =
    LucidAppIcon.available(Settings.shared.lucidEasterEggUnlocked).map { icon ->
        SettingsChoice(icon.name, stringResource(icon.label)) {
            Image(painterResource(icon.artwork), contentDescription = null, modifier = Modifier.size(44.dp))
        }
    }
