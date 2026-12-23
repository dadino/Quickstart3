package com.dadino.quickstart3.sample.scenarios.survey

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.contextformattable.asFormattable
import com.dadino.quickstart3.flow.CloseFlow
import com.dadino.quickstart3.sample.R
import com.dadino.quickstart3.sample.quickloop.SignalEffect
import com.dadino.quickstart3.sample.quickloop.collectMainState
import com.dadino.quickstart3.sample.ui.FormattableText
import com.dadino.quickstart3.sample.ui.ScenarioColumn
import com.dadino.quickstart3.sample.ui.ScenarioScaffold
import com.dadino.quickstart3.sample.ui.SelectableRow
import com.dadino.quickstart3.sample.ui.rememberSnackbarPresenter
import com.dadino.quickstart3.ui.adapters.SelectionType
import org.koin.androidx.compose.koinViewModel

@Composable
fun SurveyScreen(onClose: (Map<String, Any>) -> Unit, viewModel: SurveyViewModel = koinViewModel()) {
	val state by viewModel.collectMainState()
	val onEvent: (Event) -> Unit = viewModel::receiveEvent
	val snackbar = rememberSnackbarPresenter()
	SignalEffect(viewModel) { signal ->
		when (signal) {
			is SurveySignal.ReadyForReview -> snackbar.show(R.string.survey_signal_review.asFormattable())
			is CloseFlow                   -> onClose(signal.results)
		}
	}
	BackHandler { onEvent(SurveyEvent.OnBackClicked) }

	ScenarioScaffold(
		title = R.string.survey_title.asFormattable(),
		snackbar = snackbar,
		onBack = { onEvent(SurveyEvent.OnBackClicked) }
	) { modifier ->
		ScenarioColumn(modifier) {
			LinearProgressIndicator(
				progress = { state.answers.size / state.path.size.toFloat() },
				modifier = Modifier.fillMaxWidth()
			)
			when (val step = state.flow.getCurrentStep()) {
				is SurveyStep.Ask    -> AskStep(step.question, state, onEvent)
				is SurveyStep.Review -> ReviewStep(state, onEvent)
				null                 -> Unit
			}
		}
	}
}

@Composable
private fun AskStep(question: Question, state: SurveyState, onEvent: (Event) -> Unit) {
	Text(stringResource(question.title), style = MaterialTheme.typography.headlineSmall)
	Column {
		question.options.forEach { option ->
			SelectableRow(
				selectable = option,
				selected = option.getSelectionId() == state.answers[question],
				selectionType = SelectionType.SingleSelection,
				onClick = { onEvent(SurveyEvent.OnAnswerSelected(question, option.getSelectionId())) }
			)
		}
	}
	if (question == Question.Role) {
		Text(
			stringResource(R.string.survey_explanation),
			style = MaterialTheme.typography.bodyMedium,
			color = MaterialTheme.colorScheme.onSurfaceVariant
		)
	}
}

@Composable
private fun ReviewStep(state: SurveyState, onEvent: (Event) -> Unit) {
	Text(stringResource(R.string.survey_review), style = MaterialTheme.typography.headlineSmall)
	state.path.forEach { question ->
		Row(verticalAlignment = Alignment.CenterVertically) {
			Column(Modifier.weight(1f)) {
				Text(stringResource(question.title), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
				FormattableText(state.answerTo(question)?.getMainText())
			}
			TextButton(onClick = { onEvent(SurveyEvent.OnEditClicked(question)) }) { Text(stringResource(R.string.survey_edit)) }
		}
	}
	Text(
		stringResource(R.string.survey_review_explanation),
		style = MaterialTheme.typography.bodyMedium,
		color = MaterialTheme.colorScheme.onSurfaceVariant
	)
	Button(onClick = { onEvent(SurveyEvent.OnSubmitClicked) }, Modifier.fillMaxWidth()) { Text(stringResource(R.string.survey_submit)) }
}
