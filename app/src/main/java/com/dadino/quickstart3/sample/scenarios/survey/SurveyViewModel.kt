package com.dadino.quickstart3.sample.scenarios.survey

import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.core.components.BaseViewModel
import com.dadino.quickstart3.core.components.SideEffectHandler
import com.dadino.quickstart3.core.components.Updater
import com.dadino.quickstart3.core.entities.Next
import com.dadino.quickstart3.core.entities.Next.Companion.justState
import com.dadino.quickstart3.core.entities.Signal
import com.dadino.quickstart3.core.entities.Start
import com.dadino.quickstart3.flow.FlowUpdaterWithStepGeneration

class SurveyViewModel : BaseViewModel<SurveyState>() {
	override fun updater(): Updater<SurveyState> = SurveyUpdater()
	override fun getSideEffectHandlers(): List<SideEffectHandler> = emptyList()
}

class SurveyUpdater : FlowUpdaterWithStepGeneration<SurveyFlow, SurveyState, SurveyStep> {

	override fun getInitialMainState() = SurveyState()

	override fun start(): Start<SurveyState> = Start.start(getInitialMainState())

	/** The whole navigation of the flow: no step knows about the others. */
	override fun generateFlowStepsFromState(state: SurveyState): List<SurveyStep> {
		if (state.isClosed) return emptyList()
		val current = state.editing ?: state.path.firstOrNull { it !in state.answers }
		val asked = if (current == null) state.path else state.path.takeWhile { it != current } + current
		return asked.map { SurveyStep.Ask(it) } + listOfNotNull(SurveyStep.Review.takeIf { current == null })
	}

	override fun updateForFlow(previous: SurveyState, event: Event): Next<SurveyState>? = when (event) {
		is SurveyEvent.OnAnswerSelected -> {
			val answers = previous.answers + (event.question to event.answer)
			// Forget the answers to questions that are not on the new path, keep the others
			justState(previous.copy(answers = answers.filterKeys { it in Question.path(answers) }, editing = null))
		}
		is SurveyEvent.OnEditClicked    -> justState(previous.copy(editing = event.question))
		is SurveyEvent.OnSubmitClicked  -> justState(previous.copy(isClosed = true))
		is SurveyEvent.OnBackClicked    -> justState(goBack(previous))
		else                            -> null
	}

	private fun goBack(state: SurveyState): SurveyState {
		if (state.editing != null) return state.copy(editing = null)
		val lastAnswered = state.path.takeWhile { it in state.answers }.lastOrNull() ?: return state.copy(isClosed = true)
		return state.copy(answers = state.answers - lastAnswered)
	}

	override fun getSignalsForUpdatedFlow(
		previous: SurveyState,
		state: SurveyState,
		previousStep: SurveyStep?,
		currentStep: SurveyStep?
	): List<Signal> = if (currentStep is SurveyStep.Review) listOf(SurveySignal.ReadyForReview) else emptyList()
}
