package com.dadino.quickstart3.sample.scenarios.lifecycle

import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.contextformattable.ContextFormattable
import com.dadino.quickstart3.core.entities.SideEffect
import com.dadino.quickstart3.core.entities.Signal
import com.dadino.quickstart3.core.entities.State
import java.util.Date

data class LifecycleScenarioState(
	val timeline: List<TimelineEntry> = emptyList(),
	val greeting: String? = null,
	val isSignalScheduled: Boolean = false
) : State {
	fun log(message: ContextFormattable) = copy(timeline = listOf(TimelineEntry(timeline.size, Date(), message)) + timeline)
}

data class TimelineEntry(val index: Int, val date: Date, val message: ContextFormattable)

sealed class LifecycleScenarioEvent : Event() {
	data class SetGreeting(val greeting: String) : LifecycleScenarioEvent()
	data object OnScheduleSignalClicked : LifecycleScenarioEvent()
	data class OnSignalDue(val date: Date) : LifecycleScenarioEvent()
	data class OnSignalDelivered(val sentAt: Date) : LifecycleScenarioEvent()
}

sealed class LifecycleScenarioSignal : Signal() {
	data object Welcome : LifecycleScenarioSignal()
	data class Delayed(val sentAt: Date) : LifecycleScenarioSignal()
}

sealed class LifecycleScenarioEffect : SideEffect() {
	data object LoadGreeting : LifecycleScenarioEffect()
	data object ScheduleSignal : LifecycleScenarioEffect()
}
