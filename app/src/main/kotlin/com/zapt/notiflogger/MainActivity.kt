package com.zapt.notiflogger

import android.app.StatusBarManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import android.content.pm.PackageManager
import io.github.suqi8.coui.kmp.basic.TextField
import io.github.suqi8.coui.kmp.icon.extended.Close
import io.github.suqi8.coui.kmp.icon.extended.File
import io.github.suqi8.coui.kmp.icon.extended.Link
import io.github.suqi8.coui.kmp.icon.extended.SelectAll
import io.github.suqi8.coui.kmp.icon.extended.Send
import io.github.suqi8.coui.kmp.icon.extended.Theme
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.zapt.notiflogger.service.ZaptNotificationListenerService
import com.zapt.notiflogger.service.ZaptQuickSettingsTileService
import io.github.suqi8.coui.kmp.basic.BasicComponent
import io.github.suqi8.coui.kmp.basic.CardListPosition
import io.github.suqi8.coui.kmp.basic.Chip
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.SearchBar
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.cardListPositionOf
import io.github.suqi8.coui.kmp.blur.LocalBlurEnabled
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Add
import io.github.suqi8.coui.kmp.icon.extended.Alarm
import io.github.suqi8.coui.kmp.icon.extended.Copy
import io.github.suqi8.coui.kmp.icon.extended.Delete
import io.github.suqi8.coui.kmp.icon.extended.Download
import io.github.suqi8.coui.kmp.icon.extended.Filter
import io.github.suqi8.coui.kmp.icon.extended.Forward
import io.github.suqi8.coui.kmp.icon.extended.Help
import io.github.suqi8.coui.kmp.icon.extended.Hide
import io.github.suqi8.coui.kmp.icon.extended.Import
import io.github.suqi8.coui.kmp.icon.extended.Lock
import io.github.suqi8.coui.kmp.icon.extended.Messages
import io.github.suqi8.coui.kmp.icon.extended.Notes
import io.github.suqi8.coui.kmp.icon.extended.Ok
import io.github.suqi8.coui.kmp.icon.extended.Recent
import io.github.suqi8.coui.kmp.icon.extended.Refresh
import io.github.suqi8.coui.kmp.icon.extended.Reset
import io.github.suqi8.coui.kmp.icon.extended.Settings as SettingsIcon
import io.github.suqi8.coui.kmp.icon.extended.Timer
import io.github.suqi8.coui.kmp.icon.extended.Update
import io.github.suqi8.coui.kmp.icon.extended.Promotions
import io.github.suqi8.coui.kmp.icon.extended.UploadCloud
import io.github.suqi8.coui.kmp.icon.extended.VolumeOff
import io.github.suqi8.coui.kmp.preference.ArrowPreference as CouiArrowPreference
import io.github.suqi8.coui.kmp.preference.RadioButtonPreference
import io.github.suqi8.coui.kmp.preference.SwitchPreference
import io.github.suqi8.coui.kmp.squircle.SquircleShape
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.tianli0.coui17.patterns.COUI17Theme
import io.github.tianli0.coui17.patterns.EmptyMessage
import io.github.tianli0.coui17.patterns.GroupCard
import io.github.tianli0.coui17.patterns.LazyGroupRow
import io.github.tianli0.coui17.patterns.Page
import io.github.tianli0.coui17.patterns.PageDefaults
import io.github.tianli0.coui17.patterns.SectionHeader
import io.github.tianli0.coui17.patterns.ToolbarIcon
import io.github.tianli0.coui17.patterns.groupRowShape
import io.github.tianli0.coui17.patterns.pageContainerColor
import io.github.tianli0.coui17.patterns.pageFlingBehavior
import io.github.tianli0.coui17.patterns.pageListPadding
import io.github.tianli0.coui17.patterns.pageScroll
import io.github.tianli0.coui17.patterns.rememberPageListState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.concurrent.ConcurrentHashMap

/** The log and Settings, built from ColorOS 17 components (COUI17), like Trace and Cue. */
class MainActivity : ComponentActivity() {
    private val resumed = mutableIntStateOf(0)
    private val locked = mutableStateOf(false)
    private var stoppedAt = 0L
    private var leftByUser = false
    private var prompting = false

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        Updater.schedule(this, false)
        locked.value = lockWanted(this)
        val start = intent?.getStringExtra("page")
        setContent { ZaptApp(resumed.intValue, start, locked.value) { unlock() } }
    }

    override fun onStart() {
        super.onStart()
        // Locks again when you come back after Settings › Lock After (every close by default).
        if (stoppedAt > 0 && System.currentTimeMillis() - stoppedAt >= Prefs.lockAfter(this) * 1000L && lockWanted(this)) {
            locked.value = true
        }
        stoppedAt = 0
        if (locked.value) unlock()
    }

    /** Home, Recents or another app: you left Zapt (not a file picker or settings page Zapt opened). */
    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        leftByUser = true
    }

    override fun onStop() {
        super.onStop()
        val screenOff = !getSystemService(android.os.PowerManager::class.java).isInteractive
        if (leftByUser || screenOff) stoppedAt = System.currentTimeMillis()
        leftByUser = false
    }

    override fun onResume() {
        super.onResume()
        resumed.intValue++
        if (ZaptNotificationListenerService.enabled(this)) ZaptNotificationListenerService.rebind(this)
    }

    private fun unlock() {
        if (prompting) return
        if (!canLock(this)) {
            locked.value = false
            return
        }
        prompting = true
        try {
            BiometricPrompt.Builder(this)
                .setTitle("Unlock Zapt")
                .setSubtitle("Your notification log")
                .setAllowedAuthenticators(LOCK_AUTH)
                .build()
                .authenticate(CancellationSignal(), mainExecutor, object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                        prompting = false
                        locked.value = false
                    }

                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                        prompting = false
                    }
                })
        } catch (_: Throwable) {
            prompting = false
            locked.value = false
        }
    }
}

private const val LOCK_AUTH = BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL

/** The phone has a fingerprint, face or screen lock that can unlock Zapt. */
private fun canLock(ctx: Context): Boolean = try {
    ctx.getSystemService(BiometricManager::class.java).canAuthenticate(LOCK_AUTH) == BiometricManager.BIOMETRIC_SUCCESS
} catch (_: Throwable) {
    false
}

private fun lockWanted(ctx: Context) = Prefs.on(ctx, Prefs.LOCK) && canLock(ctx)

private enum class Screen { Guide, Log, Detail, Settings, Retention, Muted, LockAfter, Words, Icons, Updates, Advanced, Versions }

/** Opens a saved picture full screen (sender photos, notification pictures). */
private val LocalViewer = compositionLocalOf<(String) -> Unit> { {} }

@Composable
private fun ZaptApp(tick: Int, start: String?, locked: Boolean, unlock: () -> Unit) {
    val ctx = LocalContext.current
    var screen by rememberSaveable {
        mutableStateOf(
            when {
                start == "updates" -> Screen.Updates
                !Prefs.on(ctx, Prefs.GUIDE_DONE) -> Screen.Guide
                else -> Screen.Log
            },
        )
    }
    var viewName by rememberSaveable { mutableStateOf("") }
    var viewerOn by rememberSaveable { mutableStateOf(false) }
    val finishGuide = {
        Prefs.set(ctx, Prefs.GUIDE_DONE, true)
        screen = Screen.Log
    }
    var detail by rememberSaveable { mutableLongStateOf(0L) }
    // The log's search and app filter live here, so they stay when you open a notification.
    var query by rememberSaveable { mutableStateOf("") }
    var pkg by rememberSaveable { mutableStateOf<String?>(null) }
    val back = {
        screen = when (screen) {
            Screen.Guide -> { Prefs.set(ctx, Prefs.GUIDE_DONE, true); Screen.Log }
            Screen.Log, Screen.Detail, Screen.Settings -> Screen.Log
            Screen.Versions -> Screen.Advanced
            else -> Screen.Settings
        }
    }
    // the phone's own accent colour (Material You / ColorOS theme colour) for switches, chips, links
    val accent = remember(tick) {
        try {
            io.github.tianli0.coui17.patterns.Accent(
                Color(ctx.getColor(android.R.color.system_accent1_600)),
                Color(ctx.getColor(android.R.color.system_accent1_300)),
            )
        } catch (_: Throwable) {
            io.github.tianli0.coui17.patterns.Accent.Blue
        }
    }
    COUI17Theme(accent = accent, platformMaterials = true) {
        BackHandler(enabled = !locked && screen != Screen.Log) { back() }
        Box(Modifier.fillMaxSize().background(pageContainerColor())) {
            CompositionLocalProvider(LocalBlurEnabled provides true, LocalViewer provides { viewName = it; viewerOn = true }) {
                AnimatedContent(
                    targetState = if (locked) null else screen,
                    transitionSpec = {
                        val from = initialState
                        val to = targetState
                        if (from == null || to == null) {
                            fadeIn(tween(260)) togetherWith fadeOut(tween(200))
                        } else {
                            val push = to.ordinal > from.ordinal
                            val o = spring<IntOffset>(dampingRatio = 1f, stiffness = 380f)
                            (slideInHorizontally(o) { if (push) it / 4 else -it / 4 } + fadeIn()) togetherWith
                                (slideOutHorizontally(o) { if (push) -it / 4 else it / 4 } + fadeOut())
                        }
                    },
                    label = "page",
                ) { s ->
                    when (s) {
                        null -> LockPage(unlock)
                        Screen.Log -> LogPage(
                            tick, query, { query = it }, pkg, { pkg = it },
                            open = { detail = it; screen = Screen.Detail },
                            settings = { screen = Screen.Settings },
                        )
                        Screen.Detail -> DetailPage(detail, back) { pkg = it; query = ""; screen = Screen.Log }
                        Screen.Settings -> SettingsPage(tick, back) { screen = it }
                        Screen.Retention -> RetentionPage(back)
                        Screen.LockAfter -> LockAfterPage(back)
                        Screen.Muted -> MutedPage(back)
                        Screen.Guide -> GuidePage(tick, finishGuide)
                        Screen.Words -> WordsPage(back)
                        Screen.Icons -> IconsPage(back)
                        Screen.Updates -> UpdatesPage(back, tick)
                        Screen.Advanced -> AdvancedPage(back, { screen = Screen.Versions }) { screen = Screen.Log }
                        Screen.Versions -> VersionsPage(back)
                    }
                }
            }
            AnimatedVisibility(
                visible = viewerOn && !locked,
                enter = fadeIn(tween(220)) + scaleIn(tween(280), initialScale = 0.96f),
                exit = fadeOut(tween(200)) + scaleOut(tween(220), targetScale = 0.96f),
            ) {
                Viewer(viewName) { viewerOn = false }
            }
            BackHandler(enabled = viewerOn) { viewerOn = false }
        }
    }
}

// ---------------------------------------------------------------- shared rows

@Composable
private fun PageList(content: LazyListScope.() -> Unit) {
    LazyColumn(
        state = rememberPageListState(),
        modifier = Modifier.fillMaxWidth().pageScroll(),
        contentPadding = pageListPadding(),
        flingBehavior = pageFlingBehavior(),
        content = content,
    )
}

/** A switch bound to a saved setting. */
@Composable
private fun PrefSwitch(
    title: String, key: String, pos: CardListPosition, summary: String? = null,
    icon: (@Composable () -> Unit)? = null, enabled: Boolean = true, onChange: (Boolean) -> Unit = {},
) {
    val ctx = LocalContext.current
    var v by remember(key) { mutableStateOf(Prefs.on(ctx, key)) }
    SwitchPreference(
        checked = v,
        onCheckedChange = { v = it; Prefs.set(ctx, key, it); onChange(it) },
        title = title,
        summary = summary,
        startAction = icon,
        cardListPosition = pos,
        enabled = enabled,
    )
}

/** The leading glyph of a settings row: a white icon on a coloured ColorOS squircle. */
@Composable
private fun IconTile(icon: ImageVector, color: Color) {
    Box(Modifier.size(30.dp).background(color, SquircleShape(8.dp)), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
    }
}

private fun tile(icon: ImageVector, color: Long): @Composable () -> Unit = { IconTile(icon, Color(color)) }

/**
 * A settings row. Rows that do something get COUI's arrow; rows that only show a value
 * (Installed, Latest...) or can't be used right now get no arrow.
 */
@Composable
private fun ArrowPreference(
    title: String,
    summary: String? = null,
    startAction: (@Composable () -> Unit)? = null,
    cardListPosition: CardListPosition = CardListPosition.None,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    statusText: String? = null,
) {
    if (onClick != null && enabled) {
        CouiArrowPreference(
            title = title, summary = summary, startAction = startAction,
            cardListPosition = cardListPosition, onClick = onClick, statusText = statusText,
        )
        return
    }
    BasicComponent(
        title = title, summary = summary, startAction = startAction,
        cardListPosition = cardListPosition, enabled = enabled,
        endActions = if (statusText == null) null else ({
            Text(
                text = statusText,
                modifier = Modifier.padding(start = 24.dp, end = 4.dp).widthIn(max = 162.dp).align(Alignment.CenterVertically),
                style = COUITheme.textStyles.body2,
                color = COUITheme.colorScheme.onSurfaceSecondary,
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }),
    )
}

/** A confirmation window. */
@Composable
private fun Confirm(title: String, text: String, action: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(pageContainerColor(), RoundedCornerShape(28.dp))
                .padding(top = 22.dp, bottom = 6.dp),
        ) {
            Text(text = title, fontSize = 19.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(horizontal = 24.dp))
            Text(text = text, fontSize = 14.sp, modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 16.dp))
            GroupCard(bottom = 10.dp) {
                ArrowPreference(title = action, cardListPosition = cardListPositionOf(0, 2), onClick = { onConfirm(); onDismiss() })
                ArrowPreference(title = "Cancel", cardListPosition = cardListPositionOf(1, 2), onClick = onDismiss)
            }
        }
    }
}

/** A block of explanation text inside a card. */
@Composable
private fun Note(text: String) {
    GroupCard { Text(text = text, fontSize = 14.sp, modifier = Modifier.padding(16.dp)) }
}

private fun open(ctx: Context, i: Intent) {
    try {
        ctx.startActivity(i)
    } catch (_: Exception) {
        try {
            ctx.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + ctx.packageName)))
        } catch (_: Exception) {
        }
    }
}

private fun openAccess(ctx: Context) {
    val comp = ComponentName(ctx, ZaptNotificationListenerService::class.java).flattenToString()
    try {
        ctx.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS).putExtra(Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME, comp))
    } catch (_: Exception) {
        open(ctx, Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
    }
}

/** ColorOS's auto-launch list, or its battery page, or Android's battery list. */
private fun openBackground(ctx: Context) {
    val tries = listOf(
        Intent().setComponent(ComponentName("com.coloros.safecenter", "com.coloros.safecenter.startupapp.StartupAppListActivity")),
        Intent().setComponent(ComponentName("com.oplus.battery", "com.oplus.powermanager.fuelgaue.PowerUsageModelActivity")),
        Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS),
    )
    for (i in tries) {
        try {
            ctx.startActivity(i)
            return
        } catch (_: Exception) {
        }
    }
    open(ctx, Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + ctx.packageName)))
}

/** Android is not restricting Zapt in the background (battery optimization off). */
private fun batteryFree(ctx: Context): Boolean = try {
    ctx.getSystemService(android.os.PowerManager::class.java).isIgnoringBatteryOptimizations(ctx.packageName)
} catch (_: Exception) {
    false
}

@android.annotation.SuppressLint("BatteryLife")
private fun askBattery(ctx: Context) {
    try {
        ctx.startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:" + ctx.packageName)))
    } catch (_: Exception) {
        open(ctx, Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
    }
}

private fun addTile(ctx: Context) {
    if (Build.VERSION.SDK_INT < 33) return
    try {
        ctx.getSystemService(StatusBarManager::class.java)?.requestAddTileService(
            ComponentName(ctx, ZaptQuickSettingsTileService::class.java),
            ctx.getString(R.string.qs_tile_label),
            android.graphics.drawable.Icon.createWithResource(ctx, R.drawable.ic_zapt_tile),
            ctx.mainExecutor,
        ) { }
    } catch (_: Exception) {
    }
}

/** A coloured notice at the top of a page (access off, logging paused). */
@Composable
private fun Warning(title: String, text: String, color: Color = Color(0xFFE5483B), onFix: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = PageDefaults.CardGutter)
            .padding(bottom = PageDefaults.GroupSpacing)
            .background(color.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable { onFix() },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.padding(start = 14.dp).size(width = 4.dp, height = 44.dp).background(color, RoundedCornerShape(2.dp)))
        Column(Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 14.dp)) {
            Text(text = title, color = color, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Text(text = text, fontSize = 13.sp)
        }
    }
}

// ---------------------------------------------------------------- app icons

/** App icons for the log, loaded once off the main thread. */
private object AppIcons {
    private val cache = ConcurrentHashMap<String, ImageBitmap>()
    private val missing = ConcurrentHashMap.newKeySet<String>()

    fun cached(pkg: String): ImageBitmap? = cache[pkg]
    fun isMissing(pkg: String) = pkg in missing

    fun load(ctx: Context, pkg: String): ImageBitmap? {
        cache[pkg]?.let { return it }
        if (pkg in missing) return null
        return try {
            ctx.packageManager.getApplicationIcon(pkg).toBitmap(120, 120).asImageBitmap().also { cache[pkg] = it }
        } catch (_: Throwable) {
            missing += pkg
            null
        }
    }
}

@Composable
private fun AppIcon(pkg: String, size: Dp) {
    val ctx = LocalContext.current
    val bmp by produceState(AppIcons.cached(pkg), pkg) {
        if (value == null && !AppIcons.isMissing(pkg)) value = withContext(Dispatchers.IO) { AppIcons.load(ctx, pkg) }
    }
    val shown by animateFloatAsState(if (bmp != null) 1f else 0f, tween(220), label = "icon")
    Box(Modifier.size(size)) {
        if (bmp == null || shown < 1f) {
            Box(Modifier.fillMaxSize().alpha(1f - shown).background(Color(0x22888888), SquircleShape(size * 0.28f)))
        }
        bmp?.let { Image(it, contentDescription = null, modifier = Modifier.fillMaxSize().alpha(shown)) }
    }
}

// ---------------------------------------------------------------- lock

@Composable
private fun LockPage(unlock: () -> Unit) {
    Page(title = "Zapt", immersive = true) {
        PageList {
            item { Hero(0f) }
            item {
                GroupCard {
                    ArrowPreference(
                        title = "Unlock",
                        summary = "Zapt is locked with your fingerprint, face or screen lock.",
                        startAction = tile(COUIIcons.Lock, 0xFF5E5CE6),
                        cardListPosition = cardListPositionOf(0, 1),
                        onClick = unlock,
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------- log

private val zone: ZoneId get() = ZoneId.systemDefault()

private fun dayOf(t: Long): LocalDate = Instant.ofEpochMilli(t).atZone(zone).toLocalDate()

private fun dayName(d: LocalDate): String {
    val today = LocalDate.now(zone)
    return when {
        d == today -> "Today"
        d == today.minusDays(1) -> "Yesterday"
        d.isAfter(today.minusDays(7)) -> d.format(DateTimeFormatter.ofPattern("EEEE"))
        d.year == today.year -> d.format(DateTimeFormatter.ofPattern("d MMMM"))
        else -> d.format(DateTimeFormatter.ofPattern("d MMMM yyyy"))
    }
}

private fun timeOf(ctx: Context, t: Long): String = android.text.format.DateFormat.getTimeFormat(ctx).format(java.util.Date(t))

@Composable
private fun LogPage(
    tick: Int,
    query: String, setQuery: (String) -> Unit,
    pkg: String?, setPkg: (String?) -> Unit,
    open: (Long) -> Unit, settings: () -> Unit,
) {
    val ctx = LocalContext.current
    val ver by Store.changes.collectAsState()
    val access = remember(tick) { ZaptNotificationListenerService.enabled(ctx) }
    var paused by remember(tick) { mutableStateOf(!Prefs.on(ctx, Prefs.ENABLED)) }
    val entries by produceState<List<Entry>?>(null, ver, query, pkg) {
        value = withContext(Dispatchers.IO) { Store.list(ctx, query, pkg) }
    }
    val apps by produceState(emptyList<AppCount>(), ver) { value = withContext(Dispatchers.IO) { Store.apps(ctx) } }
    val groups = remember(entries) { entries.orEmpty().groupBy { dayOf(it.time) } }
    val scope = rememberCoroutineScope()
    val words = remember(tick) { Prefs.words(ctx) }
    val codes = remember(tick) { Prefs.on(ctx, Prefs.CODES) }
    // Long-press a notification to select; then tap others, and copy or delete them together.
    var selected by remember { mutableStateOf(setOf<Long>()) }
    var askDelete by remember { mutableStateOf(false) }
    val selecting = selected.isNotEmpty()
    LaunchedEffect(entries) {
        val ids = entries.orEmpty().map { it.id }.toSet()
        if (selected.any { it !in ids }) selected = selected.filter { it in ids }.toSet()
    }
    BackHandler(enabled = selecting) { selected = emptySet() }
    fun toggle(id: Long) {
        selected = if (id in selected) selected - id else selected + id
    }
    if (askDelete) {
        val n = selected.size
        Confirm(
            if (n == 1) "Delete 1 Notification?" else "Delete $n Notifications?",
            "They are deleted from the log. This can't be undone.",
            "Delete",
            onConfirm = {
                val ids = selected
                selected = emptySet()
                scope.launch { withContext(Dispatchers.IO) { Store.delete(ctx, ids) } }
            },
        ) { askDelete = false }
    }

    Page(
        title = if (selecting) "${selected.size} Selected" else "Zapt",
        onBack = if (selecting) ({ selected = emptySet() }) else null,
        large = true,
        immersive = true,
        actions = {
            if (selecting) {
                ToolbarIcon(COUIIcons.SelectAll, "Select All", onClick = {
                    val all = entries.orEmpty().map { it.id }.toSet()
                    selected = if (selected.containsAll(all)) emptySet() else all
                })
                ToolbarIcon(COUIIcons.Copy, "Copy", onClick = {
                    val text = entries.orEmpty().filter { it.id in selected }.joinToString("\n\n") { e ->
                        listOf(e.app + " · " + timeOf(ctx, e.time), e.title, e.body).filter { it.isNotBlank() }.joinToString("\n")
                    }
                    copy(ctx, text)
                    selected = emptySet()
                })
                ToolbarIcon(COUIIcons.Delete, "Delete", onClick = { askDelete = true })
            } else {
                ToolbarIcon(COUIIcons.SettingsIcon, "Settings", settings)
            }
        },
    ) {
        StretchList {
            if (!access) {
                item(key = "access") {
                    Warning("Zapt isn't logging", "Notification access is off. Tap to turn it on.") { openAccess(ctx) }
                }
            } else if (paused) {
                item(key = "paused") {
                    Warning("Logging is paused", "Tap to log new notifications again.", Color(0xFFFF9500)) {
                        Prefs.set(ctx, Prefs.ENABLED, true)
                        paused = false
                    }
                }
            }
            item(key = "search") {
                SearchBar(
                    query = query,
                    onQueryChange = setQuery,
                    onSearch = {},
                    onExpandedChange = {},
                    label = "Search notifications",
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                )
            }
            if (apps.size > 1) {
                item(key = "apps") {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        contentPadding = PaddingValues(horizontal = PageDefaults.CardGutter),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        item(key = "all") { Chip(selected = pkg == null, onClick = { setPkg(null) }, label = "All") }
                        items(apps, key = { it.pkg }) { a ->
                            Chip(
                                selected = pkg == a.pkg,
                                onClick = { setPkg(if (pkg == a.pkg) null else a.pkg) },
                                label = a.app,
                                count = "${a.count}",
                            )
                        }
                    }
                }
            }
            val list = entries
            if (list != null && list.isEmpty()) {
                item(key = "empty") {
                    EmptyMessage(
                        title = if (query.isBlank()) "No notifications yet" else "Nothing found",
                        subtitle = if (query.isBlank()) "New notifications show up here as they arrive." else "Try other words.",
                        modifier = Modifier.animateItem(),
                    )
                }
            }
            groups.forEach { (day, rows) ->
                item(key = "d$day") { SectionHeader(dayName(day), Modifier.animateItem()) }
                itemsIndexed(rows, key = { _, e -> e.id }) { i, e ->
                    val pos = cardListPositionOf(i, rows.size)
                    LazyGroupRow(pos, Modifier.animateItem()) {
                        LogRow(
                            e, pos, i > 0, selecting, e.id in selected, words, codes,
                            onClick = { if (selecting) toggle(e.id) else open(e.id) },
                            onLongClick = { toggle(e.id) },
                            onDelete = { scope.launch { withContext(Dispatchers.IO) { Store.delete(ctx, e.id) } } },
                        )
                    }
                }
            }
        }
    }
}

/**
 * One notification in the log: the sender's photo (with the app's icon on its corner) or the app
 * icon, app and time, title, up to three lines with codes and your words highlighted, and the
 * picture. Swipe left for Delete (all the way deletes it); long-press to select.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LogRow(
    e: Entry, pos: CardListPosition, divider: Boolean, selecting: Boolean, selected: Boolean,
    words: List<String>, codes: Boolean, onClick: () -> Unit, onLongClick: () -> Unit, onDelete: () -> Unit,
) {
    val ctx = LocalContext.current
    val dim = COUITheme.colorScheme.onSurfaceSecondary
    val accent = accentColor()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val dx = remember { Animatable(0f) }
    var width by remember { mutableIntStateOf(1) }
    val reveal = with(density) { 84.dp.toPx() }
    val selW by animateDpAsState(if (selecting) 34.dp else 0.dp, spring(dampingRatio = 1f, stiffness = 500f), label = "sel")
    val body = remember(e.body, words, codes, accent) { highlight(e.body, words, codes, accent) }
    LaunchedEffect(selecting) { if (selecting) dx.animateTo(0f) }
    fun remove() {
        scope.launch {
            dx.animateTo(-width.toFloat(), tween(200))
            onDelete()
        }
    }
    fun settle() {
        scope.launch {
            val v = dx.value
            val s = spring<Float>(dampingRatio = 0.9f, stiffness = 520f)
            when {
                v < -width * 0.5f -> remove()
                v < -reveal * 0.55f -> dx.animateTo(-reveal, s)
                else -> dx.animateTo(0f, s)
            }
        }
    }
    Box(Modifier.fillMaxWidth().clip(groupRowShape(pos)).onSizeChanged { width = maxOf(1, it.width) }) {
        // The red Delete area, uncovered as the row slides left.
        Box(Modifier.matchParentSize()) {
            val w = with(density) { (-dx.value).coerceAtLeast(0f).toDp() }
            Box(
                Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .width(w)
                    .background(Color(0xFFFF3B30))
                    .clickable(enabled = dx.value < -1f) { remove() },
                contentAlignment = Alignment.Center,
            ) {
                Column(Modifier.alpha(((w.value - 30f) / 40f).coerceIn(0f, 1f)), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(COUIIcons.Delete, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    Text(text = "Delete", fontSize = 12.sp, color = Color.White, maxLines = 1)
                }
            }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .offset { IntOffset(dx.value.roundToInt(), 0) }
                .pointerInput(selecting) {
                    if (selecting) return@pointerInput
                    detectHorizontalDragGestures(onDragEnd = { settle() }, onDragCancel = { settle() }) { ch, amount ->
                        ch.consume()
                        scope.launch { dx.snapTo((dx.value + amount).coerceIn(-width.toFloat(), 0f)) }
                    }
                }
                .combinedClickable(
                    onClick = { if (dx.value < -1f) settle0(scope, dx) else onClick() },
                    onLongClick = onLongClick,
                ),
        ) {
            if (divider) {
                Box(Modifier.padding(start = 68.dp, end = 16.dp).fillMaxWidth().height(0.5.dp).background(dim.copy(alpha = 0.18f)))
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.Top) {
                Box(Modifier.width(selW).height(40.dp), contentAlignment = Alignment.CenterStart) {
                    if (selW > 2.dp) SelectDot(selected, accent)
                }
                Avatar(e, 40.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    // The time always sits at the row's right edge, whatever the app name or picture.
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = e.app, fontSize = 13.sp, color = dim, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            TagPill(e.tag)
                        }
                        Text(text = timeOf(ctx, e.time), fontSize = 12.sp, color = dim, maxLines = 1, modifier = Modifier.padding(start = 8.dp))
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1f)) {
                            if (e.title.isNotBlank()) {
                                Text(text = e.title, fontSize = 16.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            if (e.body.isNotBlank()) {
                                Text(text = body, fontSize = 14.sp, color = dim, maxLines = 3, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        if (e.pic.isNotEmpty()) Thumb(e.pic, 48.dp, Modifier.padding(start = 10.dp, top = 4.dp))
                    }
                }
            }
        }
    }
}

private fun settle0(scope: kotlinx.coroutines.CoroutineScope, dx: Animatable<Float, androidx.compose.animation.core.AnimationVector1D>) {
    scope.launch { dx.animateTo(0f, spring(dampingRatio = 0.9f, stiffness = 520f)) }
}

/** The round tick of a selected row; it fills and empties smoothly. */
@Composable
private fun SelectDot(on: Boolean, accent: Color) {
    val a by animateFloatAsState(if (on) 1f else 0f, tween(160), label = "dot")
    Box(
        Modifier
            .size(22.dp)
            .border(1.5.dp, COUITheme.colorScheme.onSurfaceSecondary.copy(alpha = 0.5f * (1f - a)), CircleShape)
            .background(accent.copy(alpha = a), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(COUIIcons.Ok, contentDescription = null, tint = Color.White.copy(alpha = a), modifier = Modifier.size(14.dp))
    }
}

/** "Deleted" or "Edited": the sender took the message back or changed it. */
@Composable
private fun TagPill(tag: Int) {
    if (tag == 0) return
    val (label, color) = if (tag == Store.DELETED) "Deleted" to Color(0xFFFF453A) else "Edited" to Color(0xFFFF9F0A)
    Text(
        text = label, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = color, maxLines = 1,
        modifier = Modifier
            .padding(start = 6.dp)
            .background(color.copy(alpha = 0.16f), RoundedCornerShape(50))
            .padding(horizontal = 7.dp, vertical = 1.dp),
    )
}

/** The phone's accent colour (Material You / ColorOS theme colour). */
@Composable
private fun accentColor(shade: Int = android.R.color.system_accent1_400): Color {
    val ctx = LocalContext.current
    return remember(shade) { try { Color(ctx.getColor(shade)) } catch (_: Throwable) { Color(0xFF7B6BFF) } }
}

/** Codes, tracking and order numbers and links in the accent colour; your own words on a soft yellow. */
private fun highlight(text: String, words: List<String>, codes: Boolean, accent: Color): AnnotatedString {
    if (text.isEmpty() || (!codes && words.isEmpty())) return AnnotatedString(text)
    return buildAnnotatedString {
        append(text)
        if (codes) {
            for (h in Codes.find(text)) {
                val st = when (h.kind) {
                    Codes.CODE -> SpanStyle(color = accent, fontWeight = FontWeight.Bold, background = accent.copy(alpha = 0.16f), letterSpacing = 0.6.sp)
                    Codes.LINK -> SpanStyle(color = accent)
                    else -> SpanStyle(color = accent, fontWeight = FontWeight.Medium)
                }
                addStyle(st, h.start, h.end)
            }
        }
        // Lower case letter by letter, so positions match the text (Turkish İ stays one letter).
        val low = String(CharArray(text.length) { text[it].lowercaseChar() })
        for (w in words) {
            val k = String(CharArray(w.length) { w[it].lowercaseChar() })
            if (k.isBlank()) continue
            var i = low.indexOf(k)
            while (i >= 0) {
                addStyle(SpanStyle(background = Color(0x55FFC93C), fontWeight = FontWeight.Medium), i, i + k.length)
                i = low.indexOf(k, i + k.length)
            }
        }
    }
}

/** Copies text. Codes are marked sensitive, so Android hides them in its clipboard preview. */
private fun copy(ctx: Context, text: String, sensitive: Boolean = false) {
    val clip = ClipData.newPlainText("Zapt", text)
    if (sensitive) clip.description.extras = android.os.PersistableBundle().apply { putBoolean("android.content.extra.IS_SENSITIVE", true) }
    ctx.getSystemService(ClipboardManager::class.java)?.setPrimaryClip(clip)
}

/** The sender's photo with the app's icon on its corner, like Cue; just the app icon when there is no photo. */
@Composable
private fun Avatar(e: Entry, size: Dp, tappable: Boolean = false) {
    if (e.avatar.isEmpty()) {
        AppIcon(e.pkg, size)
        return
    }
    val ctx = LocalContext.current
    val viewer = LocalViewer.current
    val px = with(LocalDensity.current) { size.roundToPx() }
    val bmp by produceState<ImageBitmap?>(null, e.avatar) {
        value = withContext(Dispatchers.IO) { Pics.thumb(ctx, e.avatar, px)?.asImageBitmap() }
    }
    val shown by animateFloatAsState(if (bmp != null) 1f else 0f, tween(220), label = "avatar")
    Box(Modifier.size(size)) {
        Box(
            Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(Color(0x22888888))
                .then(if (tappable) Modifier.clickable { viewer(e.avatar) } else Modifier),
        ) {
            bmp?.let { Image(it, contentDescription = null, modifier = Modifier.fillMaxSize().alpha(shown), contentScale = ContentScale.Crop) }
        }
        Box(Modifier.align(Alignment.BottomEnd).offset(x = size * 0.08f, y = size * 0.08f)) { AppIcon(e.pkg, size * 0.44f) }
    }
}

/** A small rounded copy of a notification's picture. */
@Composable
private fun Thumb(name: String, size: Dp, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val px = with(LocalDensity.current) { size.roundToPx() }
    val bmp by produceState<ImageBitmap?>(null, name) { value = withContext(Dispatchers.IO) { Pics.thumb(ctx, name, px)?.asImageBitmap() } }
    val shown by animateFloatAsState(if (bmp != null) 1f else 0f, tween(220), label = "thumb")
    Box(modifier.size(size).clip(RoundedCornerShape(10.dp)).background(Color(0x22888888))) {
        bmp?.let { Image(it, contentDescription = null, modifier = Modifier.fillMaxSize().alpha(shown), contentScale = ContentScale.Crop) }
    }
}

// ---------------------------------------------------------------- one notification

@Composable
private fun DetailPage(id: Long, back: () -> Unit, filter: (String) -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val ver by Store.changes.collectAsState()
    val e by produceState<Entry?>(null, id, ver) { value = withContext(Dispatchers.IO) { Store.get(ctx, id) } }
    var copied by remember { mutableStateOf<String?>(null) }
    var askDeleteApp by remember { mutableStateOf(false) }
    val codesOn = remember { Prefs.on(ctx, Prefs.CODES) }
    val words = remember { Prefs.words(ctx) }
    val accent = accentColor()
    val viewer = LocalViewer.current
    val item = e

    if (askDeleteApp && item != null) {
        Confirm(
            "Delete Everything From ${item.app}?",
            "Every logged notification from ${item.app} is deleted. This can't be undone.",
            "Delete",
            onConfirm = { scope.launch { withContext(Dispatchers.IO) { Store.deleteApp(ctx, item.pkg) }; back() } },
        ) { askDeleteApp = false }
    }

    Page(title = item?.app ?: "", onBack = back, immersive = true) {
        PageList {
            if (item == null) return@PageList
            item {
                GroupCard {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Avatar(item, 48.dp, tappable = true)
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = item.app, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                                    TagPill(item.tag)
                                }
                                Text(
                                    text = dayName(dayOf(item.time)) + ", " + timeOf(ctx, item.time),
                                    fontSize = 13.sp,
                                    color = COUITheme.colorScheme.onSurfaceSecondary,
                                )
                            }
                        }
                        SelectionContainer {
                            Column {
                                if (item.title.isNotBlank()) {
                                    Text(text = item.title, fontSize = 18.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 16.dp))
                                }
                                if (item.body.isNotBlank()) {
                                    val body = remember(item.body) { highlight(item.body, words, codesOn, accent) }
                                    Text(text = body, fontSize = 15.sp, modifier = Modifier.padding(top = 6.dp))
                                }
                                if (item.sub.isNotBlank()) {
                                    Text(
                                        text = item.sub, fontSize = 13.sp, color = COUITheme.colorScheme.onSurfaceSecondary,
                                        modifier = Modifier.padding(top = 10.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
            if (item.tag == Store.DELETED) {
                item { Warning("Deleted by the sender", "Zapt kept the original message above.", Color(0xFFFF453A)) {} }
            } else if (item.tag == Store.EDITED) {
                item { Warning("Edited by the sender", "It now says: " + item.now, Color(0xFFFF9F0A)) {} }
            }
            if (item.pic.isNotEmpty()) {
                item { Picture(item.pic) { viewer(item.pic) } }
            }
            val code = if (codesOn) Codes.code(item.body) ?: Codes.code(item.title) else null
            if (code != null) item { CodeCard(code.value) }
            val hits = if (codesOn) Codes.find(item.title + "\n" + item.body).filter { it.kind != Codes.CODE }.distinctBy { it.value } else emptyList()
            if (hits.isNotEmpty()) {
                item {
                    GroupCard {
                        hits.forEachIndexed { i, h ->
                            val pos = cardListPositionOf(i, hits.size)
                            if (h.kind == Codes.LINK) {
                                ArrowPreference(
                                    title = "Open Link", summary = h.value, startAction = tile(COUIIcons.Link, 0xFF0A84FF), cardListPosition = pos,
                                    onClick = { open(ctx, Intent(Intent.ACTION_VIEW, Uri.parse(if (h.value.startsWith("www.")) "https://" + h.value else h.value)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) },
                                )
                            } else {
                                ArrowPreference(
                                    title = if (h.kind == Codes.TRACKING) "Tracking Number" else "Order Number",
                                    summary = h.value,
                                    startAction = tile(COUIIcons.Copy, 0xFF30B0C7),
                                    statusText = if (copied == h.value) "Copied" else "Copy",
                                    cardListPosition = pos,
                                    onClick = { copy(ctx, h.value); copied = h.value },
                                )
                            }
                        }
                    }
                }
            }
            item {
                GroupCard {
                    val launch = remember(item.pkg) { ctx.packageManager.getLaunchIntentForPackage(item.pkg) }
                    val n = if (launch != null) 4 else 3
                    var i = 0
                    ArrowPreference(
                        title = "Copy Text",
                        startAction = tile(COUIIcons.Copy, 0xFF30B0C7),
                        statusText = if (copied == "text") "Copied" else null,
                        cardListPosition = cardListPositionOf(i++, n),
                        onClick = {
                            copy(ctx, listOf(item.title, item.body).filter { it.isNotBlank() }.joinToString("\n"))
                            copied = "text"
                        },
                    )
                    if (launch != null) {
                        ArrowPreference(
                            title = "Open ${item.app}",
                            startAction = tile(COUIIcons.Forward, 0xFF34C759),
                            cardListPosition = cardListPositionOf(i++, n),
                            onClick = { open(ctx, launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) },
                        )
                    }
                    ArrowPreference(
                        title = "Show All From ${item.app}",
                        startAction = tile(COUIIcons.Filter, 0xFF0A84FF),
                        cardListPosition = cardListPositionOf(i++, n),
                        onClick = { filter(item.pkg) },
                    )
                    var muted by remember(item.pkg) { mutableStateOf(item.pkg in Prefs.muted(ctx)) }
                    SwitchPreference(
                        checked = muted,
                        onCheckedChange = { muted = it; Prefs.mute(ctx, item.pkg, it) },
                        title = "Mute ${item.app}",
                        summary = "New notifications from it are not logged.",
                        startAction = tile(COUIIcons.VolumeOff, 0xFFFF9500),
                        cardListPosition = cardListPositionOf(i, n),
                    )
                }
            }
            item {
                GroupCard {
                    ArrowPreference(
                        title = "Delete",
                        startAction = tile(COUIIcons.Delete, 0xFFFF3B30),
                        cardListPosition = cardListPositionOf(0, 2),
                        onClick = { scope.launch { withContext(Dispatchers.IO) { Store.delete(ctx, item.id) }; back() } },
                    )
                    ArrowPreference(
                        title = "Delete Everything From ${item.app}",
                        startAction = tile(COUIIcons.Delete, 0xFFFF3B30),
                        cardListPosition = cardListPositionOf(1, 2),
                        onClick = { askDeleteApp = true },
                    )
                }
            }
        }
    }
}

/** A notification's picture, as wide as the card. Tap for full screen. */
@Composable
private fun Picture(name: String, onClick: () -> Unit) {
    val ctx = LocalContext.current
    val bmp by produceState<ImageBitmap?>(null, name) { value = withContext(Dispatchers.IO) { Pics.thumb(ctx, name, 1440)?.asImageBitmap() } }
    val shown by animateFloatAsState(if (bmp != null) 1f else 0f, tween(260), label = "pic")
    val b = bmp
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = PageDefaults.CardGutter)
            .padding(bottom = PageDefaults.GroupSpacing)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0x22888888))
            .aspectRatio(if (b != null) (b.width.toFloat() / b.height).coerceIn(0.5f, 2.5f) else 1.6f)
            .clickable(onClick = onClick),
    ) {
        if (b != null) Image(b, contentDescription = null, modifier = Modifier.fillMaxSize().alpha(shown), contentScale = ContentScale.Crop)
    }
}

/**
 * The one-time code, big, on a dark glass card with a soft glow in the phone's accent colour.
 * Tap the code or Copy Code to copy it (marked sensitive, so the clipboard preview hides it).
 */
@Composable
private fun CodeCard(code: String) {
    val ctx = LocalContext.current
    val hi = accentColor(android.R.color.system_accent1_300)
    val lo = accentColor(android.R.color.system_accent1_600)
    var copied by remember { mutableStateOf(false) }
    val flash by animateFloatAsState(if (copied) 1f else 0f, tween(420), label = "copied")
    LaunchedEffect(copied) {
        if (copied) {
            delay(1800)
            copied = false
        }
    }
    val doCopy = { copy(ctx, code, sensitive = true); copied = true }
    val shape = RoundedCornerShape(26.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = PageDefaults.CardGutter)
            .padding(bottom = PageDefaults.GroupSpacing)
            .clip(shape)
            .border(0.8.dp, Color.White.copy(alpha = 0.10f), shape),
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF1D1F26), Color(0xFF0C0D10))))
            drawRect(
                Brush.radialGradient(
                    listOf(hi.copy(alpha = 0.30f + 0.18f * flash), lo.copy(alpha = 0.10f), Color.Transparent),
                    center = Offset(size.width / 2f, size.height * 0.34f), radius = size.width * 0.62f,
                ),
            )
        }
        Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "One-time code", fontSize = 13.sp, color = Color.White.copy(alpha = 0.6f))
            Text(
                text = code,
                fontSize = if (code.length > 6) 36.sp else 42.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 6.sp,
                color = Color.White,
                maxLines = 1,
                modifier = Modifier
                    .padding(top = 6.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { doCopy() }
                    .padding(horizontal = 12.dp, vertical = 4.dp),
            )
            Text(
                text = if (copied) "Copied" else "Tap the code to copy",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.45f + 0.4f * flash),
                modifier = Modifier.padding(bottom = 16.dp),
            )
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(hi, lo)))
                    .clickable { doCopy() },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(COUIIcons.Copy, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(text = if (copied) "Copied" else "Copy Code", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color.White)
            }
        }
    }
}

/** A picture full screen: pinch or double-tap to zoom, save it to the gallery or to Files. */
@Composable
private fun Viewer(name: String, close: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val bmp by produceState<ImageBitmap?>(null, name) { value = withContext(Dispatchers.IO) { Pics.full(ctx, name)?.asImageBitmap() } }
    val shown by animateFloatAsState(if (bmp != null) 1f else 0f, tween(260), label = "full")
    var zoom by remember(name) { mutableStateOf(1f) }
    var pan by remember(name) { mutableStateOf(Offset.Zero) }
    val z by animateFloatAsState(zoom, spring(dampingRatio = 0.9f, stiffness = 600f), label = "zoom")
    var status by remember(name) { mutableStateOf<String?>(null) }
    val png = name.endsWith(".png")
    val fileL = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(if (png) "image/png" else "image/jpeg")) { uri ->
        if (uri != null) scope.launch { status = if (withContext(Dispatchers.IO) { Pics.toFile(ctx, name, uri) }) "Saved" else "Couldn't save" }
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(name) {
                detectTapGestures(onDoubleTap = {
                    if (zoom > 1.01f) { zoom = 1f; pan = Offset.Zero } else zoom = 2.5f
                })
            }
            .pointerInput(name) {
                detectTransformGestures { _, p, k, _ ->
                    zoom = (zoom * k).coerceIn(1f, 6f)
                    pan = if (zoom <= 1.01f) Offset.Zero else pan + p
                }
            },
    ) {
        bmp?.let {
            Image(
                it, contentDescription = null, contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().alpha(shown).graphicsLayer {
                    scaleX = z; scaleY = z; translationX = pan.x; translationY = pan.y
                },
            )
        }
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(14.dp)
                .size(40.dp)
                .clip(CircleShape)
                .background(Color(0x66000000))
                .clickable(onClick = close),
            contentAlignment = Alignment.Center,
        ) {
            Icon(COUIIcons.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Column(
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val msg = status
            AnimatedVisibility(visible = msg != null, enter = fadeIn(tween(200)), exit = fadeOut(tween(200))) {
                Text(text = msg.orEmpty(), fontSize = 13.sp, color = Color.White.copy(alpha = 0.8f), modifier = Modifier.padding(bottom = 10.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Pill("Save to Gallery", COUIIcons.Download) {
                    scope.launch { status = if (withContext(Dispatchers.IO) { Pics.toGallery(ctx, name) }) "Saved to Pictures/Zapt" else "Couldn't save" }
                }
                Pill("Save to Files", COUIIcons.File) { fileL.launch("Zapt_" + System.currentTimeMillis() + if (png) ".png" else ".jpg") }
            }
        }
    }
}

@Composable
private fun Pill(label: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0x33FFFFFF))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(text = label, fontSize = 14.sp, color = Color.White)
    }
}

// ---------------------------------------------------------------- settings

@Composable
private fun SettingsPage(tick: Int, back: () -> Unit, go: (Screen) -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val ver by Store.changes.collectAsState()
    val access = remember(tick) { ZaptNotificationListenerService.enabled(ctx) }
    val battery = remember(tick) { batteryFree(ctx) }
    val lockable = remember(tick) { canLock(ctx) }
    val count by produceState(-1, ver) { value = withContext(Dispatchers.IO) { Store.count(ctx) } }
    var exportState by remember { mutableStateOf<String?>(null) }
    var askClear by remember { mutableStateOf(false) }
    val exportL = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            exportState = "Saving…"
            scope.launch {
                val n = withContext(Dispatchers.IO) { Store.export(ctx, uri) }
                exportState = if (n < 0) "Failed" else "Saved $n"
            }
        }
    }
    if (askClear) {
        Confirm(
            "Clear the Log?",
            "All $count logged notifications are deleted. This can't be undone. Your settings stay.",
            "Clear",
            onConfirm = { scope.launch { withContext(Dispatchers.IO) { Store.clear(ctx) } } },
        ) { askClear = false }
    }

    Page(title = "Settings", onBack = back, immersive = true) {
        PageList {
            if (!access) item { Warning("Zapt isn't logging", "Notification access is off. Tap to turn it on.") { openAccess(ctx) } }
            item { SectionHeader("Setup") }
            item {
                GroupCard {
                    val n = 3
                    ArrowPreference(
                        title = "Notification Access",
                        summary = "Lets Zapt save the notifications you get. They stay on this phone.",
                        startAction = tile(COUIIcons.Messages, 0xFF0A84FF),
                        statusText = if (access) "On" else "Set up",
                        cardListPosition = cardListPositionOf(0, n),
                        onClick = { openAccess(ctx) },
                    )
                    ArrowPreference(
                        title = "Battery: Unrestricted",
                        summary = "So Android does not stop Zapt in the background.",
                        startAction = tile(COUIIcons.Timer, 0xFF34C759),
                        statusText = if (battery) "On" else "Allow",
                        cardListPosition = cardListPositionOf(1, n),
                        onClick = if (battery) null else ({ askBattery(ctx) }),
                    )
                    ArrowPreference(
                        title = "Auto Launch",
                        summary = "ColorOS: turn on Zapt in Auto launch, and Allow background activity in its battery page.",
                        startAction = tile(COUIIcons.Help, 0xFFFF9500),
                        cardListPosition = cardListPositionOf(2, n),
                        onClick = { openBackground(ctx) },
                    )
                }
            }

            item { SectionHeader("Logging") }
            item {
                GroupCard {
                    val n = 3
                    PrefSwitch("Log Notifications", Prefs.ENABLED, cardListPositionOf(0, n), icon = tile(COUIIcons.Ok, 0xFF34C759))
                    PrefSwitch(
                        "Skip Ongoing and Media", Prefs.SKIP_ONGOING, cardListPositionOf(1, n),
                        summary = "Music players, navigation, timers and other notifications that stay up.",
                        icon = tile(COUIIcons.Hide, 0xFF8E8E93),
                    )
                    PrefSwitch(
                        "Skip Repeats", Prefs.SKIP_DUPES, cardListPositionOf(2, n),
                        summary = "The same text from the same app within 10 seconds is saved once.",
                        icon = tile(COUIIcons.Copy, 0xFF5E5CE6),
                    )
                }
            }
            item {
                GroupCard {
                    val keep = remember(tick) { Prefs.retentionName(Prefs.retention(ctx)) }
                    val muted = remember(tick) { Prefs.muted(ctx).size }
                    ArrowPreference(
                        title = "Keep Notifications",
                        startAction = tile(COUIIcons.Recent, 0xFFFF9F0A),
                        statusText = keep,
                        cardListPosition = cardListPositionOf(0, 2),
                        onClick = { go(Screen.Retention) },
                    )
                    ArrowPreference(
                        title = "Muted Apps",
                        summary = "Apps whose notifications are not logged",
                        startAction = tile(COUIIcons.VolumeOff, 0xFFFF9500),
                        statusText = if (muted == 0) "None" else "$muted",
                        cardListPosition = cardListPositionOf(1, 2),
                        onClick = { go(Screen.Muted) },
                    )
                }
            }

            item { SectionHeader("Privacy") }
            item {
                GroupCard {
                    val tileRow = Build.VERSION.SDK_INT >= 33
                    val n = if (tileRow) 3 else 2
                    var lockOn by remember { mutableStateOf(Prefs.on(ctx, Prefs.LOCK)) }
                    PrefSwitch(
                        "App Lock", Prefs.LOCK, cardListPositionOf(0, n),
                        summary = if (lockable) "Ask for your fingerprint, face or screen lock when Zapt opens." else "Set a screen lock on the phone first.",
                        icon = tile(COUIIcons.Lock, 0xFF5E5CE6),
                        enabled = lockable,
                    ) { lockOn = it }
                    ArrowPreference(
                        title = "Lock After",
                        summary = "How long you can be away before Zapt asks again",
                        startAction = tile(COUIIcons.Timer, 0xFF5E5CE6),
                        statusText = remember { Prefs.lockAfterName(Prefs.lockAfter(ctx)) },
                        enabled = lockable && lockOn,
                        cardListPosition = cardListPositionOf(1, n),
                        onClick = { go(Screen.LockAfter) },
                    )
                    if (tileRow) {
                        ArrowPreference(
                            title = "Add Quick Settings Tile",
                            summary = "Opens the log from the Control Center",
                            startAction = tile(COUIIcons.Add, 0xFF34C759),
                            cardListPosition = cardListPositionOf(2, n),
                            onClick = { addTile(ctx) },
                        )
                    }
                }
            }

            item { SectionHeader("Highlights") }
            item {
                GroupCard {
                    val words = remember { Prefs.words(ctx).size }
                    PrefSwitch(
                        "Codes and Numbers", Prefs.CODES, cardListPositionOf(0, 2),
                        summary = "One-time codes, tracking and order numbers and links stand out. Codes get a Copy Code button.",
                        icon = tile(COUIIcons.Lock, 0xFF5E5CE6),
                    )
                    ArrowPreference(
                        title = "Highlight Words",
                        summary = "Your own words, like a name or a shop",
                        startAction = tile(COUIIcons.Notes, 0xFFFFB300),
                        statusText = if (words == 0) "None" else "$words",
                        cardListPosition = cardListPositionOf(1, 2),
                        onClick = { go(Screen.Words) },
                    )
                }
            }
            item {
                GroupCard {
                    ArrowPreference(
                        title = "App Icon",
                        startAction = tile(COUIIcons.Theme, 0xFF8B5CF6),
                        statusText = remember { iconName(Prefs.icon(ctx)) },
                        cardListPosition = cardListPositionOf(0, 1),
                        onClick = { go(Screen.Icons) },
                    )
                }
            }

            item { SectionHeader("Log") }
            item {
                GroupCard {
                    ArrowPreference(
                        title = "Export Log",
                        summary = "Save every logged notification to a JSON file",
                        startAction = tile(COUIIcons.Download, 0xFF30B0C7),
                        statusText = exportState,
                        enabled = count > 0,
                        cardListPosition = cardListPositionOf(0, 2),
                        onClick = { exportL.launch("zapt-log.json") },
                    )
                    ArrowPreference(
                        title = "Clear Log",
                        startAction = tile(COUIIcons.Delete, 0xFFFF3B30),
                        statusText = when {
                            count < 0 -> null
                            count == 0 -> "Empty"
                            else -> "$count"
                        },
                        enabled = count > 0,
                        cardListPosition = cardListPositionOf(1, 2),
                        onClick = { askClear = true },
                    )
                }
            }
            item { SectionHeader("Help") }
            item {
                GroupCard {
                    ArrowPreference(
                        title = "Setup Guide",
                        summary = "Step by step, from notification access to a test",
                        startAction = tile(COUIIcons.Help, 0xFF0A84FF),
                        cardListPosition = cardListPositionOf(0, 2),
                        onClick = { go(Screen.Guide) },
                    )
                    TestRow(cardListPositionOf(1, 2))
                }
            }
            item {
                GroupCard {
                    val updateReady = remember(tick) { Updater.available(ctx) }
                    ArrowPreference(
                        title = "Updates",
                        startAction = tile(COUIIcons.Update, 0xFF34C759),
                        statusText = if (updateReady) "Update available" else null,
                        cardListPosition = cardListPositionOf(0, 2),
                        onClick = { go(Screen.Updates) },
                    )
                    ArrowPreference(
                        title = "Advanced",
                        startAction = tile(COUIIcons.SettingsIcon, 0xFF8E8E93),
                        summary = "Back up, import and reset settings",
                        cardListPosition = cardListPositionOf(1, 2),
                        onClick = { go(Screen.Advanced) },
                    )
                }
            }
            item { Credits() }
        }
    }
}

// ---------------------------------------------------------------- hero

/**
 * The Settings list, led by a wide card with Zapt's icon. Pulling down past the top stretches
 * the card (with resistance) and the icon grows; letting go springs it back, like ColorOS.
 */
@Composable
private fun StretchList(content: LazyListScope.() -> Unit) {
    val scope = rememberCoroutineScope()
    val pull = remember { Animatable(0f) }
    val conn = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < 0f && pull.value > 0f) {
                    val c = maxOf(available.y, -pull.value)
                    scope.launch { pull.snapTo(pull.value + c) }
                    return Offset(0f, c)
                }
                return Offset.Zero
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (available.y > 0f && source == NestedScrollSource.UserInput) {
                    val resist = 0.55f / (1f + pull.value / 380f)   // the further you pull, the harder it gets
                    scope.launch { pull.snapTo(pull.value + available.y * resist) }
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (pull.value > 0f) {
                    pull.animateTo(0f, spring(dampingRatio = 0.58f, stiffness = 260f))
                    return available
                }
                return Velocity.Zero
            }
        }
    }
    LazyColumn(
        state = rememberPageListState(),
        modifier = Modifier.fillMaxWidth().pageScroll().nestedScroll(conn),
        contentPadding = pageListPadding(),
        flingBehavior = pageFlingBehavior(),
    ) {
        item { Hero(pull.value) }
        content()
    }
}

/** A minimal landscape card with Zapt's icon and a soft accent glow. */
@Composable
private fun Hero(pull: Float) {
    val ctx = LocalContext.current
    // The glow is the icon's own colour.
    val glow = remember {
        when (Prefs.icon(ctx)) {
            "z3" -> Color(0xFF3A9CFF)
            "z7" -> Color(0xFF4FD3F3)
            else -> Color(0xFF9070F8)
        }
    }
    val extra = with(LocalDensity.current) { pull.toDp() }
    val shape = RoundedCornerShape(28.dp)
    val breath by rememberInfiniteTransition(label = "hero").animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(5600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breath",
    )
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = PageDefaults.CardGutter)
            .padding(bottom = PageDefaults.GroupSpacing)
            .height(190.dp + extra)
            .clip(shape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Color(0xFF050507))
            drawRect(
                Brush.radialGradient(
                    listOf(glow.copy(alpha = 0.36f + 0.06f * breath), glow.copy(alpha = 0.10f), Color.Transparent),
                    center = center, radius = size.width * 0.58f,
                ),
            )
        }
        val z = 1f + pull / 650f   // the icon grows as you pull
        // Just the artwork, without the icon's dark tile.
        val art = remember { heroRes(Prefs.icon(ctx)) }
        Image(painter = painterResource(art), contentDescription = null, modifier = Modifier.requiredSize(200.dp * z * (1f + 0.02f * breath)))
    }
}

// ---------------------------------------------------------------- test, guide, words, icon

/** Sends Zapt's made-up test notifications (asks for notification permission first on Android 13+). */
@Composable
private fun TestRow(pos: CardListPosition) {
    val ctx = LocalContext.current
    var sent by remember { mutableStateOf(false) }
    val perm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) {
            TestNotifs.send(ctx)
            sent = true
        }
    }
    ArrowPreference(
        title = "Send Test Notifications",
        summary = "Made-up chats with photos, codes, a long text, a picture, a link and a message that gets deleted.",
        startAction = tile(COUIIcons.Send, 0xFF34C759),
        statusText = if (sent) "Sent" else null,
        cardListPosition = pos,
        onClick = {
            if (Build.VERSION.SDK_INT >= 33 &&
                ctx.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                perm.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            } else {
                TestNotifs.send(ctx)
                sent = true
            }
        },
    )
}

@Composable
private fun GuidePage(tick: Int, done: () -> Unit) {
    val ctx = LocalContext.current
    val access = remember(tick) { ZaptNotificationListenerService.enabled(ctx) }
    val battery = remember(tick) { batteryFree(ctx) }
    val appInfo = { open(ctx, Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + ctx.packageName))) }
    Page(title = "Set Up Zapt", onBack = done, immersive = true) {
        PageList {
            item { SectionHeader("1  Notification access") }
            item {
                GroupCard {
                    ArrowPreference(
                        title = "Allow Restricted Settings",
                        summary = "Android blocks the next step for apps not from the Play Store. In App Info, tap ⋮ (top right), then Allow restricted settings.",
                        startAction = tile(COUIIcons.Help, 0xFFFF9500),
                        cardListPosition = cardListPositionOf(0, 2),
                        onClick = appInfo,
                    )
                    ArrowPreference(
                        title = "Notification Access",
                        summary = "Turn on Zapt. It saves the notifications you get, on this phone only.",
                        startAction = tile(COUIIcons.Messages, 0xFF0A84FF),
                        statusText = if (access) "On" else "Set up",
                        cardListPosition = cardListPositionOf(1, 2),
                        onClick = { openAccess(ctx) },
                    )
                }
            }
            item { SectionHeader("2  Keep Zapt running") }
            item {
                GroupCard {
                    ArrowPreference(
                        title = "Battery: Unrestricted",
                        summary = "So Android does not stop Zapt in the background and miss notifications.",
                        startAction = tile(COUIIcons.Timer, 0xFF34C759),
                        statusText = if (battery) "On" else "Allow",
                        cardListPosition = cardListPositionOf(0, 2),
                        onClick = if (battery) null else ({ askBattery(ctx) }),
                    )
                    ArrowPreference(
                        title = "Auto Launch",
                        summary = "ColorOS: turn on Zapt in Auto launch, and Allow background activity in its battery page.",
                        startAction = tile(COUIIcons.Help, 0xFFFF9500),
                        cardListPosition = cardListPositionOf(1, 2),
                        onClick = { openBackground(ctx) },
                    )
                }
            }
            item { SectionHeader("3  Try it") }
            item { GroupCard { TestRow(cardListPositionOf(0, 1)) } }
            item {
                Note(
                    "Then open the log. You should see the test notifications with photos, a code with a Copy Code " +
                        "button, a picture, and a message marked Deleted that still shows what it said.",
                )
            }
            item {
                GroupCard {
                    ArrowPreference(
                        title = "Done",
                        summary = if (access) "Zapt is ready." else "You can come back here from Settings any time.",
                        startAction = tile(COUIIcons.Ok, 0xFF34C759),
                        cardListPosition = cardListPositionOf(0, 1),
                        onClick = done,
                    )
                }
            }
        }
    }
}

@Composable
private fun WordsPage(back: () -> Unit) {
    val ctx = LocalContext.current
    val accent = accentColor()
    var words by remember { mutableStateOf(Prefs.words(ctx)) }
    var input by remember { mutableStateOf("") }
    fun add() {
        val w = input.trim()
        if (w.isNotEmpty()) {
            Prefs.word(ctx, w, true)
            words = Prefs.words(ctx)
            input = ""
        }
    }
    Page(title = "Highlight Words", onBack = back, immersive = true) {
        PageList {
            item {
                GroupCard {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        TextField(
                            value = input,
                            onValueChange = { input = it },
                            modifier = Modifier.weight(1f),
                            label = "Add a word",
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { add() }),
                        )
                        Spacer(Modifier.width(12.dp))
                        Box(
                            Modifier.size(36.dp).clip(CircleShape).background(accent).clickable { add() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(COUIIcons.Add, contentDescription = "Add", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
            itemsIndexed(words, key = { _, w -> w }) { i, w ->
                val pos = cardListPositionOf(i, words.size)
                LazyGroupRow(pos, Modifier.animateItem()) {
                    ArrowPreference(
                        title = w,
                        statusText = "Remove",
                        cardListPosition = pos,
                        onClick = { Prefs.word(ctx, w, false); words = Prefs.words(ctx) },
                    )
                }
            }
            item { Note("Notifications that contain one of these words are highlighted in the log. Upper or lower case doesn't matter.") }
        }
    }
}

/** The launcher icons you can pick: Settings › App Icon. Each is an activity alias in the manifest. */
private val ICONS = listOf("z1", "z3", "z7", "z8")

private fun iconName(k: String) = when (k) {
    "z3" -> "Blue Stack"
    "z7" -> "Ice Fan"
    "z8" -> "Violet Layers"
    else -> "Violet Stack"
}

private fun iconRes(k: String) = when (k) {
    "z3" -> R.mipmap.ic_z3_fg
    "z7" -> R.mipmap.ic_z7_fg
    "z8" -> R.mipmap.ic_z8_fg
    else -> R.mipmap.ic_z1_fg
}

private fun heroRes(k: String) = when (k) {
    "z3" -> R.drawable.hero_z3
    "z7" -> R.drawable.hero_z7
    "z8" -> R.drawable.hero_z8
    else -> R.drawable.hero_z1
}

private fun setIcon(ctx: Context, k: String) {
    val pm = ctx.packageManager
    fun comp(x: String) = ComponentName(ctx.packageName, "com.zapt.notiflogger.Icon" + x.uppercase())
    // Turn the new one on first, so there is never a moment with no launcher icon.
    pm.setComponentEnabledSetting(comp(k), PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP)
    for (x in ICONS) {
        if (x != k) pm.setComponentEnabledSetting(comp(x), PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP)
    }
    Prefs.icon(ctx, k)
}

@Composable
private fun IconsPage(back: () -> Unit) {
    val ctx = LocalContext.current
    var cur by remember { mutableStateOf(Prefs.icon(ctx)) }
    Page(title = "App Icon", onBack = back, immersive = true) {
        PageList {
            item {
                GroupCard {
                    ICONS.forEachIndexed { i, k ->
                        RadioButtonPreference(
                            title = iconName(k),
                            selected = cur == k,
                            onClick = {
                                if (cur != k) {
                                    cur = k
                                    setIcon(ctx, k)
                                }
                            },
                            startAction = {
                                Box(Modifier.size(44.dp).clip(SquircleShape(12.dp))) {
                                    Image(painter = painterResource(iconRes(k)), contentDescription = null, modifier = Modifier.requiredSize(66.dp))
                                }
                            },
                            cardListPosition = cardListPositionOf(i, ICONS.size),
                        )
                    }
                }
            }
            item { Note("ColorOS may take Zapt off your home screen when the icon changes. Add it again from the app drawer.") }
        }
    }
}

// ---------------------------------------------------------------- keep, muted

@Composable
private fun RetentionPage(back: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var cur by remember { mutableIntStateOf(Prefs.retention(ctx)) }
    Page(title = "Keep Notifications", onBack = back, immersive = true) {
        PageList {
            item {
                GroupCard {
                    Prefs.RETENTIONS.forEachIndexed { i, days ->
                        RadioButtonPreference(
                            title = Prefs.retentionName(days),
                            selected = days == cur,
                            onClick = {
                                cur = days
                                Prefs.retention(ctx, days)
                                if (days > 0) {
                                    val cutoff = System.currentTimeMillis() - days * 86_400_000L
                                    scope.launch { withContext(Dispatchers.IO) { Store.deleteOlder(ctx, cutoff) } }
                                }
                            },
                            cardListPosition = cardListPositionOf(i, Prefs.RETENTIONS.size),
                        )
                    }
                }
            }
            item { Note("Older notifications are deleted on their own, on the phone.") }
        }
    }
}

@Composable
private fun LockAfterPage(back: () -> Unit) {
    val ctx = LocalContext.current
    var cur by remember { mutableIntStateOf(Prefs.lockAfter(ctx)) }
    Page(title = "Lock After", onBack = back, immersive = true) {
        PageList {
            item {
                GroupCard {
                    Prefs.LOCK_AFTERS.forEachIndexed { i, s ->
                        RadioButtonPreference(
                            title = Prefs.lockAfterName(s),
                            summary = if (s == 0) "Every time you leave Zapt or the screen turns off" else null,
                            selected = s == cur,
                            onClick = { cur = s; Prefs.lockAfter(ctx, s) },
                            cardListPosition = cardListPositionOf(i, Prefs.LOCK_AFTERS.size),
                        )
                    }
                }
            }
            item { Note("Picking a file or granting a permission from inside Zapt doesn't count as leaving. Closing Zapt from Recents always locks it.") }
        }
    }
}

@Composable
private fun MutedPage(back: () -> Unit) {
    val ctx = LocalContext.current
    val apps by produceState<List<Pair<String, String>>?>(null) {
        value = withContext(Dispatchers.IO) {
            val logged = Store.apps(ctx).map { it.pkg to it.app }
            val known = logged.map { it.first }.toSet()
            val extra = Prefs.muted(ctx).filter { it !in known }.map { it to ZaptNotificationListenerService.appName(ctx, it) }
            (logged + extra).sortedBy { it.second.lowercase() }
        }
    }
    Page(title = "Muted Apps", onBack = back, immersive = true) {
        PageList {
            val list = apps ?: return@PageList
            if (list.isEmpty()) {
                item { EmptyMessage(title = "No apps yet", subtitle = "Apps show up here once Zapt has logged one of their notifications.") }
                return@PageList
            }
            itemsIndexed(list, key = { _, a -> a.first }) { i, (pkg, name) ->
                val pos = cardListPositionOf(i, list.size)
                LazyGroupRow(pos) {
                    var muted by remember(pkg) { mutableStateOf(pkg in Prefs.muted(ctx)) }
                    SwitchPreference(
                        checked = muted,
                        onCheckedChange = { muted = it; Prefs.mute(ctx, pkg, it) },
                        title = name,
                        startAction = { AppIcon(pkg, 30.dp) },
                        cardListPosition = pos,
                    )
                }
            }
            item { Note("A muted app's new notifications are not logged. What is already in the log stays.") }
        }
    }
}

// ---------------------------------------------------------------- advanced, versions

@Composable
private fun AdvancedPage(back: () -> Unit, versions: () -> Unit, afterReset: () -> Unit) {
    val ctx = LocalContext.current
    var askReset by remember { mutableStateOf(false) }
    var backupState by remember { mutableStateOf<String?>(null) }
    var importState by remember { mutableStateOf<String?>(null) }
    val exportL = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) backupState = if (Backup.write(ctx, uri)) "Saved" else "Failed"
    }
    val importL = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) importState = if (Backup.read(ctx, uri)) "Imported" else "Not a Zapt backup"
    }
    if (askReset) {
        Confirm(
            "Reset App Settings?",
            "Every setting goes back to its default. The log stays.",
            "Reset",
            onConfirm = { Prefs.resetAll(ctx); afterReset() },
        ) { askReset = false }
    }
    Page(title = "Advanced", onBack = back, immersive = true) {
        PageList {
            item {
                GroupCard {
                    ArrowPreference(
                        title = "Back Up Settings",
                        startAction = tile(COUIIcons.UploadCloud, 0xFF0A84FF),
                        summary = "Save every setting to a file",
                        statusText = backupState,
                        cardListPosition = cardListPositionOf(0, 3),
                        onClick = { exportL.launch("zapt-settings.json") },
                    )
                    ArrowPreference(
                        title = "Import Backup",
                        startAction = tile(COUIIcons.Import, 0xFF0A84FF),
                        statusText = importState,
                        cardListPosition = cardListPositionOf(1, 3),
                        onClick = { importL.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) },
                    )
                    ArrowPreference(
                        title = "Reset App Settings",
                        startAction = tile(COUIIcons.Reset, 0xFFFF3B30),
                        summary = "Every setting back to its default",
                        cardListPosition = cardListPositionOf(2, 3),
                        onClick = { askReset = true },
                    )
                }
            }
            item {
                GroupCard {
                    ArrowPreference(
                        title = "Version History",
                        startAction = tile(COUIIcons.Notes, 0xFFFF9F0A),
                        summary = "Every Zapt version and what it changed",
                        statusText = remember { Updater.current(ctx) },
                        cardListPosition = cardListPositionOf(0, 1),
                        onClick = versions,
                    )
                }
            }
        }
    }
}

@Composable
private fun VersionsPage(back: () -> Unit) {
    val ctx = LocalContext.current
    val entries = remember { Changelog.load(ctx) }
    val current = remember { Updater.current(ctx) }
    Page(title = "Version History", onBack = back, immersive = true) {
        PageList {
            if (entries.isEmpty()) {
                item { Note("No release notes in this build.") }
            }
            entries.forEach { e ->
                item { SectionHeader(if (e.version == current) "${e.version} (installed)" else e.version) }
                item { Note(e.notes.ifBlank { "No notes." }) }
            }
        }
    }
}

// ---------------------------------------------------------------- updates

@Composable
private fun UpdatesPage(back: () -> Unit, tick: Int) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val current = remember { Updater.current(ctx) }
    var gen by remember { mutableIntStateOf(0) }   // re-read the saved check after each check
    val latest = remember(gen) { Updater.latest(ctx) }
    val notes = remember(gen) { Updater.notes(ctx) }
    val checked = remember(gen) { Updater.checked(ctx) }
    val available = remember(gen) { Updater.available(ctx) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    var progress by remember { mutableStateOf<String?>(null) }
    var auto by remember { mutableStateOf(Updater.auto(ctx)) }
    var notifyAsked by remember { mutableIntStateOf(0) }
    val changelog = remember { Changelog.load(ctx) }

    fun check() {
        if (busy) return
        busy = true; status = "Checking…"
        scope.launch {
            val r = withContext(Dispatchers.IO) { Updater.checkNow(ctx) }
            gen++
            status = when {
                r == null -> "Couldn't check"
                Updater.newer(r, current) -> "Update available"
                else -> "Up to date"
            }
            busy = false
        }
    }

    fun install() {
        if (busy) return
        busy = true; progress = "Downloading…"
        scope.launch {
            val f = withContext(Dispatchers.IO) { Updater.download(ctx) { p -> if (p >= 0) progress = "$p%" } }
            progress = if (f == null) "Download failed" else (withContext(Dispatchers.IO) { Updater.install(ctx, f) } ?: "Installing…")
            busy = false
        }
    }

    Page(title = "Updates", onBack = back, immersive = true) {
        PageList {
            item {
                GroupCard {
                    ArrowPreference(title = "Installed", statusText = Updater.label(current), startAction = tile(COUIIcons.Ok, 0xFF34C759), cardListPosition = cardListPositionOf(0, 2))
                    ArrowPreference(
                        title = "Latest",
                        startAction = tile(COUIIcons.Update, 0xFF0A84FF),
                        statusText = Updater.label(latest) ?: "Not checked yet",
                        summary = if (checked > 0) "Checked " + android.text.format.DateUtils.getRelativeTimeSpanString(checked) else null,
                        cardListPosition = cardListPositionOf(1, 2),
                    )
                }
            }
            item {
                GroupCard {
                    ArrowPreference(
                        title = "Check Now",
                        startAction = tile(COUIIcons.Refresh, 0xFF0A84FF),
                        statusText = status,
                        cardListPosition = cardListPositionOf(0, 2),
                        onClick = { check() },
                    )
                    ArrowPreference(
                        title = if (available) "Download and Install ${Updater.label(latest)}" else "Download and Install",
                        startAction = tile(COUIIcons.Download, 0xFF30B0C7),
                        summary = if (available) "Downloads inside Zapt, checks it is signed with Zapt's key, then Android asks you to confirm." else "No update to install.",
                        statusText = progress,
                        enabled = available && !busy,
                        cardListPosition = cardListPositionOf(1, 2),
                        onClick = { install() },
                    )
                }
            }
            item {
                GroupCard {
                    PrefSwitch(
                        title = "Beta Versions",
                        key = Updater.BETA,
                        pos = cardListPositionOf(0, 1),
                        summary = "Get test versions before everyone else. They may have bugs.",
                        icon = tile(COUIIcons.Promotions, 0xFFFF9500),
                        onChange = { Updater.betaChanged(ctx); status = null; check() },
                    )
                }
            }
            if (available && notes.isNotBlank()) {
                item { SectionHeader("What's new in ${Updater.label(latest)}") }
                item { Note(Changelog.tidyBody(notes)) }
            }
            val mine = changelog.firstOrNull { it.version == current }
            if (mine != null && mine.notes.isNotBlank()) {
                item { SectionHeader(if (available) "Installed: ${Updater.label(current)}" else "What's new in ${Updater.label(current)}") }
                item { Note(mine.notes) }
            }
            item { SectionHeader("Automatic Check") }
            item {
                GroupCard {
                    val canNotify = remember(gen, notifyAsked, tick) { Updater.canNotify(ctx) }
                    ArrowPreference(
                        title = "Update Notifications",
                        startAction = tile(COUIIcons.Alarm, 0xFFFF3B30),
                        summary = "One notification when an automatic check finds a new version.",
                        statusText = if (canNotify) "On" else "Allow",
                        cardListPosition = cardListPositionOf(0, 1),
                        onClick = if (canNotify) null else ({
                            (ctx as? ComponentActivity)?.requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 2)
                            notifyAsked++
                        }),
                    )
                }
            }
            item {
                GroupCard {
                    val modes = listOf("off" to "Off", "1" to "Every Day", "2" to "Every 2 Days", "5" to "Every 5 Days", "7" to "Every Week")
                    modes.forEachIndexed { i, (key, name) ->
                        RadioButtonPreference(
                            title = name,
                            summary = if (i == 0) "Only when you tap Check Now" else null,
                            selected = auto == key,
                            onClick = { auto = key; Updater.auto(ctx, key) },
                            cardListPosition = cardListPositionOf(i, modes.size),
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- credits

/** A small, quiet thank-you at the bottom of Settings: who made it, the source, and what it is built with. */
@Composable
private fun Credits() {
    val ctx = LocalContext.current
    val version = remember { Updater.current(ctx) }
    val dim = COUITheme.colorScheme.onSurfaceSecondary
    val link = remember { try { Color(ctx.getColor(android.R.color.system_accent1_400)) } catch (_: Throwable) { Color(0xFF0A84FF) } }
    fun web(url: String) {
        try {
            ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
        }
    }
    Column(
        Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            Modifier
                .clip(RoundedCornerShape(50))
                .clickable { web("https://github.com/Aem2512") }
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Image(
                painter = painterResource(R.drawable.ic_github),
                contentDescription = "GitHub",
                modifier = Modifier.size(20.dp),
                colorFilter = ColorFilter.tint(COUITheme.colorScheme.onSurface),
            )
            Text(text = "Made by Emre", fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(text = "@Aem2512", fontSize = 15.sp, color = dim)
        }
        Text(text = "Zapt $version · free and open source (GPL-3.0)", fontSize = 12.sp, color = dim)
        Text(
            text = "View the source on GitHub",
            fontSize = 13.sp,
            color = link,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .clickable { web("https://github.com/Aem2512/Zapt") }
                .padding(horizontal = 10.dp, vertical = 4.dp),
        )
        Text(text = "Built with COUI17 by TIANLI0", fontSize = 12.sp, color = dim)
    }
}
