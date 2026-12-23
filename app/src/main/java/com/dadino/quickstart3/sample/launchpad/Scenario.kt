package com.dadino.quickstart3.sample.launchpad

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.dadino.quickstart3.sample.R

/** The scenarios, in launchpad order. [features] are the library types each one shows, so they are not localized. */
enum class Scenario(
	@StringRes val title: Int,
	@StringRes val description: Int,
	@DrawableRes val icon: Int,
	val features: List<String>
) {
	Counter(
		R.string.counter_title, R.string.counter_description, R.drawable.ic_add,
		listOf("Updater", "Next", "NextBuilder", "sub-states", "Signal")
	),
	Effects(
		R.string.effects_title, R.string.effects_description, R.drawable.ic_bolt,
		listOf("SideEffectHandler", "disposeOnNewEffect", "keyed disposables", "Operation", "ErrorHandler")
	),
	Lifecycle(
		R.string.lifecycle_title, R.string.lifecycle_description, R.drawable.ic_bell,
		listOf("LifecycleEvent", "Start", "signal buffering")
	),
	Editor(
		R.string.editor_title, R.string.editor_description, R.drawable.ic_edit,
		listOf("ViewModelDecorator", "UpdaterDecorator", "skipEventEvaluation", "evaluateOnlyOnNullOrNoChanges")
	),
	Checkout(
		R.string.checkout_title, R.string.checkout_description, R.drawable.ic_cart,
		listOf("FlowUpdaterWithAdvancements", "FlowAdvancement", "PublishFlowChange", "CloseFlow")
	),
	Survey(
		R.string.survey_title, R.string.survey_description, R.drawable.ic_survey,
		listOf("FlowUpdaterWithStepGeneration", "Selectable", "CloseFlow")
	),
	Preferences(
		R.string.preferences_title, R.string.preferences_description, R.drawable.ic_tune,
		listOf("PrefBooleanRepository", "PrefIntRepository", "PrefLongRepository", "PrefStringRepository", "Optional")
	),
	Formatting(
		R.string.formatting_title, R.string.formatting_description, R.drawable.ic_format,
		listOf("ContextFormattable", "ContextColor", "ContextDrawable", "SurfaceColor")
	),
	Tasks(
		R.string.tasks_title, R.string.tasks_description, R.drawable.ic_tree,
		listOf("ListItem", "ListItemMetadata", "Indent", "SelectionType", "Action", "Id")
	),
	Classic(
		R.string.classic_title, R.string.classic_description, R.drawable.ic_views,
		listOf("BaseFragment", "VMStarter", "EventManager", "EventTransformer", "GenericAdapter", "LoadingSpinner")
	)
}
