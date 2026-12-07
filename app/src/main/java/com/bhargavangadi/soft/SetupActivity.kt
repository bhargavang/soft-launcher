package com.bhargavangadi.soft

import android.app.role.RoleManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bhargavangadi.soft.ui.LocalSoft
import com.bhargavangadi.soft.ui.Segmented
import com.bhargavangadi.soft.ui.SoftTile
import com.bhargavangadi.soft.ui.T
import com.bhargavangadi.soft.ui.animatedSoft
import com.bhargavangadi.soft.ui.softGround
import com.bhargavangadi.soft.ui.softRaised
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** What opens when you tap Soft in your app list: add the clock widget, pick its text colour, and set up gestures. */
class SetupActivity : ComponentActivity() {
    private var refresh by mutableIntStateOf(0)
    private val askHomeRole = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { refresh++ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { SetupScreen(refresh, ::requestHomeRole) }
    }

    override fun onResume() {
        super.onResume()
        SoftClockWidget.updateAll(this) // re-pick white or dark text in case the wallpaper changed
        refresh++
    }

    private fun requestHomeRole() {
        if (Build.VERSION.SDK_INT >= 29) {
            val roles = getSystemService(RoleManager::class.java)
            if (roles != null && roles.isRoleAvailable(RoleManager.ROLE_HOME) && !roles.isRoleHeld(RoleManager.ROLE_HOME)) {
                askHomeRole.launch(roles.createRequestRoleIntent(RoleManager.ROLE_HOME))
                return
            }
        }
        SystemBits.homeSettings(this)
    }
}

private val isXiaomi = Build.MANUFACTURER.lowercase(Locale.ROOT) in setOf("xiaomi", "redmi", "poco")

@Composable
private fun SetupScreen(refresh: Int, requestHome: () -> Unit) {
    val context = LocalContext.current
    val colors = animatedSoft(isSystemInDarkTheme(), 300)
    // read fresh on every resume
    val widgets = remember(refresh) { SoftClockWidget.count(context) }
    val isHome = remember(refresh) { SystemBits.isDefaultHome(context) }
    var textMode by remember(refresh) { mutableStateOf(SoftClockWidget.textMode(context)) }
    var pinFailed by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalSoft provides colors) {
        val c = LocalSoft.current
        Column(
            Modifier
                .fillMaxSize()
                .softGround(c)
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 22.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            Column {
                T("Soft", 34.sp, c.ink, weight = FontWeight.Light)
                Spacer(Modifier.height(4.dp))
                T("A calm clock for an empty home screen.", 15.sp, c.muted, maxLines = 2)
            }

            Card {
                ClockPreview()
                Spacer(Modifier.height(18.dp))
                if (widgets > 0) {
                    T("It's on your home screen. Hold it to move or resize.", 14.sp, c.ink, maxLines = 2)
                } else {
                    SoftTile(
                        onClick = { pinFailed = !SoftClockWidget.requestPin(context) },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        radius = 25.dp, depth = 5.dp, blur = 12.dp,
                    ) { T("Add to home screen", 16.sp, c.ink, weight = FontWeight.Medium) }
                    if (pinFailed) {
                        Spacer(Modifier.height(10.dp))
                        T("Your home screen can't add it from here. Hold an empty spot on the home screen → Widgets → Soft → Soft clock.", 13.sp, c.muted, maxLines = 4)
                    }
                }
                Spacer(Modifier.height(18.dp))
                T("Text colour", 15.sp, c.ink, weight = FontWeight.Medium)
                Spacer(Modifier.height(2.dp))
                T("Auto picks white or dark to suit your wallpaper", 12.5.sp, c.muted, maxLines = 2)
                Spacer(Modifier.height(10.dp))
                Segmented(
                    listOf("Auto", "White", "Dark"),
                    when (textMode) { "light" -> 1; "dark" -> 2; else -> 0 },
                    {
                        textMode = listOf("auto", "light", "dark")[it]
                        SoftClockWidget.setTextMode(context, textMode)
                    },
                )
            }

            Card {
                T("No buttons, like iPhone", 18.sp, c.ink, weight = FontWeight.Medium)
                Spacer(Modifier.height(10.dp))
                val steps = if (isXiaomi) listOf(
                    "Settings → Apps → Default apps → Home app → System launcher. (Xiaomi turns gestures off with any other home app.)",
                    "Settings → Home screen → System navigation → Gestures.",
                    "Settings → Home screen → Home screen → With app drawer. Now swiping up opens all your apps.",
                    "Hold each icon on the home screen → Remove (apps stay in the app drawer). Then add the Soft clock.",
                ) else listOf(
                    "Settings → System → Gestures → System navigation → Gesture navigation (Samsung: Display → Navigation bar → Swipe gestures).",
                    "Keep your phone's own home screen and add the Soft clock, or use Soft as your home screen below.",
                )
                steps.forEachIndexed { i, s ->
                    T("${i + 1}.  $s", 13.5.sp, c.muted, maxLines = 4, lineHeight = 19.sp)
                    Spacer(Modifier.height(8.dp))
                }
                Spacer(Modifier.height(6.dp))
                SoftTile(
                    onClick = { SystemBits.openNavigationSettings(context) },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    radius = 24.dp, depth = 4.dp, blur = 10.dp,
                ) { T("Open Settings", 15.sp, c.ink, weight = FontWeight.Medium) }
            }

            Card {
                T("Soft home screen", 18.sp, c.ink, weight = FontWeight.Medium)
                Spacer(Modifier.height(6.dp))
                T(
                    if (isXiaomi) "Replaces your phone's home screen with Soft's. On Xiaomi this brings the buttons back."
                    else "Replaces your phone's home screen with Soft's: all your apps on swipeable pages.",
                    13.5.sp, c.muted, maxLines = 3, lineHeight = 19.sp,
                )
                Spacer(Modifier.height(14.dp))
                SoftTile(
                    onClick = { if (isHome) SystemBits.homeSettings(context) else requestHome() },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    radius = 24.dp, depth = 4.dp, blur = 10.dp,
                ) { T(if (isHome) "Soft is your home screen · Change" else "Use Soft as home screen", 15.sp, c.ink, weight = FontWeight.Medium) }
            }
        }
    }
}

@Composable
private fun Card(content: @Composable ColumnScope.() -> Unit) {
    val c = LocalSoft.current
    Column(Modifier.fillMaxWidth().softRaised(c, 28.dp).padding(20.dp), content = content)
}

/** How the widget looks: white text straight on a wallpaper (a soft navy stand-in here). */
@Composable
private fun ClockPreview() {
    val now = remember { System.currentTimeMillis() }
    val shadow = Shadow(Color(0x73000000), Offset(0f, 1.5f), 10f)
    Box(
        Modifier
            .fillMaxWidth()
            .height(170.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF55657A), Color(0xFF2A3344)))),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            T(SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date(now)), 14.sp, Color.White, weight = FontWeight.Medium, shadow = shadow, align = TextAlign.Center)
            T(SimpleDateFormat("h:mm", Locale.getDefault()).format(Date(now)), 72.sp, Color.White, weight = FontWeight.Light, shadow = shadow, letterSpacing = (-2).sp, align = TextAlign.Center)
        }
    }
}
