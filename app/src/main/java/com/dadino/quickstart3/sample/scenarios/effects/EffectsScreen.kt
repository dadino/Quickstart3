package com.dadino.quickstart3.sample.scenarios.effects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.base.Operation
import com.dadino.quickstart3.contextformattable.asFormattable
import com.dadino.quickstart3.sample.R
import com.dadino.quickstart3.sample.quickloop.collectMainState
import com.dadino.quickstart3.sample.ui.FormattableText
import com.dadino.quickstart3.sample.ui.OperationStatus
import com.dadino.quickstart3.sample.ui.ScenarioColumn
import com.dadino.quickstart3.sample.ui.ScenarioScaffold
import com.dadino.quickstart3.sample.ui.Section
import org.koin.androidx.compose.koinViewModel

@Composable
fun EffectsScreen(onBack: () -> Unit, viewModel: EffectsViewModel = koinViewModel()) {
	val state by viewModel.collectMainState()
	val onEvent: (Event) -> Unit = viewModel::receiveEvent

	ScenarioScaffold(title = R.string.effects_title.asFormattable(), onBack = onBack) { modifier ->
		ScenarioColumn(modifier) {
			Section(stringResource(R.string.effects_dice_title), stringResource(R.string.effects_dice_explanation)) {
				ButtonAndResult(
					button = stringResource(R.string.effects_dice_roll),
					result = state.dice?.toString() ?: "–",
					onClick = { onEvent(EffectsEvent.OnRollClicked) }
				)
			}
			Section(stringResource(R.string.effects_latest_title), stringResource(R.string.effects_latest_explanation)) {
				RequestsRow(state.latestOnly) { onEvent(EffectsEvent.OnLatestOnlyClicked) }
			}
			Section(stringResource(R.string.effects_every_title), stringResource(R.string.effects_every_explanation)) {
				RequestsRow(state.everyRequest) { onEvent(EffectsEvent.OnEveryRequestClicked) }
			}
			Section(stringResource(R.string.effects_downloads_title), stringResource(R.string.effects_downloads_explanation)) {
				state.downloads.forEach { DownloadRow(it, onEvent) }
				Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
					Text(stringResource(R.string.effects_downloads_combined), style = MaterialTheme.typography.labelLarge)
					OperationStatus(state.downloadsOperation)
				}
			}
			Section(stringResource(R.string.effects_load_title), stringResource(R.string.effects_load_explanation)) {
				Row(verticalAlignment = Alignment.CenterVertically) {
					Text(stringResource(R.string.effects_load_fail), Modifier.weight(1f))
					Switch(checked = state.failNextLoad, onCheckedChange = { onEvent(EffectsEvent.OnFailNextLoadChanged(it)) })
				}
				Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
					Button(onClick = { onEvent(EffectsEvent.OnLoadClicked) }, enabled = state.loadOperation !is Operation.InProgress) {
						Text(stringResource(if (state.loadOperation is Operation.Error) R.string.effects_load_retry else R.string.effects_load_start))
					}
					OperationStatus(state.loadOperation)
				}
				FormattableText(state.loadError, color = MaterialTheme.colorScheme.error)
			}
		}
	}
}

@Composable
private fun RequestsRow(requests: Requests, onClick: () -> Unit) = ButtonAndResult(
	button = stringResource(R.string.effects_send),
	result = stringResource(R.string.effects_requests, requests.sent, requests.answered),
	onClick = onClick
)

@Composable
private fun ButtonAndResult(button: String, result: String, onClick: () -> Unit) {
	Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
		Button(onClick = onClick) { Text(button) }
		Text(result, style = MaterialTheme.typography.titleMedium)
	}
}

@Composable
private fun DownloadRow(download: Download, onEvent: (Event) -> Unit) {
	Row(verticalAlignment = Alignment.CenterVertically) {
		Column(Modifier.weight(1f)) {
			Text(download.file)
			LinearProgressIndicator(progress = { download.progress / 100f }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp))
		}
		TextButton(onClick = { onEvent(EffectsEvent.OnDownloadClicked(download.file)) }) {
			Text(stringResource(if (download.operation is Operation.Idle) R.string.effects_download_start else R.string.effects_download_restart))
		}
		TextButton(
			onClick = { onEvent(EffectsEvent.OnCancelDownloadClicked(download.file)) },
			enabled = download.operation is Operation.InProgress
		) { Text(stringResource(R.string.effects_download_cancel)) }
	}
}
