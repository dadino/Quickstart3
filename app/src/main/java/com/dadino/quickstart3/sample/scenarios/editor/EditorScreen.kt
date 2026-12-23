package com.dadino.quickstart3.sample.scenarios.editor

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.dadino.quickstart3.contextformattable.ResFormattable
import com.dadino.quickstart3.contextformattable.asFormattable
import com.dadino.quickstart3.sample.R
import com.dadino.quickstart3.sample.quickloop.SignalEffect
import com.dadino.quickstart3.sample.quickloop.collectMainState
import com.dadino.quickstart3.sample.ui.OperationStatus
import com.dadino.quickstart3.sample.ui.ScenarioColumn
import com.dadino.quickstart3.sample.ui.ScenarioScaffold
import com.dadino.quickstart3.sample.ui.Section
import com.dadino.quickstart3.sample.ui.rememberSnackbarPresenter
import org.koin.androidx.compose.koinViewModel

@Composable
fun EditorScreen(onBack: () -> Unit, viewModel: EditorViewModel = koinViewModel()) {
	val state by viewModel.collectMainState()
	val snackbar = rememberSnackbarPresenter()
	SignalEffect(viewModel) { signal ->
		if (signal is EditorSignal.EventNotHandled) snackbar.show(ResFormattable(R.string.editor_signal_unhandled, signal.event))
	}

	ScenarioScaffold(title = R.string.editor_title.asFormattable(), snackbar = snackbar, onBack = onBack) { modifier ->
		ScenarioColumn(modifier) {
			OutlinedTextField(
				value = state.text,
				onValueChange = { viewModel.receiveEvent(EditorEvent.OnTextChanged(it)) },
				modifier = Modifier.fillMaxWidth(),
				label = { Text(stringResource(R.string.editor_note)) },
				supportingText = { Text(pluralStringResource(R.plurals.editor_edits, state.editCount, state.editCount)) },
				minLines = 3
			)
			Section(stringResource(R.string.editor_history_title), stringResource(R.string.editor_history_explanation)) {
				SwitchRow(stringResource(R.string.editor_enabled), state.isHistoryEnabled) {
					viewModel.receiveEvent(EditorEvent.OnHistoryEnabledChanged(it))
				}
				// Always enabled: with nothing to undo, the event ends up in the fallback decorator
				TextButton(onClick = { viewModel.receiveEvent(EditorEvent.OnUndoClicked) }) {
					Text(stringResource(R.string.editor_undo, state.history.size))
				}
			}
			Section(stringResource(R.string.editor_autosave_title), stringResource(R.string.editor_autosave_explanation)) {
				SwitchRow(stringResource(R.string.editor_enabled), state.isAutosaveEnabled) {
					viewModel.receiveEvent(EditorEvent.OnAutosaveEnabledChanged(it))
				}
				OperationStatus(state.saveOperation)
				Text(stringResource(R.string.editor_saved_text, state.savedText), style = MaterialTheme.typography.bodyMedium)
			}
			Section(stringResource(R.string.editor_fallback_title), stringResource(R.string.editor_fallback_explanation)) {
				TextButton(onClick = { viewModel.receiveEvent(EditorEvent.OnUnknownClicked) }) { Text(stringResource(R.string.editor_unknown)) }
			}
		}
	}
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
	Row(verticalAlignment = Alignment.CenterVertically) {
		Text(label, Modifier.weight(1f))
		Switch(checked = checked, onCheckedChange = onCheckedChange)
	}
}
