package cl.appescuelamarcelapaz.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Paleta Institucional Moderna: Azul profundo + Verde menta + Coral
private val LightColors = lightColorScheme(
    primary = Color(0xFF1A5F7A),        // Azul petróleo (principal)
    onPrimary = Color.White,
    primaryContainer = Color(0xFFA8DADC),
    onPrimaryContainer = Color(0xFF0B2B36),

    secondary = Color(0xFF2A9D8F),      // Verde menta (secundario)
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD8F3DC),
    onSecondaryContainer = Color(0xFF1B4332),

    tertiary = Color(0xFFE76F51),       // Coral (alertas/errores)
    onTertiary = Color.White,

    background = Color(0xFFF8F9FA),     // Gris muy claro
    onBackground = Color(0xFF1E1E1E),
    surface = Color.White,
    onSurface = Color(0xFF1E1E1E),
    error = Color(0xFFD62828),
    onError = Color.White
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA8DADC),
    onPrimary = Color(0xFF0B2B36),
    secondary = Color(0xFF76C893),
    onSecondary = Color(0xFF1B4332),
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    error = Color(0xFFEF476F)
)

@Composable
fun AppEscuelaMarcelaPazTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Desactivado para respetar nuestros colores
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography, // Usa tu Typography actual o el default
        content = content
    )
}