package com.dadino.quickstart3.sample.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dadino.quickstart3.action.Action
import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.contextformattable.ContextFormattable
import com.dadino.quickstart3.icon.asIcon
import com.dadino.quickstart3.sample.R
import com.dadino.quickstart3.sample.inspector.LoopInspectorSheet
import kotlinx.coroutines.launch

/** The frame shared by all the screens: top bar with state-driven actions, loop inspector and snackbars. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScenarioScaffold(
	title: ContextFormattable,
	snackbar: SnackbarPresenter = rememberSnackbarPresenter(),
	onBack: (() -> Unit)? = null,
	actions: List<Action> = emptyList(),
	onEvent: (Event) -> Unit = {},
	content: @Composable (Modifier) -> Unit
) {
	var inspecting by rememberSaveable { mutableStateOf(false) }
	Scaffold(
		topBar = {
			TopAppBar(
				title = { FormattableText(title) },
				navigationIcon = {
					if (onBack != null) IconButton(onClick = onBack) {
						R.drawable.ic_back.asIcon().DrawnIcon(Modifier.size(24.dp), null, stringResource(R.string.back))
					}
				},
				actions = {
					actions.forEach { ActionIconButton(it, onEvent) }
					IconButton(onClick = { inspecting = true }) {
						R.drawable.ic_inspect.asIcon().DrawnIcon(Modifier.size(24.dp), null, stringResource(R.string.inspector_title))
					}
				}
			)
		},
		snackbarHost = { SnackbarHost(snackbar.hostState) }
	) { padding ->
		content(
			Modifier
				.fillMaxSize()
				.padding(padding)
				.imePadding()
		)
	}
	if (inspecting) LoopInspectorSheet(onDismiss = { inspecting = false })
}

/** A vertically scrolling body, for the scenarios that are a list of sections. */
@Composable
fun ScenarioColumn(modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
	Column(
		modifier = modifier
			.verticalScroll(rememberScrollState())
			.padding(16.dp),
		verticalArrangement = Arrangement.spacedBy(16.dp),
		content = content
	)
}

@Composable
fun Section(title: String, explanation: String? = null, content: @Composable ColumnScope.() -> Unit) {
	Card(Modifier.fillMaxWidth()) {
		Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
			Text(title, style = MaterialTheme.typography.titleMedium)
			if (explanation != null) {
				Text(explanation, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
			}
			content()
		}
	}
}

class SnackbarPresenter(val hostState: SnackbarHostState, private val present: (ContextFormattable) -> Unit) {
	fun show(message: ContextFormattable) = present(message)
}

@Composable
fun rememberSnackbarPresenter(): SnackbarPresenter {
	val context = LocalContext.current
	val scope = rememberCoroutineScope()
	return remember(context, scope) {
		val hostState = SnackbarHostState()
		SnackbarPresenter(hostState) { message ->
			scope.launch {
				hostState.currentSnackbarData?.dismiss()
				hostState.showSnackbar(message.format(context)?.toString().orEmpty())
			}
		}
	}
}
