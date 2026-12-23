package com.dadino.quickstart3.sample.inspector

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dadino.quickstart3.sample.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoopInspectorSheet(onDismiss: () -> Unit) {
	val entries by LoopInspector.entries.collectAsStateWithLifecycle()
	ModalBottomSheet(onDismissRequest = onDismiss) {
		Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
			Column(Modifier.weight(1f)) {
				Text(stringResource(R.string.inspector_title), style = MaterialTheme.typography.titleLarge)
				Text(
					stringResource(R.string.inspector_explanation),
					style = MaterialTheme.typography.bodySmall,
					color = MaterialTheme.colorScheme.onSurfaceVariant
				)
			}
			TextButton(onClick = LoopInspector::clear) { Text(stringResource(R.string.inspector_clear)) }
		}
		LazyColumn(Modifier.padding(top = 8.dp)) {
			items(entries, key = { it.id }) { entry ->
				EntryRow(entry)
				HorizontalDivider()
			}
		}
	}
}

@Composable
private fun EntryRow(entry: LoopInspector.Entry) {
	var expanded by rememberSaveable { mutableStateOf(false) }
	val isIn = entry.direction == LoopInspector.Direction.In
	Column(
		Modifier
			.fillMaxWidth()
			.clickable { expanded = !expanded }
			.padding(horizontal = 16.dp, vertical = 8.dp)
	) {
		Text(
			stringResource(if (isIn) R.string.inspector_in else R.string.inspector_out, entry.loop),
			style = MaterialTheme.typography.labelMedium,
			color = if (isIn) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
		)
		Text(
			entry.message,
			style = MaterialTheme.typography.bodySmall,
			fontFamily = FontFamily.Monospace,
			maxLines = if (expanded) Int.MAX_VALUE else 3,
			overflow = TextOverflow.Ellipsis
		)
	}
}
