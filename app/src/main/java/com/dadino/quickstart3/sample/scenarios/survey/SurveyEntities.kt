package com.dadino.quickstart3.sample.scenarios.survey

import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.core.entities.Signal
import com.dadino.quickstart3.flow.FlowState
import com.dadino.quickstart3.selectable.Id
import com.dadino.quickstart3.selectable.Selectable
import com.dadino.quickstart3.selectable.find

data class SurveyState(
	override val flow: SurveyFlow = SurveyFlow(SurveyStep.Ask(Question.Role)),
	val answers: Map<Question, Id> = emptyMap(),
	/** A question reopened from the review. */
	val editing: Question? = null,
	val isClosed: Boolean = false
) : FlowState<SurveyFlow, SurveyState, SurveyStep>(flow) {

	val path: List<Question> get() = Question.path(answers)

	fun answerTo(question: Question): Selectable? = question.options.find(answers[question])

	override val resultOnCloseMap: Map<String, Any>
		get() = path.mapNotNull { question -> answerTo(question)?.let { question.label to it.getMainText() } }.toMap()

	override fun getState() = this
	override fun updateWithFlow(flow: SurveyFlow) = copy(flow = flow)
}

sealed class SurveyEvent : Event() {
	data class OnAnswerSelected(val question: Question, val answer: Id) : SurveyEvent()
	data class OnEditClicked(val question: Question) : SurveyEvent()
	data object OnBackClicked : SurveyEvent()
	data object OnSubmitClicked : SurveyEvent()
}

sealed class SurveySignal : Signal() {
	data object ReadyForReview : SurveySignal()
}
