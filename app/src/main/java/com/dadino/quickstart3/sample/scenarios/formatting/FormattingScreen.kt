package com.dadino.quickstart3.sample.scenarios.formatting

import androidx.appcompat.content.res.AppCompatResources
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.color.SurfaceColor
import com.dadino.quickstart3.color.asHexColor
import com.dadino.quickstart3.color.colorOn
import com.dadino.quickstart3.contextformattable.RawHtmlModifier
import com.dadino.quickstart3.contextformattable.asFormattable
import com.dadino.quickstart3.icon.asCompletableIcon
import com.dadino.quickstart3.icon.asContextDrawable
import com.dadino.quickstart3.icon.asIcon
import com.dadino.quickstart3.sample.R
import com.dadino.quickstart3.sample.quickloop.collectMainState
import com.dadino.quickstart3.sample.ui.FormattableText
import com.dadino.quickstart3.sample.ui.ScenarioColumn
import com.dadino.quickstart3.sample.ui.ScenarioScaffold
import com.dadino.quickstart3.sample.ui.Section
import com.dadino.quickstart3.sample.ui.fill
import org.koin.androidx.compose.koinViewModel

@Composable
fun FormattingScreen(onBack: () -> Unit, viewModel: FormattingViewModel = koinViewModel()) {
	val state by viewModel.collectMainState()
	val onEvent: (Event) -> Unit = viewModel::receiveEvent

	ScenarioScaffold(title = R.string.formatting_title.asFormattable(), onBack = onBack) { modifier ->
		ScenarioColumn(modifier) {
			Section(stringResource(R.string.formatting_texts_title), stringResource(R.string.formatting_texts_explanation)) {
				Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
					Text(stringResource(R.string.formatting_quantity), Modifier.weight(1f))
					FilledTonalIconButton(onClick = { onEvent(FormattingEvent.OnLessClicked) }) {
						R.drawable.ic_remove.asIcon().DrawnIcon(Modifier.size(24.dp), null, stringResource(R.string.formatting_less))
					}
					Text(state.quantity.toString(), style = MaterialTheme.typography.titleLarge)
					FilledTonalIconButton(onClick = { onEvent(FormattingEvent.OnMoreClicked) }) {
						R.drawable.ic_add.asIcon().DrawnIcon(Modifier.size(24.dp), null, stringResource(R.string.formatting_more))
					}
				}
				state.texts.forEach { sample -> Labeled(sample.type) { FormattableText(sample.value) } }
			}
			Section(stringResource(R.string.formatting_html_title), stringResource(R.string.formatting_html_explanation)) {
				Labeled("HtmlFormattable") { FormattableText(state.html) }
				Labeled("RawHtmlModifier") {
					Text(
						state.html.format(LocalContext.current, RawHtmlModifier)?.toString().orEmpty(),
						style = MaterialTheme.typography.bodyMedium,
						fontFamily = FontFamily.Monospace
					)
				}
			}
			Section(stringResource(R.string.formatting_colors_title), stringResource(R.string.formatting_colors_explanation)) {
				state.colors.forEach { sample ->
					Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
						Box(
							Modifier
								.size(24.dp)
								.background(sample.value.getComposeColor(), CircleShape)
						)
						Text(sample.type)
					}
				}
			}
			Section(stringResource(R.string.formatting_surfaces_title), stringResource(R.string.formatting_surfaces_explanation)) {
				state.surfaces.forEach { SurfaceSample(it) }
			}
			Section(stringResource(R.string.formatting_icons_title), stringResource(R.string.formatting_icons_explanation, FormattingState.COMPLETE_QUANTITY)) {
				val context = LocalContext.current
				val drawable = remember(context) {
					AppCompatResources.getDrawable(context, R.drawable.ic_star)?.asContextDrawable(tint = "#D81B60".asHexColor())
				}
				Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
					IconSample("Icon") { R.drawable.ic_star.asIcon().DrawnIcon(Modifier.size(32.dp)) }
					IconSample("Completable") { R.drawable.ic_check.asCompletableIcon(state.isCompleted).DrawnIcon(Modifier.size(32.dp)) }
					IconSample("DrawableIcon") { drawable?.DrawnIcon(Modifier.size(32.dp)) }
				}
			}
		}
	}
}

@Composable
private fun Labeled(type: String, content: @Composable () -> Unit) {
	Column {
		Text(type, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
		content()
	}
}

/** The icon and the text ask for the color readable on their surface, without knowing which color it is. */
@Composable
private fun SurfaceSample(sample: Sample<SurfaceColor>) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.background(sample.value.fill(), RoundedCornerShape(8.dp))
			.padding(12.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(12.dp)
	) {
		R.drawable.ic_star.asIcon(shownOn = sample.value).DrawnIcon(Modifier.size(24.dp))
		Text(sample.type, color = sample.value.colorOn().getComposeColor())
	}
}

@Composable
private fun IconSample(name: String, icon: @Composable () -> Unit) {
	Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
		icon()
		Text(name, style = MaterialTheme.typography.labelMedium)
	}
}
