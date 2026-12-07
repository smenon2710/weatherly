package com.example.weatherly.ui

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Spacer(Modifier.width(4.dp))
            Text("Settings", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(4.dp))

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    SettingsSectionLabel("Appearance")
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OptionPill(
                            label = "Light",
                            icon = Icons.Filled.LightMode,
                            selected = themePreference == ThemePreference.LIGHT,
                            onClick = { onThemePreferenceChange(ThemePreference.LIGHT) },
                            modifier = Modifier.weight(1f)
                        )
                        OptionPill(
                            label = "Dark",
                            icon = Icons.Filled.DarkMode,
                            selected = themePreference == ThemePreference.DARK,
                            onClick = { onThemePreferenceChange(ThemePreference.DARK) },
                            modifier = Modifier.weight(1f)
                        )
                        OptionPill(
                            label = "System",
                            icon = Icons.Filled.SettingsBrightness,
                            selected = themePreference == ThemePreference.SYSTEM,
                            onClick = { onThemePreferenceChange(ThemePreference.SYSTEM) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    SettingsSectionLabel("Units")
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OptionPill(
                            label = "°C · km/h",
                            icon = null,
                            selected = units == UnitSystem.METRIC,
                            onClick = { onUnitsChange(UnitSystem.METRIC) },
                            modifier = Modifier.weight(1f)
                        )
                        OptionPill(
                            label = "°F · mph",
                            icon = null,
                            selected = units == UnitSystem.IMPERIAL,
                            onClick = { onUnitsChange(UnitSystem.IMPERIAL) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    SettingsSectionLabel("Widget Background")
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OptionPill(
                            label = "Opaque",
                            icon = null,
                            selected = !widgetTransparent,
                            onClick = { settingsViewModel.setWidgetTransparent(false) },
                            modifier = Modifier.weight(1f)
                        )
                        OptionPill(
                            label = "Transparent",
                            icon = null,
                            selected = widgetTransparent,
                            onClick = { settingsViewModel.setWidgetTransparent(true) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Transparent lets your wallpaper show through the widget. Text may be " +
                            "harder to read against busy wallpapers.",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    SettingsSectionLabel("Haptic Feedback")
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OptionPill(
                            label = "On",
                            icon = null,
                            selected = hapticsEnabled,
                            onClick = { settingsViewModel.setHapticsEnabled(true) },
                            modifier = Modifier.weight(1f)
                        )
                        OptionPill(
                            label = "Off",
                            icon = null,
                            selected = !hapticsEnabled,
                            onClick = { settingsViewModel.setHapticsEnabled(false) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "A brief vibration when the forecast loads for a notable condition — an " +
                            "active severe alert, a thunderstorm, or heavy rain/snow. Ordinary " +
                            "weather stays silent.",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    SettingsSectionLabel("Background Location")
                    Spacer(Modifier.height(12.dp))
                    Text(
                        if (hasBackgroundLocation)
                            "Granted — the two notification features below check your live " +
                                "current location, wherever you are."
                        else
                            "Required for the two notification features below — they always " +
                                "check your live current location (not a saved place), which " +
                                "needs this separate \"Allow all the time\" permission beyond " +
                                "ordinary location access. Without it, those features are " +
                                "enabled but silently do nothing.",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    // Only offered once a notification feature is actually on — background
                    // location is never requested ahead of the user opting into something that
                    // needs it (a commitment docs/privacy.html makes in so many words).
                    if (!hasBackgroundLocation && (alertNotificationsEnabled || persistentWeatherEnabled)) {
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { showBackgroundLocationDisclosure = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Cyan)
                        ) {
                            Text("Allow background location")
                        }
                    }
                }
            }

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    SettingsSectionLabel("Alert Notifications")
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OptionPill(
                            label = "On",
                            icon = null,
                            selected = alertNotificationsEnabled,
                            onClick = {
                                settingsViewModel.setAlertNotificationsEnabled(true)
                                onNotificationFeatureEnabled()
                            },
                            modifier = Modifier.weight(1f)
                        )
                        OptionPill(
                            label = "Off",
                            icon = null,
                            selected = !alertNotificationsEnabled,
                            onClick = { settingsViewModel.setAlertNotificationsEnabled(false) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Get notified in the background when a severe weather alert is issued " +
                            "for — or clears from — your current location, even with the app " +
                            "closed and no widget placed. Checks periodically, not instantly. " +
                            "Needs Background Location above.",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    SettingsSectionLabel("Weather Status Notification")
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OptionPill(
                            label = "On",
                            icon = null,
                            selected = persistentWeatherEnabled,
                            onClick = {
                                settingsViewModel.setPersistentWeatherEnabled(true)
                                onNotificationFeatureEnabled()
                            },
                            modifier = Modifier.weight(1f)
                        )
                        OptionPill(
                            label = "Off",
                            icon = null,
                            selected = !persistentWeatherEnabled,
                            onClick = { settingsViewModel.setPersistentWeatherEnabled(false) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "An ongoing notification showing conditions at your current location, " +
                            "updated roughly every 30 minutes. It stays in your notification " +
                            "shade until you turn this off — it can't be swiped away on its " +
                            "own. Needs Background Location above.",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    SettingsSectionLabel("Battery Optimization")
                    Spacer(Modifier.height(12.dp))
                    Text(
                        if (hasBatteryExemption)
                            "Exempted — background checks for the notifications above are less " +
                                "likely to be delayed or skipped by your device's battery " +
                                "management."
                        else
                            "Optional, but recommended if you've turned on either notification " +
                                "above. Some phones — especially non-Pixel devices — " +
                                "aggressively restrict background apps to save battery, which " +
                                "can delay or block these checks. Exempting SkySpeak helps keep " +
                                "them running on schedule.",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    if (!hasBatteryExemption) {
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                batteryOptimizationLauncher.launch(batteryOptimizationSettingsIntent(context))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Cyan)
                        ) {
                            Text("Disable Battery Optimization")
                        }
                    }
                }
            }

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    SettingsSectionLabel("AI Assistant")
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = keyInput,
                        onValueChange = { keyInput = it },
                        label = { Text("New OpenRouter API key") },
                        placeholder = { Text(if (hasOwnKey) "•••• (saved)" else "Not set") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (hasOwnKey) "A key is saved on this device. It can't be viewed here — enter a new one above to replace it."
                        else "Optional. AI chat runs on this phone where it's supported, and nothing you type leaves the device. On phones without on-device AI, add your own OpenRouter key to get AI answers — your questions and the forecast are then sent to OpenRouter.",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    if (hasOwnKey) {
                        TextButton(onClick = { settingsViewModel.removeOpenRouterKey() }) {
                            Text("Remove saved key", color = Coral, fontSize = 13.sp)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = modelInput,
                        onValueChange = { modelInput = it },
                        label = { Text("Model (optional override)") },
                        singleLine = true,
                        enabled = hasOwnKey,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (!hasOwnKey) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Add your own key above to choose a model.",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(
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
                }
            }

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    SettingsSectionLabel("About")
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { openPlayStoreListing(context) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = Cyan, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(12.dp))
                        Text("Rate SkySpeak on Google Play", color = TextPrimary, fontSize = 15.sp)
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { uriHandler.openUri(PRIVACY_POLICY_URL) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.PrivacyTip, contentDescription = null, tint = Cyan, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(12.dp))
                        Text("Privacy policy", color = TextPrimary, fontSize = 15.sp)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Version ${BuildConfig.VERSION_NAME}", color = TextSecondary, fontSize = 12.sp)
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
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

@Composable
private fun SettingsSectionLabel(text: String) {
    Text(
        text.uppercase(),
        color = TextSecondary,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.8.sp
    )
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
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = label, tint = fg, modifier = Modifier.size(20.dp))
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
