package com.dadino.quickstart3.sample.scenarios.lifecycle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dadino.quickstart3.contextformattable.ExtendedResFormattable
import com.dadino.quickstart3.contextformattable.asFormattable
import com.dadino.quickstart3.sample.R
import com.dadino.quickstart3.sample.quickloop.LifecycleEventsEffect
import com.dadino.quickstart3.sample.quickloop.SignalEffect
import com.dadino.quickstart3.sample.quickloop.collectMainState
import com.dadino.quickstart3.sample.ui.FormattableText
import com.dadino.quickstart3.sample.ui.ScenarioColumn
import com.dadino.quickstart3.sample.ui.ScenarioScaffold
import com.dadino.quickstart3.sample.ui.Section
import com.dadino.quickstart3.sample.ui.rememberSnackbarPresenter
import org.koin.androidx.compose.koinViewModel

@Composable
fun LifecycleScreen(onBack: () -> Unit, viewModel: LifecycleViewModel = koinViewModel()) {
	val state by viewModel.collectMainState()
	val snackbar = rememberSnackbarPresenter()

	LifecycleEventsEffect(viewModel)
	SignalEffect(viewModel) { signal ->
		when (signal) {
			is LifecycleScenarioSignal.Welcome -> snackbar.show(R.string.lifecycle_signal_welcome.asFormattable())
			is LifecycleScenarioSignal.Delayed -> {
				snackbar.show(ExtendedResFormattable(R.string.lifecycle_signal_delayed, signal.sentAt.asFormattable(TIME_FORMAT)))
				viewModel.receiveEvent(LifecycleScenarioEvent.OnSignalDelivered(signal.sentAt))
			}
		}
	}

	ScenarioScaffold(title = R.string.lifecycle_title.asFormattable(), snackbar = snackbar, onBack = onBack) { modifier ->
		ScenarioColumn(modifier) {
			Section(stringResource(R.string.lifecycle_signal_title), stringResource(R.string.lifecycle_signal_explanation)) {
				Button(
					onClick = { viewModel.receiveEvent(LifecycleScenarioEvent.OnScheduleSignalClicked) },
					enabled = !state.isSignalScheduled
				) {
					Text(stringResource(if (state.isSignalScheduled) R.string.lifecycle_signal_scheduled else R.string.lifecycle_signal_schedule))
				}
			}
			Section(stringResource(R.string.lifecycle_start_title), stringResource(R.string.lifecycle_start_explanation)) {
				Text(state.greeting ?: stringResource(R.string.operation_in_progress), style = MaterialTheme.typography.titleMedium)
			}
			Section(stringResource(R.string.lifecycle_timeline_title), stringResource(R.string.lifecycle_timeline_explanation)) {
				state.timeline.forEach { entry ->
					Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
						FormattableText(entry.date.asFormattable(TIME_FORMAT), color = MaterialTheme.colorScheme.onSurfaceVariant)
						FormattableText(entry.message)
					}
				}
			}
		}
	}
}
