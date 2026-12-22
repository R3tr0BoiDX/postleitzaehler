package r3tr0boidx.postleitzaehler

import android.app.UiModeManager
import android.content.Context
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

enum class Design(@StringRes val label: Int) {
    System(R.string.theme_system), Light(R.string.theme_light), Dark(R.string.theme_dark)
}

@Composable
fun Design.isDark() = when (this) {
    Design.System -> isSystemInDarkTheme()
    Design.Light -> false
    Design.Dark -> true
}

/** From Android 12 on, the start-up screen can follow the choice too. */
fun Context.applyToSplash(design: Design) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    getSystemService(UiModeManager::class.java).setApplicationNightMode(
        when (design) {
            Design.System -> UiModeManager.MODE_NIGHT_AUTO
            Design.Light -> UiModeManager.MODE_NIGHT_NO
            Design.Dark -> UiModeManager.MODE_NIGHT_YES
        }
    )
}

/** Dark status bar icons on a light app and the other way round. */
fun ComponentActivity.matchSystemBars(dark: Boolean) {
    val style = SystemBarStyle.auto(0, 0) { dark }
    enableEdgeToEdge(style, style)
}

@Composable
fun AppTheme(dark: Boolean, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val colors = when {
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S -> if (dark) blueDark else blueLight
        dark -> dynamicDarkColorScheme(context)
        else -> dynamicLightColorScheme(context)
    }
    MaterialExpressiveTheme(colors, content = content)
}

val colorScheme @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme
val typography @Composable @ReadOnlyComposable get() = MaterialTheme.typography
val shapes @Composable @ReadOnlyComposable get() = MaterialTheme.shapes

// Delete is tinted red and Enter green on every phone, whatever the wallpaper colours are.
@Composable
fun deleteColors(dark: Boolean) =
    if (dark) ButtonDefaults.buttonColors(Color(0xFF4F3032), Color(0xFFE0E6ED))
    else ButtonDefaults.buttonColors(Color(0xFFF6D5D2), Color(0xFF141D26))

@Composable
fun enterColors(dark: Boolean) =
    if (dark) ButtonDefaults.buttonColors(Color(0xFF2F5A3A), Color(0xFFC8F0CF), Color(0xFF232C26), Color(0xFF8F9AA5))
    else ButtonDefaults.buttonColors(Color(0xFFA5DCAE), Color(0xFF0B3D1A), Color(0xFFDDE8DF), Color(0xFF5A6570))

// Android 11 has no wallpaper colours.
private val blueLight = lightColorScheme(
    primary = Color(0xFF00629D), onPrimary = Color.White,
    primaryContainer = Color(0xFFCFE5FF), onPrimaryContainer = Color(0xFF001D33),
    secondaryContainer = Color(0xFFE0E9F3), onSecondaryContainer = Color(0xFF141D26),
    tertiaryContainer = Color(0xFFFFDCC2), onTertiaryContainer = Color(0xFF4A2300),
    background = Color(0xFFF7F9FF), onBackground = Color(0xFF141D26),
    surface = Color(0xFFF7F9FF), onSurface = Color(0xFF141D26), onSurfaceVariant = Color(0xFF42505E),
    surfaceContainerLow = Color(0xFFF1F4FA), surfaceContainer = Color(0xFFEDF1F8),
    surfaceContainerHigh = Color(0xFFE9EFF8), surfaceContainerHighest = Color(0xFFE0E9F3),
    inverseSurface = Color(0xFF2B3540), inverseOnSurface = Color(0xFFEEF3FA), inversePrimary = Color(0xFF9CCBFF),
)
private val blueDark = darkColorScheme(
    primary = Color(0xFF9CCBFF), onPrimary = Color(0xFF00253F),
    primaryContainer = Color(0xFF004A77), onPrimaryContainer = Color(0xFFCFE5FF),
    secondaryContainer = Color(0xFF28313A), onSecondaryContainer = Color(0xFFE0E6ED),
    tertiaryContainer = Color(0xFF6A3B10), onTertiaryContainer = Color(0xFFFFDCC2),
    background = Color(0xFF101418), onBackground = Color(0xFFE0E6ED),
    surface = Color(0xFF101418), onSurface = Color(0xFFE0E6ED), onSurfaceVariant = Color(0xFFB4C0CC),
    surfaceContainerLow = Color(0xFF161C21), surfaceContainer = Color(0xFF191F25),
    surfaceContainerHigh = Color(0xFF1C2329), surfaceContainerHighest = Color(0xFF28313A),
    inverseSurface = Color(0xFFDFE6EE), inverseOnSurface = Color(0xFF1B242C), inversePrimary = Color(0xFF00629D),
)
