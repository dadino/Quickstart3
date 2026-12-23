package com.dadino.quickstart3.sample.ui

import android.content.Context
import android.content.res.Configuration
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.dadino.quickstart3.color.IColorOnSurfaceRepository
import com.dadino.quickstart3.color.SurfaceColor

private val LightColors = lightColorScheme(
	primary = Color(0xFF1565C0),
	onPrimary = Color.White,
	primaryContainer = Color(0xFFD6E4FF),
	onPrimaryContainer = Color(0xFF001B3D),
	secondary = Color(0xFFB45309),
	onSecondary = Color.White,
	secondaryContainer = Color(0xFFFFE3C7),
	onSecondaryContainer = Color(0xFF2E1500),
	background = Color(0xFFF7F9FD),
	surface = Color(0xFFF7F9FD),
	surfaceContainer = Color(0xFFEDF1F8),
	surfaceContainerLow = Color(0xFFF2F5FB),
	surfaceContainerHighest = Color(0xFFE4E9F2)
)

private val DarkColors = darkColorScheme(
	primary = Color(0xFFA9C7FF),
	onPrimary = Color(0xFF003063),
	primaryContainer = Color(0xFF17477F),
	onPrimaryContainer = Color(0xFFD6E4FF),
	secondary = Color(0xFFFFB87A),
	onSecondary = Color(0xFF4B2700),
	secondaryContainer = Color(0xFF6B3A05),
	onSecondaryContainer = Color(0xFFFFE3C7),
	background = Color(0xFF10141B),
	surface = Color(0xFF10141B),
	surfaceContainer = Color(0xFF1B212B),
	surfaceContainerLow = Color(0xFF171C25),
	surfaceContainerHighest = Color(0xFF29303C)
)

@Composable
fun SampleTheme(content: @Composable () -> Unit) {
	MaterialTheme(colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors, content = content)
}

/** Tells the library which color is readable on each surface of the theme. */
object SampleColorOnSurfaceRepository : IColorOnSurfaceRepository {

	override fun getColorOnSurface(context: Context, muted: Boolean) = context.scheme().onSurface.toInt(muted)
	override fun getColorOnPrimary(context: Context, muted: Boolean) = context.scheme().onPrimary.toInt(muted)
	override fun getColorOnSecondary(context: Context, muted: Boolean) = context.scheme().onSecondary.toInt(muted)
	override fun getColorOnError(context: Context, muted: Boolean) = context.scheme().onError.toInt(muted)
	override fun getColorOnBackground(context: Context, muted: Boolean) = context.scheme().onBackground.toInt(muted)
	override fun getColorOnPrimarySurface(context: Context, muted: Boolean) = context.scheme().onPrimaryContainer.toInt(muted)

	private fun Context.scheme(): ColorScheme {
		val nightMode = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
		return if (nightMode == Configuration.UI_MODE_NIGHT_YES) DarkColors else LightColors
	}

	private fun Color.toInt(muted: Boolean) = copy(alpha = if (muted) 0.6f else 1f).toArgb()
}

/** The fill that corresponds to each SurfaceColor in this theme. */
@Composable
fun SurfaceColor.fill(): Color = when (this) {
	is SurfaceColor.PRIMARY         -> MaterialTheme.colorScheme.primary
	is SurfaceColor.SECONDARY       -> MaterialTheme.colorScheme.secondary
	is SurfaceColor.SURFACE         -> MaterialTheme.colorScheme.surface
	is SurfaceColor.BACKGROUND      -> MaterialTheme.colorScheme.background
	is SurfaceColor.ERROR           -> MaterialTheme.colorScheme.error
	is SurfaceColor.PRIMARY_SURFACE -> MaterialTheme.colorScheme.primaryContainer
}
