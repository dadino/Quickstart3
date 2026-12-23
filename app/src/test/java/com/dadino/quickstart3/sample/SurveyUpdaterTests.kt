package com.dadino.quickstart3.sample

import com.dadino.quickstart3.flow.CloseFlow
import com.dadino.quickstart3.flow.PublishFlowChange
import com.dadino.quickstart3.sample.scenarios.survey.Answers
import com.dadino.quickstart3.sample.scenarios.survey.Question
import com.dadino.quickstart3.sample.scenarios.survey.SurveyEvent
import com.dadino.quickstart3.sample.scenarios.survey.SurveySignal
import com.dadino.quickstart3.sample.scenarios.survey.SurveyUpdater
import com.dadino.quickstart3.selectable.Id
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SurveyUpdaterTests {

	private val flow = UpdaterRunner(SurveyUpdater())

	private fun steps() = flow.state.flow.getStepsToPublish(flow.state).keys.toList()
	private fun answer(question: Question, answer: Id) = flow.send(SurveyEvent.OnAnswerSelected(question, answer))

	@Test
	fun theNextQuestion_dependsOnTheAnswer() {
		answer(Question.Role, Answers.DEVELOPER)
		assertEquals(listOf("Role", "Platform"), steps())

		flow.send(SurveyEvent.OnBackClicked)
		answer(Question.Role, Answers.MANAGER)
		assertEquals(listOf("Role", "Rating"), steps())
	}

	@Test
	fun answeringEverything_opensTheReview() {
		answer(Question.Role, Answers.DESIGNER)
		answer(Question.Tool, Answers.PAPER)
		answer(Question.Rating, Answers.LOVE)

		assertEquals(listOf("Role", "Tool", "Rating", "Review"), steps())
		assertTrue(SurveySignal.ReadyForReview in flow.signals)
	}

	@Test
	fun changingTheRole_keepsOnlyTheAnswersStillAsked() {
		answer(Question.Role, Answers.DESIGNER)
		answer(Question.Tool, Answers.PAPER)
		answer(Question.Rating, Answers.LOVE)
		flow.send(SurveyEvent.OnEditClicked(Question.Role))
		assertEquals(listOf("Role"), steps())

		answer(Question.Role, Answers.DEVELOPER)
		assertEquals(setOf(Question.Role, Question.Rating), flow.state.answers.keys)
		assertEquals(listOf("Role", "Platform"), steps())
	}

	@Test
	fun anEventThatChangesNothing_doesNotPublishTheFlow() {
		answer(Question.Role, Answers.DEVELOPER)
		answer(Question.Role, Answers.DEVELOPER)

		assertTrue(flow.signals.none { it is PublishFlowChange<*> })
	}

	@Test
	fun submit_closesTheFlow_withTheAnswers() {
		answer(Question.Role, Answers.MANAGER)
		answer(Question.Rating, Answers.LIKE)
		flow.send(SurveyEvent.OnSubmitClicked)

		assertEquals(setOf("Role", "Rating"), flow.signals.filterIsInstance<CloseFlow>().single().results.keys)
	}

	@Test
	fun backFromTheFirstQuestion_closesTheFlow() {
		flow.send(SurveyEvent.OnBackClicked)

		assertTrue(flow.signals.filterIsInstance<CloseFlow>().single().results.isEmpty())
	}
}
