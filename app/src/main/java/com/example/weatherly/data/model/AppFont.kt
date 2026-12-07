package com.example.weatherly.data.model

import androidx.annotation.FontRes
import com.example.weatherly.R

/**
 * The app font chosen in Settings → Appearance. The same open Linux fonts the Onyx launcher
 * bundles, shipped inside the APK (nothing is downloaded). [licenseFile] is under
 * assets/font_licenses/ and is shown in Settings → About → Font licenses, which the fonts'
 * licences (SIL OFL 1.1, Ubuntu Font Licence 1.0, the DejaVu/Bitstream Vera licence) require.
 */
enum class AppFont(val label: String, @FontRes val fontRes: Int?, val licenseFile: String?, val monospace: Boolean = false) {
    /** The phone's own font, which SkySpeak has always used. */
    DEFAULT("Default", null, null),
    UBUNTU("Ubuntu", R.font.ubuntu, "Ubuntu-LICENCE.txt"),
    CANTARELL("Cantarell", R.font.cantarell, "Cantarell-OFL.txt"),
    DEJAVU_SANS("DejaVu Sans", R.font.dejavu_sans, "DejaVu-LICENSE.txt"),
    FIRA_SANS("Fira Sans", R.font.fira_sans, "FiraSans-OFL.txt"),
    UBUNTU_MONO("Ubuntu Mono", R.font.ubuntu_mono, "Ubuntu-LICENCE.txt", monospace = true),
    DEJAVU_SANS_MONO("DejaVu Sans Mono", R.font.dejavu_sans_mono, "DejaVu-LICENSE.txt", monospace = true),
    FIRA_MONO("Fira Mono", R.font.fira_mono, "FiraMono-OFL.txt", monospace = true),
    JETBRAINS_MONO("JetBrains Mono", R.font.jetbrains_mono, "JetBrainsMono-OFL.txt", monospace = true);

    companion object {
        fun fromName(name: String?): AppFont = entries.firstOrNull { it.name == name } ?: DEFAULT
    }
}
