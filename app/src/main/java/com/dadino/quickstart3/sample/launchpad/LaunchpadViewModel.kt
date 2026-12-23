package com.dadino.quickstart3.sample.launchpad

import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.base.NoOpEvent
import com.dadino.quickstart3.core.components.BaseViewModel
import com.dadino.quickstart3.core.components.RxSingleSideEffectHandler
import com.dadino.quickstart3.core.components.SingleSideEffectHandler
import com.dadino.quickstart3.core.components.Updater
import com.dadino.quickstart3.core.entities.Next
import com.dadino.quickstart3.core.entities.Next.Companion.justEffect
import com.dadino.quickstart3.core.entities.Next.Companion.justSignal
import com.dadino.quickstart3.core.entities.Next.Companion.justState
import com.dadino.quickstart3.core.entities.SideEffect
import com.dadino.quickstart3.core.entities.Start
import io.reactivex.Flowable

class LaunchpadViewModel(private val flowResults: FlowResultRepository) : BaseViewModel<LaunchpadState>() {

	override fun updater(): Updater<LaunchpadState> = LaunchpadUpdater()

	override fun getSideEffectHandlers() = listOf(
		ObserveFlowResultHandler(flowResults),
		ClearFlowResultHandler(flowResults)
	)
}

class LaunchpadUpdater : Updater<LaunchpadState> {

	override fun getInitialMainState() = LaunchpadState()

	override fun start(): Start<LaunchpadState> =
		Start.start(state = getInitialMainState(), effects = listOf(LaunchpadEffect.ObserveFlowResult))

	override fun update(previous: LaunchpadState, event: Event): Next<LaunchpadState>? = when (event) {
		is LaunchpadEvent.OnScenarioClicked -> justSignal(LaunchpadSignal.OpenScenario(event.scenario))
		is LaunchpadEvent.OnResultDismissed -> justEffect(LaunchpadEffect.ClearFlowResult)
		is LaunchpadEvent.SetFlowResult     -> justState(previous.copy(lastResult = event.result.element()))
		else                                -> null
	}
}

/** A side effect can stay subscribed: here it feeds the loop for as long as the view model lives. */
class ObserveFlowResultHandler(private val flowResults: FlowResultRepository) : RxSingleSideEffectHandler<LaunchpadEffect.ObserveFlowResult>() {

	override fun checkClass(effect: SideEffect) = effect is LaunchpadEffect.ObserveFlowResult

	override fun effectToFlowable(effect: LaunchpadEffect.ObserveFlowResult): Flowable<Event> =
		flowResults.retrieve().map { LaunchpadEvent.SetFlowResult(it) }
}

class ClearFlowResultHandler(private val flowResults: FlowResultRepository) : SingleSideEffectHandler<LaunchpadEffect.ClearFlowResult>() {

	override fun checkClass(effect: SideEffect) = effect is LaunchpadEffect.ClearFlowResult

	override fun effectToEvent(effect: LaunchpadEffect.ClearFlowResult): Event {
		flowResults.clear()
		return NoOpEvent // the loop ignores it: the new value arrives from ObserveFlowResultHandler
	}
}
