package com.dadino.quickstart3.sample.scenarios.survey

import androidx.annotation.StringRes
import com.dadino.quickstart3.contextformattable.asFormattable
import com.dadino.quickstart3.flow.FlowStepWithGeneration
import com.dadino.quickstart3.flow.FlowWithStepGeneration
import com.dadino.quickstart3.sample.R
import com.dadino.quickstart3.selectable.Id
import com.dadino.quickstart3.selectable.Selectable
import com.dadino.quickstart3.selectable.SimpleSelectable
import com.dadino.quickstart3.selectable.toId

/** The updater rebuilds the steps at every event, so equality on their keys is what tells a real change from an identical flow. */
class SurveyFlow(root: SurveyStep, steps: List<SurveyStep> = listOf(root)) :
	FlowWithStepGeneration<SurveyFlow, SurveyState, SurveyStep>(root, steps) {

	override fun getFlow() = this
	override fun updateFlowWithSteps(steps: List<SurveyStep>) = SurveyFlow(root, steps)

	override fun equals(other: Any?) = other is SurveyFlow && other.steps.map { it.key } == steps.map { it.key }
	override fun hashCode() = steps.map { it.key }.hashCode()
}

sealed class SurveyStep(key: String) : FlowStepWithGeneration<SurveyState>(key) {
	class Ask(val question: Question) : SurveyStep(question.name)
	data object Review : SurveyStep("Review")
}

object Answers {
	val DEVELOPER = "developer".toId()
	val DESIGNER = "designer".toId()
	val MANAGER = "manager".toId()
	val ANDROID = "android".toId()
	val BACKEND = "backend".toId()
	val COMPOSE = "compose".toId()
	val VIEWS = "views".toId()
	val FIGMA = "figma".toId()
	val PAPER = "paper".toId()
	val LIKE = "like".toId()
	val LOVE = "love".toId()
}

enum class Question(val label: String, @StringRes val title: Int, val options: List<Selectable>) {
	Role(
		"Role", R.string.survey_question_role, listOf(
			option(Answers.DEVELOPER, R.string.survey_answer_developer),
			option(Answers.DESIGNER, R.string.survey_answer_designer),
			option(Answers.MANAGER, R.string.survey_answer_manager)
		)
	),
	Platform(
		"Platform", R.string.survey_question_platform, listOf(
			option(Answers.ANDROID, R.string.survey_answer_android),
			option(Answers.BACKEND, R.string.survey_answer_backend)
		)
	),
	Toolkit(
		"UI toolkit", R.string.survey_question_toolkit, listOf(
			option(Answers.COMPOSE, R.string.survey_answer_compose),
			option(Answers.VIEWS, R.string.survey_answer_views)
		)
	),
	Tool(
		"Tool", R.string.survey_question_tool, listOf(
			option(Answers.FIGMA, R.string.survey_answer_figma),
			option(Answers.PAPER, R.string.survey_answer_paper)
		)
	),
	Rating(
		"Rating", R.string.survey_question_rating, listOf(
			option(Answers.LIKE, R.string.survey_answer_like),
			option(Answers.LOVE, R.string.survey_answer_love)
		)
	);

	companion object {

		/** The questions to ask, given the answers so far. */
		fun path(answers: Map<Question, Id>): List<Question> = buildList {
			add(Role)
			when (answers[Role]) {
				Answers.DEVELOPER -> {
					add(Platform)
					if (answers[Platform] == Answers.ANDROID) add(Toolkit)
				}

				Answers.DESIGNER  -> add(Tool)
			}
			add(Rating)
		}
	}
}

private fun option(id: Id, @StringRes text: Int) = SimpleSelectable(id = id, mainText = text.asFormattable())
