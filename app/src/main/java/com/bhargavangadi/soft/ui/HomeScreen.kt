package com.bhargavangadi.soft.ui

import android.app.Activity
import android.os.Build
import android.provider.Settings
import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.bhargavangadi.soft.HomeModel
import com.bhargavangadi.soft.Overlay
import com.bhargavangadi.soft.SystemBits
import com.bhargavangadi.soft.data.AppEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Actions only the Activity can do (system dialogs). */
class HostActions(
    val requestHome: () -> Unit,
    val requestPermission: (String) -> Unit,
)

private val Glide = CubicBezierEasing(0.2f, 0.75f, 0.2f, 1f)

/** The app menu: a dark sheet, the same in light and dark mode (style 2). */
private val MenuBg = Color(0xF71F2634)
private val MenuInk = Color(0xFFEEF0F4)
private val MenuMuted = Color(0xFFA7AEBD)

/**
 * Style 2 "Centered": the home screen is your wallpaper with a centred date and clock, nothing else.
 * Swipe up anywhere for the app menu. Hold an empty spot for settings.
 */
@Composable
fun SoftApp(vm: HomeModel, host: HostActions) {
    val context = LocalContext.current
    val motionOn = remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
    }
    val colors = animatedSoft(isSystemInDarkTheme(), if (motionOn) 500 else 0)
    val darkText = when (vm.clockText) {
        "light" -> false
        "dark" -> true
        else -> vm.wallpaperIsLight
    }
    val wallText = if (darkText) WallText(Color(0xFF22314F), Color(0xFF2F3A50), Shadow(Color(0x40FFFFFF), Offset(0f, 1f), 8f))
    else WallText(Color.White, Color(0xF2FFFFFF), Shadow(Color(0x73000000), Offset(0f, 1.5f), 10f))
    SystemBars(darkIcons = vm.overlay != Overlay.Search && darkText)
    BackHandler { vm.closeOverlays() }

    CompositionLocalProvider(LocalSoft provides colors, LocalWallText provides wallText) {
        Box(Modifier.fillMaxSize()) {
            Home(vm, motionOn)
            AnimatedVisibility(
                visible = vm.overlay == Overlay.Search,
                enter = fadeIn(tween(160)) + slideInVertically(tween(if (motionOn) 340 else 0, easing = Glide)) { it / 3 },
                exit = fadeOut(tween(160)) + slideOutVertically(tween(if (motionOn) 240 else 0)) { it / 3 },
            ) { AppMenu(vm) }
            AnimatedVisibility(
                visible = vm.overlay == Overlay.Settings,
                enter = fadeIn(tween(180)) + slideInVertically(tween(320, easing = Glide)) { it / 4 },
                exit = fadeOut(tween(140)) + slideOutVertically(tween(200)) { it / 4 },
            ) { SettingsSheet(vm) }
            AnimatedVisibility(
                visible = vm.actionsFor != null,
                enter = fadeIn(tween(160)) + slideInVertically(tween(300, easing = Glide)) { it / 4 },
                exit = fadeOut(tween(140)) + slideOutVertically(tween(200)) { it / 4 },
            ) { ActionsSheet(vm) }
        }
    }
}

/** The matte ground with a faint light from the top-left (used by the Soft app screen). */
fun Modifier.softGround(c: SoftColors): Modifier = drawBehind {
    drawRect(c.ground)
    val big = size.maxDimension
    drawRect(Brush.radialGradient(listOf(c.glow, c.glow.copy(alpha = 0f)), center = Offset.Zero, radius = big * 0.95f))
    drawRect(Brush.radialGradient(listOf(c.shade, c.shade.copy(alpha = 0f)), center = Offset(size.width, size.height), radius = big * 0.9f))
}

/** Status bar icon colour; the ◁ ○ □ buttons always stay visible so nothing sits underneath them. */
@Composable
private fun SystemBars(darkIcons: Boolean) {
    val view = LocalView.current
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = darkIcons
            isAppearanceLightNavigationBars = false
            show(WindowInsetsCompat.Type.navigationBars())
        }
    }
}

@Composable
private fun rememberNow(): State<Long> = produceState(System.currentTimeMillis()) {
    while (true) {
        value = System.currentTimeMillis()
        delay(60_000 - value % 60_000 + 50)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Home(vm: HomeModel, motion: Boolean) {
    val context = LocalContext.current
    val wt = LocalWallText.current
    val now by rememberNow()
    val is24 = DateFormat.is24HourFormat(context)
    val time = remember(now, is24) { SimpleDateFormat(if (is24) "H:mm" else "h:mm", Locale.getDefault()).format(Date(now)) }
    val date = remember(now) { SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date(now)) }
    val drag = remember { mutableFloatStateOf(0f) }
    val key = vm.riseKey

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { drag.floatValue = 0f },
                    onDragEnd = { if (drag.floatValue < -90f) vm.openSearch() },
                    onVerticalDrag = { _, dy -> drag.floatValue += dy },
                )
            }
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
                onLongClickLabel = "Open Soft settings",
                onLongClick = { vm.overlay = Overlay.Settings },
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        val topGap = maxHeight * 0.11f
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(topGap))
            Column(Modifier.rise(0, key, motion), horizontalAlignment = Alignment.CenterHorizontally) {
                T(
                    date, 15.sp, wt.main, weight = FontWeight.Medium, shadow = wt.shadow, align = TextAlign.Center,
                    modifier = Modifier.noRippleClick { SystemBits.openCalendar(context) },
                )
                T(
                    time, 92.sp, wt.main, weight = FontWeight.Light, shadow = wt.shadow,
                    letterSpacing = (-2.5).sp, lineHeight = 96.sp, align = TextAlign.Center,
                    modifier = Modifier.noRippleClick { SystemBits.openClock(context) },
                )
            }
            Spacer(Modifier.weight(1f))
            if (!vm.hintSeen) {
                Column(
                    Modifier.padding(bottom = 18.dp).rise(1, key, motion).noRippleClick { vm.openSearch() },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Glyph("up", 22.dp, wt.main)
                    T("Swipe up for apps", 12.5.sp, wt.main, shadow = wt.shadow)
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Modifier.noRippleClick(onClick: () -> Unit): Modifier =
    this.combinedClickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)

/** Style 2's app menu: every app A–Z with its real icon; search at the bottom where the thumb is. */
@Composable
private fun AppMenu(vm: HomeModel) {
    val context = LocalContext.current
    val keyboard = LocalSoftwareKeyboardController.current
    var query by remember { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    val list = remember(vm.apps, query) {
        if (query.isBlank()) vm.apps else vm.apps.filter { it.label.contains(query.trim(), ignoreCase = true) }
    }
    // pulling down past the top of the list closes the menu
    val pull = remember { mutableFloatStateOf(0f) }
    val closeOnPull = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (available.y > 0f) {
                    pull.floatValue += available.y
                    if (pull.floatValue > 160f) { pull.floatValue = 0f; keyboard?.hide(); vm.closeOverlays() }
                } else pull.floatValue = 0f
                return Offset.Zero
            }
        }
    }
    fun open(app: AppEntry) {
        keyboard?.hide()
        vm.launch(app)
        vm.closeOverlays()
    }

    Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars).padding(top = 10.dp)) {
        Column(
            Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(MenuBg)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp),
        ) {
            // grab handle: drag it down to close
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .pointerInput(Unit) {
                        var d = 0f
                        detectVerticalDragGestures(
                            onDragStart = { d = 0f },
                            onDragEnd = { if (d > 60f) { keyboard?.hide(); vm.closeOverlays() } },
                            onVerticalDrag = { _, dy -> d += dy },
                        )
                    },
                contentAlignment = Alignment.Center,
            ) { Box(Modifier.size(38.dp, 4.dp).background(MenuInk.copy(alpha = 0.25f), RoundedCornerShape(2.dp))) }

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.weight(1f).nestedScroll(closeOnPull),
                contentPadding = PaddingValues(top = 6.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                items(list, key = { it.key }) { app ->
                    MenuCell(vm, app, onClick = { open(app) }, onLongClick = { keyboard?.hide(); vm.actionsFor = app })
                }
                if (list.isEmpty() && query.isNotBlank()) {
                    item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                        Box(
                            Modifier.fillMaxWidth().height(56.dp).noRippleClick { SystemBits.webSearch(context, query) },
                            contentAlignment = Alignment.Center,
                        ) { T("Search the web for “${query.trim()}”", 15.sp, MenuInk, weight = FontWeight.Medium) }
                    }
                }
            }

            Row(
                Modifier
                    .padding(top = 6.dp, bottom = 10.dp)
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Glyph("search", 18.dp, MenuMuted)
                Spacer(Modifier.width(10.dp))
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = TextStyle(color = MenuInk, fontSize = 16.sp),
                    cursorBrush = SolidColor(Color(0xFFD9A77D)),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {
                        val first = list.firstOrNull()
                        if (first != null) open(first) else if (query.isNotBlank()) SystemBits.webSearch(context, query)
                    }),
                    modifier = Modifier.weight(1f).focusRequester(focus).semantics { contentDescription = "Search apps" },
                    decorationBox = { inner ->
                        Box {
                            if (query.isEmpty()) T("Search apps", 16.sp, MenuMuted)
                            inner()
                        }
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MenuCell(vm: HomeModel, app: AppEntry, onClick: () -> Unit, onLongClick: () -> Unit) {
    val icon by produceState<ImageBitmap?>(vm.cachedFullIcon(app), app.key) {
        if (value == null) value = withContext(Dispatchers.Default) { vm.fullIcon(app) }
    }
    Column(
        Modifier
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = androidx.compose.ui.semantics.Role.Button,
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val i = icon
        if (i != null) Image(i, contentDescription = null, modifier = Modifier.size(52.dp))
        else Box(Modifier.size(52.dp).background(MenuInk.copy(alpha = 0.08f), RoundedCornerShape(16.dp)))
        Spacer(Modifier.height(6.dp))
        T(app.label, 11.5.sp, MenuInk, align = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp))
    }
}

/** Hold an app in the menu: app info or uninstall. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ActionsSheet(vm: HomeModel) {
    val c = LocalSoft.current
    val context = LocalContext.current
    val app = vm.actionsFor ?: return
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.3f))
            .noRippleClick { vm.actionsFor = null },
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(14.dp)
                .fillMaxWidth()
                .softRaised(c, 28.dp)
                .noRippleClick {}
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            T(app.label, 20.sp, c.ink, weight = FontWeight.Medium)
            SheetButton("Open") { vm.launch(app); vm.closeOverlays() }
            SheetButton("App info") { SystemBits.appInfo(context, app.pkg); vm.actionsFor = null }
            SheetButton("Uninstall") { SystemBits.uninstall(context, app.pkg); vm.actionsFor = null }
        }
    }
}

/** Hold an empty spot on the home screen. */
@Composable
private fun SettingsSheet(vm: HomeModel) {
    val c = LocalSoft.current
    val context = LocalContext.current
    val xiaomi = Build.MANUFACTURER.lowercase(Locale.ROOT) in setOf("xiaomi", "redmi", "poco")
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.25f))
            .noRippleClick { vm.overlay = Overlay.None },
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(14.dp)
                .fillMaxWidth()
                .softRaised(c, 30.dp)
                .noRippleClick {}
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            T("Soft", 30.sp, c.ink, weight = FontWeight.Light)
            Column {
                T("Clock colour", 15.sp, c.ink, weight = FontWeight.Medium)
                Spacer(Modifier.height(2.dp))
                T("Auto picks white or dark to suit your wallpaper", 12.5.sp, c.muted, maxLines = 2)
                Spacer(Modifier.height(10.dp))
                Segmented(
                    listOf("Auto", "White", "Dark"),
                    when (vm.clockText) { "light" -> 1; "dark" -> 2; else -> 0 },
                    { vm.chooseClockText(listOf("auto", "light", "dark")[it]) },
                )
            }
            if (xiaomi) {
                T(
                    "Want swipe gestures instead of the buttons? Xiaomi only allows them on its own home screen: " +
                        "switch the home app below to System launcher, then open the Soft app for the clock widget.",
                    13.sp, c.muted, maxLines = 5, lineHeight = 18.sp,
                )
            }
            SheetButton("Change home app") { SystemBits.homeSettings(context) }
            T("Swipe up for apps. Hold an app for info or uninstall.", 12.sp, c.muted, maxLines = 2)
        }
    }
}

@Composable
private fun SheetButton(text: String, onClick: () -> Unit) {
    val c = LocalSoft.current
    SoftTile(onClick = onClick, modifier = Modifier.fillMaxWidth().height(48.dp), radius = 24.dp, depth = 4.dp, blur = 10.dp) {
        T(text, 15.sp, c.ink, weight = FontWeight.Medium)
    }
}
