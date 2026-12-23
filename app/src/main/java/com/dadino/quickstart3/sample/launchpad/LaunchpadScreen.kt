package com.dadino.quickstart3.sample.launchpad

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dadino.quickstart3.contextformattable.ContextFormattable
import com.dadino.quickstart3.contextformattable.ExtendedResFormattable
import com.dadino.quickstart3.contextformattable.MapFormattable
import com.dadino.quickstart3.contextformattable.asFormattable
import com.dadino.quickstart3.icon.asIcon
import com.dadino.quickstart3.sample.R
import com.dadino.quickstart3.sample.quickloop.SignalEffect
import com.dadino.quickstart3.sample.quickloop.collectMainState
import com.dadino.quickstart3.sample.ui.FormattableText
import com.dadino.quickstart3.sample.ui.ScenarioScaffold
import org.koin.androidx.compose.koinViewModel

@Composable
fun LaunchpadScreen(onOpenScenario: (Scenario) -> Unit, viewModel: LaunchpadViewModel = koinViewModel()) {
	val state by viewModel.collectMainState()
	SignalEffect(viewModel) { signal ->
		if (signal is LaunchpadSignal.OpenScenario) onOpenScenario(signal.scenario)
	}

	// The result card is at the top: bring it on screen, but only the first time each result is shown
	val listState = rememberLazyListState()
	var shownResult by rememberSaveable { mutableIntStateOf(0) }
	LaunchedEffect(state.lastResult) {
		val result = state.lastResult.hashCode()
		if (state.lastResult != null && result != shownResult) listState.scrollToItem(0)
		shownResult = result
	}

	ScenarioScaffold(title = R.string.app_name.asFormattable()) { modifier ->
		LazyColumn(modifier, listState, contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
			item {
				FormattableText(R.string.launchpad_introduction.asFormattable(), color = MaterialTheme.colorScheme.onSurfaceVariant)
			}
			state.lastResult?.let { result ->
				item(key = "result") { FlowResultCard(result, onDismiss = { viewModel.receiveEvent(LaunchpadEvent.OnResultDismissed) }) }
			}
			items(state.getListItems(), key = { it.getStringId() }) { item ->
				ScenarioCard(item, onClick = { viewModel.receiveEvent(item.onClick) })
			}
		}
	}
}

@Composable
private fun ScenarioCard(item: ScenarioItem, onClick: () -> Unit) {
	Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
		Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
			item.icon.DrawnIcon(Modifier.size(28.dp), MaterialTheme.colorScheme.primary, null)
			Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
				FormattableText(item.title, style = MaterialTheme.typography.titleMedium)
				FormattableText(item.description, style = MaterialTheme.typography.bodyMedium)
				FormattableText(item.features, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
			}
		}
	}
}

@Composable
private fun FlowResultCard(result: FlowResult, onDismiss: () -> Unit) {
	Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
		Row(Modifier.padding(start = 16.dp, top = 8.dp, bottom = 16.dp), verticalAlignment = Alignment.CenterVertically) {
			Column(Modifier.weight(1f)) {
				FormattableText(
					ExtendedResFormattable(R.string.launchpad_result_title, result.scenario.title.asFormattable()),
					style = MaterialTheme.typography.titleMedium
				)
				FormattableText(result.describe())
			}
			IconButton(onClick = onDismiss) {
				R.drawable.ic_close.asIcon().DrawnIcon(Modifier.size(24.dp), null, stringResource(R.string.launchpad_result_dismiss))
			}
		}
	}
}

private fun FlowResult.describe(): ContextFormattable =
	if (results.isEmpty()) R.string.launchpad_result_empty.asFormattable()
	else MapFormattable(results.entries.associate { (key, value) ->
		key.asFormattable() to (value as? ContextFormattable ?: value.toString().asFormattable())
	})
