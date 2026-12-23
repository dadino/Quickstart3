package com.dadino.quickstart3.sample.launchpad

import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.base.Optional
import com.dadino.quickstart3.contextformattable.ContextFormattable
import com.dadino.quickstart3.contextformattable.DotListFormattable
import com.dadino.quickstart3.contextformattable.asFormattable
import com.dadino.quickstart3.core.entities.SideEffect
import com.dadino.quickstart3.core.entities.Signal
import com.dadino.quickstart3.core.entities.State
import com.dadino.quickstart3.icon.ContextDrawable
import com.dadino.quickstart3.icon.asIcon
import com.dadino.quickstart3.ui.adapters.ListItem
import com.dadino.quickstart3.ui.adapters.ListItemMetadata
import com.dadino.quickstart3.ui.adapters.metadata

data class LaunchpadState(
	val scenarios: List<Scenario> = Scenario.entries,
	val lastResult: FlowResult? = null
) : State {

	fun getListItems(): List<ScenarioItem> = scenarios.map { scenario ->
		ScenarioItem(
			id = scenario.name,
			title = scenario.title.asFormattable(),
			description = scenario.description.asFormattable(),
			features = DotListFormattable(*scenario.features.map { it.asFormattable() }.toTypedArray()),
			icon = scenario.icon.asIcon(),
			onClick = LaunchpadEvent.OnScenarioClicked(scenario),
			metadata = metadata { showInCard = true }
		)
	}
}

data class ScenarioItem(
	val id: String,
	val title: ContextFormattable,
	val description: ContextFormattable,
	val features: ContextFormattable,
	val icon: ContextDrawable,
	val onClick: Event,
	override val metadata: ListItemMetadata
) : ListItem(metadata) {

	override fun getStringId() = "scenario:$id"
	override fun copyWithMetadata(metadata: ListItemMetadata): ListItem = copy(metadata = metadata)
}

sealed class LaunchpadEvent : Event() {
	data class OnScenarioClicked(val scenario: Scenario) : LaunchpadEvent()
	data object OnResultDismissed : LaunchpadEvent()
	data class SetFlowResult(val result: Optional<FlowResult>) : LaunchpadEvent()
}

sealed class LaunchpadSignal : Signal() {
	data class OpenScenario(val scenario: Scenario) : LaunchpadSignal()
}

sealed class LaunchpadEffect : SideEffect() {
	data object ObserveFlowResult : LaunchpadEffect()
	data object ClearFlowResult : LaunchpadEffect()
}
