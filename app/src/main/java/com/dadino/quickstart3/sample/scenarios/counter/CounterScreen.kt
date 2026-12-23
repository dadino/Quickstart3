package com.dadino.quickstart3.sample.scenarios.counter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dadino.quickstart3.contextformattable.ResFormattable
import com.dadino.quickstart3.contextformattable.asFormattable
import com.dadino.quickstart3.icon.asIcon
import com.dadino.quickstart3.sample.R
import com.dadino.quickstart3.sample.quickloop.SignalEffect
import com.dadino.quickstart3.sample.quickloop.collectMainState
import com.dadino.quickstart3.sample.quickloop.collectSubState
import com.dadino.quickstart3.sample.quickloop.countEmissions
import com.dadino.quickstart3.sample.ui.ScenarioColumn
import com.dadino.quickstart3.sample.ui.ScenarioScaffold
import com.dadino.quickstart3.sample.ui.Section
import com.dadino.quickstart3.sample.ui.rememberSnackbarPresenter
import org.koin.androidx.compose.koinViewModel

@Composable
fun CounterScreen(onBack: () -> Unit, viewModel: CounterViewModel = koinViewModel()) {
	val state by viewModel.collectMainState()
	val badge by viewModel.collectSubState<CounterBadge>()
	val stateEmissions by viewModel.countEmissions(CounterState::class)
	val badgeEmissions by viewModel.countEmissions(CounterBadge::class)

	val snackbar = rememberSnackbarPresenter()
	SignalEffect(viewModel) { signal ->
		when (signal) {
			is CounterSignal.ShowValue        -> snackbar.show(ResFormattable(R.string.counter_signal_value, signal.count))
			is CounterSignal.ThresholdCrossed -> snackbar.show(
				(if (signal.isHigh) R.string.counter_signal_high else R.string.counter_signal_low).asFormattable()
			)
		}
	}

	ScenarioScaffold(title = R.string.counter_title.asFormattable(), snackbar = snackbar, onBack = onBack) { modifier ->
		ScenarioColumn(modifier) {
			Section(stringResource(R.string.counter_state_title), stringResource(R.string.counter_state_explanation)) {
				Row(
					Modifier.fillMaxWidth(),
					horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
					verticalAlignment = Alignment.CenterVertically
				) {
					CountButton(R.drawable.ic_remove, stringResource(R.string.counter_decrement)) { viewModel.receiveEvent(CounterEvent.OnDecrementClicked) }
					Text(state.count.toString(), style = MaterialTheme.typography.displayLarge)
					CountButton(R.drawable.ic_add, stringResource(R.string.counter_increment)) { viewModel.receiveEvent(CounterEvent.OnIncrementClicked) }
				}
				TextButton(onClick = { viewModel.receiveEvent(CounterEvent.OnResetClicked) }) { Text(stringResource(R.string.counter_reset)) }
				Text(pluralStringResource(R.plurals.counter_emissions, stateEmissions, stateEmissions), style = MaterialTheme.typography.labelLarge)
			}
			Section(
				stringResource(R.string.counter_sub_state_title),
				stringResource(R.string.counter_sub_state_explanation, CounterState.HIGH_THRESHOLD)
			) {
				Text(
					stringResource(if (badge.isHigh) R.string.counter_badge_high else R.string.counter_badge_low),
					style = MaterialTheme.typography.headlineSmall
				)
				Text(pluralStringResource(R.plurals.counter_emissions, badgeEmissions, badgeEmissions), style = MaterialTheme.typography.labelLarge)
			}
			Section(stringResource(R.string.counter_signal_title), stringResource(R.string.counter_signal_explanation)) {
				TextButton(onClick = { viewModel.receiveEvent(CounterEvent.OnShowValueClicked) }) { Text(stringResource(R.string.counter_show_value)) }
			}
		}
	}
}

@Composable
private fun CountButton(icon: Int, description: String, onClick: () -> Unit) {
	FilledIconButton(onClick = onClick) {
		icon.asIcon().DrawnIcon(Modifier.size(24.dp), LocalContentColor.current, description)
	}
}
