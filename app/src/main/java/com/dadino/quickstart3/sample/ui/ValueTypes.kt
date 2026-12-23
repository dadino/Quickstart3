package com.dadino.quickstart3.sample.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.aghajari.compose.text.AnnotatedText
import com.dadino.quickstart3.action.Action
import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.base.Operation
import com.dadino.quickstart3.contextformattable.ContextFormattable
import com.dadino.quickstart3.contextformattable.asFormattable
import com.dadino.quickstart3.sample.R
import com.dadino.quickstart3.selectable.Selectable
import com.dadino.quickstart3.ui.adapters.SelectionType

/** Compose renderers for the value types that travel inside states. */

@Composable
fun FormattableText(
	text: ContextFormattable?,
	modifier: Modifier = Modifier,
	style: TextStyle = LocalTextStyle.current,
	color: Color = LocalContentColor.current
) {
	val annotated = text?.asAnnotatedString() ?: return
	AnnotatedText(text = annotated, modifier = modifier, style = style, color = color)
}

@Composable
fun ActionButton(action: Action, onEvent: (Event) -> Unit, modifier: Modifier = Modifier, primary: Boolean = true) {
	val content: @Composable () -> Unit = {
		Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
			when {
				action.inProgress   -> CircularProgressIndicator(Modifier.size(18.dp), color = LocalContentColor.current, strokeWidth = 2.dp)
				action.icon != null -> action.icon?.DrawnIcon(Modifier.size(18.dp), LocalContentColor.current, null)
			}
			FormattableText(action.text)
		}
	}
	val onClick = { onEvent(action.eventOnClick) }
	if (primary) Button(onClick = onClick, modifier = modifier, enabled = action.enabled) { content() }
	else OutlinedButton(onClick = onClick, modifier = modifier, enabled = action.enabled) { content() }
}

@Composable
fun ActionIconButton(action: Action, onEvent: (Event) -> Unit) {
	val description = action.text?.format(LocalContext.current)?.toString()
	IconButton(onClick = { onEvent(action.eventOnClick) }, enabled = action.enabled) {
		if (action.inProgress) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
		else action.icon?.DrawnIcon(Modifier.size(24.dp), LocalContentColor.current, description)
	}
}

@Composable
fun SelectableRow(
	selectable: Selectable,
	selected: Boolean,
	selectionType: SelectionType,
	onClick: () -> Unit,
	modifier: Modifier = Modifier
) {
	Row(
		modifier = modifier
			.fillMaxWidth()
			.clickable(enabled = selectable.getSelectionEnabled(), onClick = onClick)
			.heightIn(min = 56.dp)
			.padding(vertical = 4.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(12.dp)
	) {
		when (selectionType) {
			SelectionType.SingleSelection   -> RadioButton(selected = selected, onClick = null)
			SelectionType.MultipleSelection -> Checkbox(checked = selected, onCheckedChange = null)
			SelectionType.NoSelection       -> Unit
		}
		selectable.getSelectionIcon()?.DrawnIcon(Modifier.size(24.dp), selectable.getSelectionColor()?.getComposeColor(), null)
		Column(Modifier.weight(1f)) {
			FormattableText(selectable.getMainText(), style = MaterialTheme.typography.bodyLarge)
			FormattableText(
				selectable.getSecondaryText(),
				style = MaterialTheme.typography.bodySmall,
				color = MaterialTheme.colorScheme.onSurfaceVariant
			)
		}
		FormattableText(selectable.getCounterText(), style = MaterialTheme.typography.labelLarge)
	}
}

@Composable
fun OperationStatus(operation: Operation, modifier: Modifier = Modifier) {
	val (text, color) = when (operation) {
		is Operation.Idle       -> R.string.operation_idle to MaterialTheme.colorScheme.onSurfaceVariant
		is Operation.InProgress -> R.string.operation_in_progress to MaterialTheme.colorScheme.primary
		is Operation.Done       -> R.string.operation_done to MaterialTheme.colorScheme.primary
		is Operation.Error      -> R.string.operation_error to MaterialTheme.colorScheme.error
	}
	FormattableText(text.asFormattable(), modifier, MaterialTheme.typography.labelLarge, color)
}
