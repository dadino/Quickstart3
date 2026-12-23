package com.dadino.quickstart3.sample.scenarios.tasks

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.contextformattable.asFormattable
import com.dadino.quickstart3.icon.asIcon
import com.dadino.quickstart3.sample.R
import com.dadino.quickstart3.sample.quickloop.SignalEffect
import com.dadino.quickstart3.sample.quickloop.collectMainState
import com.dadino.quickstart3.sample.ui.FormattableText
import com.dadino.quickstart3.sample.ui.ScenarioScaffold
import com.dadino.quickstart3.sample.ui.rememberSnackbarPresenter
import com.dadino.quickstart3.ui.adapters.SelectionType
import com.dadino.quickstart3.ui.utils.Indent
import org.koin.androidx.compose.koinViewModel

private val INDENT_WIDTH = 24.dp

@Composable
fun TasksScreen(onBack: () -> Unit, viewModel: TasksViewModel = koinViewModel()) {
	val state by viewModel.collectMainState()
	val onEvent: (Event) -> Unit = viewModel::receiveEvent
	val snackbar = rememberSnackbarPresenter()
	SignalEffect(viewModel) { signal ->
		if (signal is TasksSignal.Deleted) snackbar.show(R.plurals.tasks_signal_deleted.asFormattable(signal.count))
	}

	ScenarioScaffold(
		title = if (state.selected.isEmpty()) R.string.tasks_title.asFormattable() else R.plurals.tasks_selected.asFormattable(state.selected.size),
		snackbar = snackbar,
		onBack = onBack,
		actions = state.getActions(),
		onEvent = onEvent
	) { modifier ->
		LazyColumn(modifier) {
			item {
				Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
					SelectionTypeChip(R.string.tasks_selection_single, SelectionType.SingleSelection, state, onEvent)
					SelectionTypeChip(R.string.tasks_selection_multiple, SelectionType.MultipleSelection, state, onEvent)
				}
			}
			items(state.getListItems(), key = { it.getStringId() }) { TaskRow(it, onEvent) }
			item {
				Text(
					stringResource(R.string.tasks_explanation),
					Modifier.padding(16.dp),
					style = MaterialTheme.typography.bodyMedium,
					color = MaterialTheme.colorScheme.onSurfaceVariant
				)
			}
		}
	}
}

@Composable
private fun SelectionTypeChip(text: Int, type: SelectionType, state: TasksState, onEvent: (Event) -> Unit) {
	FilterChip(
		selected = state.selectionType == type,
		onClick = { onEvent(TasksEvent.OnSelectionTypeChanged(type)) },
		label = { Text(stringResource(text)) }
	)
}

@Composable
private fun TaskRow(item: TaskItem, onEvent: (Event) -> Unit) {
	val redacted = item.metadata.redacted
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.background(if (item.selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
			.clickable(enabled = !redacted) { onEvent(TasksEvent.OnTaskClicked(item.id)) }
			.padding(start = 16.dp, end = 4.dp)
			.indentLines(item.indent, MaterialTheme.colorScheme.outline)
			.padding(start = INDENT_WIDTH * item.indent.indent)
			.heightIn(min = 52.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(12.dp)
	) {
		if (redacted) {
			Box(
				Modifier
					.size(width = 180.dp, height = 16.dp)
					.background(MaterialTheme.colorScheme.surfaceContainerHighest, RoundedCornerShape(4.dp))
			)
			return@Row
		}
		when (item.selectionType) {
			SelectionType.SingleSelection   -> RadioButton(selected = item.selected, onClick = null)
			SelectionType.MultipleSelection -> Checkbox(checked = item.selected, onCheckedChange = null)
			SelectionType.NoSelection       -> Unit
		}
		FormattableText(
			item.name,
			Modifier.weight(1f),
			style = if (item.done) LocalTextStyle.current.copy(textDecoration = TextDecoration.LineThrough) else LocalTextStyle.current
		)
		if (item.expanded != null) {
			IconButton(onClick = { onEvent(TasksEvent.OnExpandClicked(item.id)) }) {
				R.drawable.ic_expand.asIcon().DrawnIcon(
					Modifier
						.size(24.dp)
						.rotate(if (item.expanded) 90f else 0f),
					null,
					stringResource(if (item.expanded) R.string.tasks_collapse else R.string.tasks_expand)
				)
			}
		}
	}
}

/** Draws the branch that leads to this row, and the lines of the ancestors that continue below it. */
private fun Modifier.indentLines(indent: Indent, color: Color) = drawBehind {
	val step = INDENT_WIDTH.toPx()
	val stroke = 1.dp.toPx()
	fun x(level: Int) = step * (level - 1) + step / 2
	indent.activeParentLines.forEach { level ->
		drawLine(color, Offset(x(level), 0f), Offset(x(level), size.height), stroke)
	}
	if (indent.indent > 0) {
		val x = x(indent.indent)
		drawLine(color, Offset(x, 0f), Offset(x, if (indent.hasFollowingSibling) size.height else size.height / 2), stroke)
		drawLine(color, Offset(x, size.height / 2), Offset(step * indent.indent, size.height / 2), stroke)
	}
}
