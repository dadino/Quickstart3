package com.dadino.quickstart3.sample.scenarios.preferences

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.contextformattable.DateFormattable
import com.dadino.quickstart3.contextformattable.asFormattable
import com.dadino.quickstart3.sample.R
import com.dadino.quickstart3.sample.quickloop.SignalEffect
import com.dadino.quickstart3.sample.quickloop.collectMainState
import com.dadino.quickstart3.sample.ui.FormattableText
import com.dadino.quickstart3.sample.ui.ScenarioColumn
import com.dadino.quickstart3.sample.ui.ScenarioScaffold
import com.dadino.quickstart3.sample.ui.Section
import com.dadino.quickstart3.sample.ui.rememberSnackbarPresenter
import org.koin.androidx.compose.koinViewModel
import java.util.Date
import kotlin.math.roundToInt

@Composable
fun PreferencesScreen(onBack: () -> Unit, viewModel: PreferencesViewModel = koinViewModel()) {
	val state by viewModel.collectMainState()
	val onEvent: (Event) -> Unit = viewModel::receiveEvent
	val snackbar = rememberSnackbarPresenter()
	SignalEffect(viewModel) { signal ->
		if (signal is PreferencesSignal.ResetCompleted) snackbar.show(R.string.preferences_signal_reset.asFormattable())
	}

	ScenarioScaffold(title = R.string.preferences_title.asFormattable(), snackbar = snackbar, onBack = onBack) { modifier ->
		ScenarioColumn(modifier) {
			Section(stringResource(R.string.preferences_notifications_title), stringResource(R.string.preferences_notifications_explanation)) {
				Row(verticalAlignment = Alignment.CenterVertically) {
					Text(stringResource(R.string.preferences_notifications), Modifier.weight(1f))
					Switch(checked = state.notifications, onCheckedChange = { onEvent(PreferencesEvent.OnNotificationsChanged(it)) })
				}
			}
			Section(stringResource(R.string.preferences_text_size_title)) {
				Text(stringResource(R.string.preferences_text_size, state.textSize), fontSize = state.textSize.sp)
				Slider(
					value = state.textSize.toFloat(),
					onValueChange = { onEvent(PreferencesEvent.OnTextSizeChanged(it.roundToInt())) },
					valueRange = 12f..28f,
					steps = 7
				)
			}
			Section(stringResource(R.string.preferences_nickname_title), stringResource(R.string.preferences_nickname_explanation)) {
				Text(
					state.nickname?.let { stringResource(R.string.preferences_nickname_stored, it) }
						?: stringResource(R.string.preferences_nickname_none),
					style = MaterialTheme.typography.titleSmall
				)
				OutlinedTextField(
					value = state.nicknameDraft,
					onValueChange = { onEvent(PreferencesEvent.OnNicknameDraftChanged(it)) },
					modifier = Modifier.fillMaxWidth(),
					label = { Text(stringResource(R.string.preferences_nickname)) },
					singleLine = true
				)
				Button(onClick = { onEvent(PreferencesEvent.OnSaveNicknameClicked) }, enabled = state.canSaveNickname) {
					Text(stringResource(R.string.preferences_nickname_save))
				}
			}
			Section(stringResource(R.string.preferences_last_change_title), stringResource(R.string.preferences_last_change_explanation)) {
				Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
					FormattableText(
						state.lastChange?.let { DateFormattable(Date(it), "dd/MM/yyyy HH:mm:ss") } ?: R.string.preferences_last_change_never.asFormattable(),
						Modifier.weight(1f)
					)
					TextButton(onClick = { onEvent(PreferencesEvent.OnResetClicked) }) { Text(stringResource(R.string.preferences_reset)) }
				}
			}
		}
	}
}
