package com.example.weatherly.ui

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import com.example.weatherly.data.model.AppFont
import com.example.weatherly.data.repository.AiAvailability
import com.example.weatherly.ui.theme.fontFamily
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import com.example.weatherly.ui.components.Amber
import com.example.weatherly.ui.components.Green
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatherly.BuildConfig
import com.example.weatherly.data.model.ThemePreference
import com.example.weatherly.data.model.UnitSystem
import com.example.weatherly.notifications.batteryOptimizationSettingsIntent
import com.example.weatherly.notifications.isIgnoringBatteryOptimizations
import com.example.weatherly.ui.components.AppBackground
import com.example.weatherly.ui.components.Coral
import com.example.weatherly.ui.components.Cyan
import com.example.weatherly.ui.components.GlassCard
import com.example.weatherly.ui.components.TextPrimary
import com.example.weatherly.ui.components.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun SettingsScreen(
    themePreference: ThemePreference,
    onThemePreferenceChange: (ThemePreference) -> Unit,
    units: UnitSystem,
    onUnitsChange: (UnitSystem) -> Unit,
    appFont: AppFont,
    onAppFontChange: (AppFont) -> Unit,
    fontOnBigTemperature: Boolean,
    onFontOnBigTemperatureChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    settingsViewModel: SettingsViewModel = viewModel()
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    // Without this the system Back button/gesture finished the activity from Settings — MainActivity
    // swaps screens with AnimatedContent, not a back stack. Same handler ChatScreen already has.
    BackHandler(onBack = onBack)
    val hasOwnKey by settingsViewModel.hasOwnOpenRouterKey.collectAsStateWithLifecycle()
    val storedModel by settingsViewModel.openRouterModel.collectAsStateWithLifecycle()
    val widgetTransparent by settingsViewModel.widgetTransparent.collectAsStateWithLifecycle()
    val hapticsEnabled by settingsViewModel.hapticsEnabled.collectAsStateWithLifecycle()
    val alertNotificationsEnabled by settingsViewModel.alertNotificationsEnabled.collectAsStateWithLifecycle()
    val persistentWeatherEnabled by settingsViewModel.persistentWeatherEnabled.collectAsStateWithLifecycle()

    // Two independent toggles (Alert Notifications, Weather Status Notification) share this one
    // POST_NOTIFICATIONS request. Deliberately NOT gating the toggle's enabled state behind this
    // launcher's callback — an earlier version called settingsViewModel.setXEnabled(true) only
    // from inside the callback, which user-reported as sometimes silently doing nothing on the
    // first tap (needing an off/on retry to actually take): the callback is an async system
    // round-trip, and if anything about that composition/lifecycle timing hiccups, the toggle
    // just never flips with no visible error. Instead, each toggle's onClick enables itself
    // immediately (see below) and independently starts the permission steps only where something
    // is still missing — WeatherNotifier already no-ops posting until permission is actually
    // granted, so "enabled but not yet permitted" is a real, honestly-represented state rather
    // than something to prevent.
    //
    // ACCESS_BACKGROUND_LOCATION (API 29+ only) is what WeatherAlertWorker needs to resolve the
    // device's live location with the app closed — see that class's doc comment. Requires its own
    // separate request (Android disallows bundling it with the ordinary foreground location
    // request since API 30), and only succeeds if foreground location is already granted — hence
    // foregroundLocationLauncher below, for a user who has only ever used a searched city.
    var hasBackgroundLocation by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_BACKGROUND_LOCATION) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }
    val backgroundLocationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasBackgroundLocation = granted }
    // The check that ran when the toggle was switched on had no background location yet and did
    // nothing, and the next one is ~30 minutes out — so the moment the permission flips to
    // granted (via the launcher above, or the ON_RESUME re-check below after a trip through
    // system Settings), reschedule to get an immediate run instead of a half-hour of silence.
    val lastBackgroundLocation = remember { booleanArrayOf(hasBackgroundLocation) }
    LaunchedEffect(hasBackgroundLocation) {
        if (hasBackgroundLocation && !lastBackgroundLocation[0]) settingsViewModel.onBackgroundLocationGranted()
        lastBackgroundLocation[0] = hasBackgroundLocation
    }
    val foregroundLocationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) backgroundLocationLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
    }
    // Turning either notification toggle on leads straight here (after the POST_NOTIFICATIONS
    // prompt, if one is needed — Android only shows one permission request at a time, so the two
    // are chained rather than launched together): an in-app disclosure of what background
    // location is used for, shown before the system "Allow all the time" request rather than
    // leaving that request to a separate button the user has to go find. This is the flow the
    // Play Console Background Location declaration and docs/privacy.html both describe — keep
    // all three in step if this changes.
    var showBackgroundLocationDisclosure by remember { mutableStateOf(false) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        // The toggle already reflects "on" whatever the answer here; move on to the location step.
        if (!hasBackgroundLocation) showBackgroundLocationDisclosure = true
    }
    val onNotificationFeatureEnabled = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else if (!hasBackgroundLocation) {
            showBackgroundLocationDisclosure = true
        }
    }
    if (showBackgroundLocationDisclosure) {
        AlertDialog(
            onDismissRequest = { showBackgroundLocationDisclosure = false },
            title = { Text("Allow background location?") },
            text = { Text(BACKGROUND_LOCATION_DISCLOSURE) },
            confirmButton = {
                TextButton(onClick = {
                    showBackgroundLocationDisclosure = false
                    val hasForeground = ContextCompat.checkSelfPermission(
                        context, Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                    if (hasForeground) {
                        backgroundLocationLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                    } else {
                        foregroundLocationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    }
                }) { Text("Continue") }
            },
            dismissButton = {
                TextButton(onClick = { showBackgroundLocationDisclosure = false }) { Text("Not Now") }
            }
        )
    }
    // The system's "Allow all the time" dialog (or, on some OEMs, a redirect to system Settings)
    // returns here via onResume — re-check rather than trusting only the launcher callback, since
    // a user who went to Settings manually wouldn't otherwise be reflected.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            hasBackgroundLocation = ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_BACKGROUND_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    // Not a hard requirement (WorkManager still runs the job either way) — but OEM battery
    // managers (Samsung, Xiaomi, and others) are well documented to kill/throttle background work
    // far more than stock Android's own Doze, independent of anything this app does correctly.
    // Re-checked on resume for the same reason as hasBackgroundLocation above: the system dialog
    // this triggers isn't the only way this can change (the user can also flip it from system
    // Settings directly).
    var hasBatteryExemption by remember { mutableStateOf(isIgnoringBatteryOptimizations(context)) }
    val batteryOptimizationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { hasBatteryExemption = isIgnoringBatteryOptimizations(context) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        hasBatteryExemption = isIgnoringBatteryOptimizations(context)
    }

    // The key field never holds the stored secret — only whatever new value the
    // user is about to save. See SettingsViewModel for why.
    var keyInput by remember { mutableStateOf("") }
    var modelInput by remember(storedModel) { mutableStateOf(storedModel) }
    var saved by remember { mutableStateOf(false) }

    LaunchedEffect(saved) {
        if (saved) {
            delay(1500)
            saved = false
        }
    }

    // One page at a time, Onyx-style: the main list of groups, each row opening its own page and
    // showing a one-line summary of what's set there. Back (arrow or gesture) returns to the
    // list first, then to the weather screen.
    var page by rememberSaveable { mutableStateOf(SettingsPage.MAIN) }
    BackHandler(enabled = page != SettingsPage.MAIN) { page = SettingsPage.MAIN }
    val aiAvailability by settingsViewModel.aiAvailability.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { if (page == SettingsPage.MAIN) onBack() else page = SettingsPage.MAIN }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Spacer(Modifier.width(4.dp))
            Text(page.title, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        }

        AnimatedContent(
            targetState = page,
            label = "settingsPage",
            transitionSpec = {
                if (targetState != SettingsPage.MAIN) {
                    slideInHorizontally { it / 3 } + fadeIn() togetherWith fadeOut()
                } else {
                    fadeIn() togetherWith slideOutHorizontally { it / 3 } + fadeOut()
                }
            }
        ) { current ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
            ) {
                when (current) {
                    SettingsPage.MAIN -> {
                        val notif = notificationsSummary(alertNotificationsEnabled, persistentWeatherEnabled, hasBackgroundLocation)
                        SettingsGroup("Look") {
                            NavRow("Appearance", "${themeLabel(themePreference)} · ${if (appFont == AppFont.DEFAULT) "Default font" else appFont.label}") { page = SettingsPage.APPEARANCE }
                            RowDivider()
                            NavRow("Units", unitsLabel(units)) { page = SettingsPage.UNITS }
                            RowDivider()
                            NavRow("Widget", if (widgetTransparent) "See-through" else "Opaque") { page = SettingsPage.WIDGET }
                        }
                        SettingsGroup("Alerts & AI") {
                            NavRow("Notifications", notif.text, warn = notif.warn) { page = SettingsPage.NOTIFICATIONS }
                            RowDivider()
                            NavRow("AI assistant", aiSummary(aiAvailability)) { page = SettingsPage.AI }
                        }
                        SettingsGroup("About") {
                            LinkRow(Icons.Filled.Star, "Rate SkySpeak on Google Play") { openPlayStoreListing(context) }
                            RowDivider()
                            LinkRow(Icons.Filled.PrivacyTip, "Privacy policy") { uriHandler.openUri(PRIVACY_POLICY_URL) }
                            RowDivider()
                            LinkRow(Icons.Filled.Description, "Font licenses") { page = SettingsPage.FONT_LICENSES }
                            RowDivider()
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Version", color = TextPrimary, fontSize = 15.sp, modifier = Modifier.weight(1f))
                                Text(BuildConfig.VERSION_NAME, color = TextSecondary, fontSize = 14.sp)
                            }
                        }
                    }

                    SettingsPage.APPEARANCE -> {
                        SettingsGroup("Theme") {
                            ChoiceRow(null) {
                                OptionPill("Light", Icons.Filled.LightMode, themePreference == ThemePreference.LIGHT,
                                    { onThemePreferenceChange(ThemePreference.LIGHT) }, Modifier.weight(1f))
                                OptionPill("Dark", Icons.Filled.DarkMode, themePreference == ThemePreference.DARK,
                                    { onThemePreferenceChange(ThemePreference.DARK) }, Modifier.weight(1f))
                                OptionPill("System", Icons.Filled.SettingsBrightness, themePreference == ThemePreference.SYSTEM,
                                    { onThemePreferenceChange(ThemePreference.SYSTEM) }, Modifier.weight(1f))
                            }
                        }
                        SettingsGroup("Font", "Bundled open fonts · works offline") {
                            Column(Modifier.selectableGroup()) {
                                AppFont.entries.forEachIndexed { i, font ->
                                    if (i > 0) RowDivider()
                                    FontRow(font, selected = font == appFont, sample = if (units.isCelsius) "22°" else "72°") { onAppFontChange(font) }
                                }
                            }
                        }
                        if (appFont != AppFont.DEFAULT) {
                            SettingsGroup("Use the font for") {
                                SwitchRow(
                                    title = "Big temperature",
                                    subtitle = "Off keeps the phone's thin numerals for the large temperature on the weather screen",
                                    checked = fontOnBigTemperature,
                                    onCheckedChange = onFontOnBigTemperatureChange
                                )
                            }
                        }
                        PageNote("The home-screen widget keeps the phone's font: Android widgets can't use fonts bundled with an app.")
                    }

                    SettingsPage.UNITS -> {
                        SettingsGroup("Units") {
                            ChoiceRow(null) {
                                // °C · mph (versionCode 20): the UK mix — see UnitSystem.HYBRID.
                                for (u in listOf(UnitSystem.METRIC, UnitSystem.HYBRID, UnitSystem.IMPERIAL)) {
                                    OptionPill(unitsLabel(u), null, units == u, { onUnitsChange(u) }, Modifier.weight(1f))
                                }
                            }
                        }
                        PageNote("Rain is shown in mm or inches and snow in cm or inches, to match. °C · mph keeps rain in mm and snow in cm, with visibility in miles, as in the UK.")
                    }

                    SettingsPage.WIDGET -> {
                        SettingsGroup("Widget") {
                            SwitchRow(
                                title = "See-through widget",
                                subtitle = "Lets your wallpaper show through; text may be harder to read",
                                checked = widgetTransparent,
                                onCheckedChange = settingsViewModel::setWidgetTransparent
                            )
                        }
                    }

                    SettingsPage.NOTIFICATIONS -> {
                        SettingsGroup("Notifications") {
                            SwitchRow(
                                title = "Severe weather alerts",
                                subtitle = "When a severe or extreme alert starts or ends where you are",
                                checked = alertNotificationsEnabled,
                                onCheckedChange = { on ->
                                    settingsViewModel.setAlertNotificationsEnabled(on)
                                    if (on) onNotificationFeatureEnabled()
                                }
                            )
                            RowDivider()
                            SwitchRow(
                                title = "Current conditions",
                                subtitle = "An ongoing notification, updated about every 30 minutes",
                                checked = persistentWeatherEnabled,
                                onCheckedChange = { on ->
                                    settingsViewModel.setPersistentWeatherEnabled(on)
                                    if (on) onNotificationFeatureEnabled()
                                }
                            )
                        }
                        if (alertNotificationsEnabled || persistentWeatherEnabled) {
                            // Only offered once a notification is on: background location is never
                            // requested before the user opts into something that needs it (a
                            // commitment docs/privacy.html makes in so many words).
                            SettingsGroup("Needed for these") {
                                StatusRow(
                                    title = "Location all the time",
                                    status = if (hasBackgroundLocation) "Allowed" else
                                        "Needed — without it these notifications do nothing. Tap to allow.",
                                    ok = hasBackgroundLocation,
                                    onClick = if (hasBackgroundLocation) null else ({ showBackgroundLocationDisclosure = true })
                                )
                                RowDivider()
                                StatusRow(
                                    title = "Battery optimization",
                                    status = if (hasBatteryExemption) "Off — checks run on schedule" else
                                        "On — some phones delay or skip background checks. Tap to turn off.",
                                    ok = hasBatteryExemption,
                                    onClick = if (hasBatteryExemption) null else ({
                                        batteryOptimizationLauncher.launch(batteryOptimizationSettingsIntent(context))
                                    })
                                )
                            }
                        } else {
                            PageNote("Both check your current location in the background, so they ask for location access all the time.")
                        }
                        SettingsGroup("In the app") {
                            SwitchRow(
                                title = "Haptic feedback",
                                subtitle = "A short vibration for a severe alert, a thunderstorm or heavy rain or snow",
                                checked = hapticsEnabled,
                                onCheckedChange = settingsViewModel::setHapticsEnabled
                            )
                        }
                    }

                    SettingsPage.AI -> {
                        SettingsGroup("AI assistant") {
                            Text(
                                "Chat uses this phone's on-device AI where it has one, and nothing you type " +
                                    "leaves the phone. On other phones, add your own OpenRouter key for AI " +
                                    "answers; your questions and the forecast are then sent to OpenRouter.",
                                color = TextSecondary, fontSize = 12.sp, lineHeight = 17.sp,
                                modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                            )
                            StatusRow(
                                title = "On this phone",
                                status = aiSummary(aiAvailability),
                                ok = aiAvailability == AiAvailability.ON_DEVICE || aiAvailability == AiAvailability.OWN_KEY,
                                onClick = null
                            )
                        }
                        SettingsGroup("Your OpenRouter key") {
                            Spacer(Modifier.height(12.dp))
                            OutlinedTextField(
                                value = keyInput,
                                onValueChange = { keyInput = it },
                                label = { Text(if (hasOwnKey) "Replace OpenRouter key" else "OpenRouter key (optional)") },
                                placeholder = { Text(if (hasOwnKey) "•••• (saved)" else "Not set") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (hasOwnKey) {
                                Text(
                                    "A key is saved on this phone. It can't be shown here.",
                                    color = TextSecondary, fontSize = 12.sp,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = modelInput,
                                    onValueChange = { modelInput = it },
                                    label = { Text("Model") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    // Only when there's something to save: it used to say "Saved"
                                    // with an empty key field and nothing stored.
                                    enabled = keyInput.isNotBlank() || (hasOwnKey && modelInput != storedModel),
                                    onClick = {
                                        if (keyInput.isNotBlank()) {
                                            settingsViewModel.saveOpenRouterKey(keyInput)
                                            keyInput = ""
                                        }
                                        if (hasOwnKey) settingsViewModel.saveOpenRouterModel(modelInput)
                                        saved = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Cyan)
                                ) {
                                    Text(if (saved) "Saved" else "Save")
                                }
                                Spacer(Modifier.weight(1f))
                                if (hasOwnKey) {
                                    TextButton(onClick = { settingsViewModel.removeOpenRouterKey() }) {
                                        Text("Remove key", color = Coral, fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                    }

                    SettingsPage.FONT_LICENSES -> FontLicenses()
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

/** Settings' pages. MAIN is the list; every other page opens from it and Back returns to it. */
private enum class SettingsPage(val title: String) {
    MAIN("Settings"),
    APPEARANCE("Appearance"),
    UNITS("Units"),
    WIDGET("Widget"),
    NOTIFICATIONS("Notifications"),
    AI("AI assistant"),
    FONT_LICENSES("Font licenses")
}

private fun themeLabel(t: ThemePreference) = when (t) {
    ThemePreference.LIGHT -> "Light"
    ThemePreference.DARK -> "Dark"
    ThemePreference.SYSTEM -> "System theme"
}

internal data class RowSummary(val text: String, val warn: Boolean = false)

/** The Notifications row's summary. Flags a notification that's on but can't work because
 * background location is missing — otherwise it fails silently. */
internal fun notificationsSummary(alerts: Boolean, status: Boolean, backgroundLocation: Boolean): RowSummary {
    val on = listOfNotNull("Severe alerts".takeIf { alerts }, "Current conditions".takeIf { status })
    return when {
        on.isEmpty() -> RowSummary("Off")
        !backgroundLocation -> RowSummary("Needs location all the time", warn = true)
        else -> RowSummary(on.joinToString(" · "))
    }
}

internal fun aiSummary(a: AiAvailability) = when (a) {
    AiAvailability.CHECKING -> "Checking…"
    AiAvailability.ON_DEVICE -> "On-device AI"
    AiAvailability.PREPARING -> "On-device AI is being set up"
    AiAvailability.OWN_KEY -> "Your OpenRouter key"
    AiAvailability.NONE -> "Quick answers only — add a key for AI"
}

/**
 * The in-app disclosure shown before any `ACCESS_BACKGROUND_LOCATION` request, here and on the
 * Weather screen's missing-permission dialog. Worded to Google Play's prominent-disclosure
 * format ("collects location data to enable <feature> even when the app is closed or not in
 * use") and naming the same recipients as docs/privacy.html.
 */
internal const val BACKGROUND_LOCATION_DISCLOSURE =
    "SkySpeak collects location data to enable Alert Notifications and the Weather Status " +
        "Notification even when the app is closed or not in use. About every 30 minutes it " +
        "checks where you are and sends that location only to Open-Meteo and the U.S. National " +
        "Weather Service, to fetch the weather and any active alerts for that spot. It's never " +
        "used for ads or shared with anyone else.\n\nOn the next screen, choose \"Allow all the " +
        "time\"."

/** A heading (and optional one-line note) above one card of related rows. */
@Composable
private fun SettingsGroup(title: String, subtitle: String? = null, content: @Composable () -> Unit) {
    Text(
        title.uppercase(),
        color = TextSecondary,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.8.sp,
        modifier = Modifier.padding(start = 4.dp, top = 20.dp, bottom = if (subtitle == null) 8.dp else 2.dp)
    )
    if (subtitle != null) {
        Text(subtitle, color = TextSecondary, fontSize = 12.sp, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
    }
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column { content() }
    }
}

/** A row on the main list: the page's name, a one-line summary of what's set there, and a
 * chevron. [warn] shows the summary in amber, for something that needs attention. */
@Composable
private fun NavRow(title: String, summary: String, warn: Boolean = false, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(2.dp))
            Text(
                summary, color = if (warn) Amber else TextSecondary, fontSize = 13.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
    }
}

/** One font choice, its name and a sample line both set in that font. */
@Composable
private fun FontRow(font: AppFont, selected: Boolean, sample: String, onClick: () -> Unit) {
    val family = remember(font) { font.fontFamily() ?: FontFamily.Default }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected, onClick = null,
            colors = RadioButtonDefaults.colors(selectedColor = Cyan, unselectedColor = TextSecondary)
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(font.label, color = TextPrimary, fontSize = 16.sp, fontFamily = family)
            Text(
                if (font == AppFont.DEFAULT) "Your phone's font" else "Partly cloudy, $sample · light breeze",
                color = TextSecondary, fontSize = 13.sp, fontFamily = family
            )
        }
    }
}

/** A short note under a page's cards. */
@Composable
private fun PageNote(text: String) {
    Text(
        text, color = TextSecondary, fontSize = 12.sp, lineHeight = 17.sp,
        modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 10.dp)
    )
}

/** Each bundled font's licence, which the licences themselves require the app to carry. One
 * card per licence file, listing the fonts it covers; tap to read the full text. */
@Composable
private fun FontLicenses() {
    val context = LocalContext.current
    val byFile = remember { AppFont.entries.filter { it.licenseFile != null }.groupBy { it.licenseFile!! } }
    var open by rememberSaveable { mutableStateOf<String?>(null) }
    PageNote("SkySpeak bundles these open fonts so they work offline. Each is used under its licence below.")
    byFile.forEach { (file, fonts) ->
        SettingsGroup(fonts.joinToString(", ") { it.label }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { open = if (open == file) null else file }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(licenseName(file), color = TextPrimary, fontSize = 15.sp, modifier = Modifier.weight(1f))
                Icon(
                    if (open == file) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (open == file) "Hide licence" else "Show licence",
                    tint = TextSecondary, modifier = Modifier.size(20.dp)
                )
            }
            if (open == file) {
                val text = remember(file) {
                    runCatching { context.assets.open("font_licenses/$file").bufferedReader().use { reflowLicence(it.readText()) } }
                        .getOrDefault("Couldn't load this licence.")
                }
                Text(
                    text, color = TextSecondary, fontSize = 12.sp, lineHeight = 17.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }
        }
    }
}

/**
 * Licence files are hard-wrapped at about 80 characters, which on a phone breaks every line
 * mid-sentence. Joins the lines of each paragraph, keeps blank lines between paragraphs, keeps
 * headings and list items on their own line, and drops "-----" rules.
 */
internal fun reflowLicence(raw: String): String =
    raw.replace("\r\n", "\n")
        .split(Regex("""\n\s*\n"""))
        .map { para ->
            para.lines()
                .map { it.trim() }
                .filter { it.isNotEmpty() && !it.all { c -> c == '-' || c == '=' } }
                .fold(StringBuilder() to false) { (sb, afterHeading), line ->
                    val listItem = Regex("""^(\d+\.|[a-z]\)|\(?[a-z0-9]\)|[-*•])\s""").containsMatchIn(line)
                    if (sb.isNotEmpty()) sb.append(if (listItem || afterHeading) "\n" else " ")
                    sb.append(line)
                    // "PREAMBLE", "DEFINITIONS": a short all-caps line is a heading, kept on its own line.
                    sb to (line.length <= 40 && line.any { it.isLetter() } && line == line.uppercase())
                }.first.toString()
        }
        .filter { it.isNotBlank() }
        .joinToString("\n\n")

private fun licenseName(file: String) = when {
    file.startsWith("Ubuntu") -> "Ubuntu Font Licence 1.0"
    file.startsWith("DejaVu") -> "DejaVu Fonts License (Bitstream Vera)"
    else -> "SIL Open Font License 1.1"
}

@Composable
private fun RowDivider() {
    HorizontalDivider(color = TextSecondary.copy(alpha = 0.14f), thickness = 1.dp)
}

/** A row of mutually exclusive [OptionPill]s (radio-button semantics, A10), with an optional
 * title above it. */
@Composable
private fun ChoiceRow(title: String?, pills: @Composable RowScope.() -> Unit) {
    Column(Modifier.padding(vertical = 12.dp)) {
        if (title != null) {
            Text(title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(10.dp))
        }
        Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp), content = pills)
    }
}

/** A title, a one-line explanation and a switch. The whole row toggles it, with switch
 * semantics for TalkBack. */
@Composable
private fun SwitchRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, color = TextSecondary, fontSize = 12.sp, lineHeight = 17.sp)
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Cyan, checkedBorderColor = Cyan)
        )
    }
}

/** A permission the notifications need: a green check when it's in place, otherwise an amber
 * warning and a tap that fixes it. */
@Composable
private fun StatusRow(title: String, status: String, ok: Boolean, onClick: (() -> Unit)?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            if (ok) Icons.Filled.CheckCircle else Icons.Filled.Warning,
            contentDescription = null,
            tint = if (ok) Green else Amber,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(2.dp))
            Text(status, color = TextSecondary, fontSize = 12.sp, lineHeight = 17.sp)
        }
        if (onClick != null) {
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun LinkRow(icon: ImageVector, title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Cyan, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(title, color = TextPrimary, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun OptionPill(
    label: String,
    icon: ImageVector?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (selected) Cyan.copy(alpha = 0.16f) else Color.Transparent
    val fg = if (selected) Cyan else TextSecondary
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(bg)
            .border(1.dp, if (selected) Cyan.copy(alpha = 0.4f) else TextSecondary.copy(alpha = 0.15f), shape)
            // Radio-button semantics, so TalkBack says which option is chosen (A10); the
            // enclosing Row is a selectableGroup.
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(4.dp))
        }
        Text(label, color = fg, fontSize = 12.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
    }
}

/** The same page Play Console lists (docs/privacy.html, served by GitHub Pages). Linked from
 * Settings because Google expects an in-app link for apps that use background location. */
private const val PRIVACY_POLICY_URL = "https://smenon2710.github.io/weatherly/privacy.html"

/**
 * Deep-links directly to the Play Store app (bypassing implicit-intent
 * resolution) and falls back to the browser listing when Play Store isn't
 * installed (e.g. some emulators) — Google's own guidance for a manual
 * "rate us" entry point is a direct Store listing link, not the In-App
 * Review API, which is reserved for auto-triggered post-interaction prompts.
 */
private fun openPlayStoreListing(context: Context) {
    val packageName = context.packageName
    try {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")).apply {
                setPackage("com.android.vending")
            }
        )
    } catch (e: ActivityNotFoundException) {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$packageName"))
        )
    }
}

/** Short label for a unit choice, used on the Units page and in its summary row. */
private fun unitsLabel(u: UnitSystem): String = when (u) {
    UnitSystem.METRIC -> "°C · km/h"
    UnitSystem.HYBRID -> "°C · mph"
    UnitSystem.IMPERIAL -> "°F · mph"
}
