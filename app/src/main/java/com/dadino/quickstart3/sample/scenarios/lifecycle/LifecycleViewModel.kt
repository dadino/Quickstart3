package com.dadino.quickstart3.sample.scenarios.lifecycle

import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.base.LifecycleEvent
import com.dadino.quickstart3.contextformattable.ExtendedResFormattable
import com.dadino.quickstart3.contextformattable.asFormattable
import com.dadino.quickstart3.core.components.BaseViewModel
import com.dadino.quickstart3.core.components.RxSingleSideEffectHandler
import com.dadino.quickstart3.core.components.Updater
import com.dadino.quickstart3.core.entities.Next
import com.dadino.quickstart3.core.entities.Next.Companion.justState
import com.dadino.quickstart3.core.entities.Next.Companion.stateAndEffect
import com.dadino.quickstart3.core.entities.Next.Companion.stateAndSignal
import com.dadino.quickstart3.core.entities.SideEffect
import com.dadino.quickstart3.core.entities.Start
import com.dadino.quickstart3.sample.R
import io.reactivex.Flowable
import java.util.Date
import java.util.concurrent.TimeUnit

const val TIME_FORMAT = "HH:mm:ss"

class LifecycleViewModel : BaseViewModel<LifecycleScenarioState>() {

	override fun updater(): Updater<LifecycleScenarioState> = LifecycleUpdater()
	override fun getSideEffectHandlers() = listOf(LoadGreetingHandler(), ScheduleSignalHandler())

	// Lifecycle events are opt-in, one by one
	override fun wantOnCreateEvent() = true
	override fun wantOnStartEvent() = true
	override fun wantOnResumeEvent() = true
	override fun wantOnPauseEvent() = true
	override fun wantOnStopEvent() = true
}

class LifecycleUpdater : Updater<LifecycleScenarioState> {

	override fun getInitialMainState() = LifecycleScenarioState()

	/** What the loop does as soon as it starts, before any event. */
	override fun start(): Start<LifecycleScenarioState> = Start.start(
		state = getInitialMainState(),
		signals = listOf(LifecycleScenarioSignal.Welcome),
		effects = listOf(LifecycleScenarioEffect.LoadGreeting)
	)

	override fun update(previous: LifecycleScenarioState, event: Event): Next<LifecycleScenarioState>? = when (event) {
		is LifecycleEvent                                 -> justState(previous.log("LifecycleEvent.${event.name()}".asFormattable()))
		is LifecycleScenarioEvent.SetGreeting             -> justState(
			previous.copy(greeting = event.greeting).log(R.string.lifecycle_log_greeting.asFormattable())
		)
		is LifecycleScenarioEvent.OnScheduleSignalClicked -> stateAndEffect(
			previous.copy(isSignalScheduled = true).log(R.string.lifecycle_log_scheduled.asFormattable()),
			LifecycleScenarioEffect.ScheduleSignal
		)
		is LifecycleScenarioEvent.OnSignalDue             -> stateAndSignal(
			previous.copy(isSignalScheduled = false).log(R.string.lifecycle_log_sent.asFormattable()),
			LifecycleScenarioSignal.Delayed(event.date)
		)
		is LifecycleScenarioEvent.OnSignalDelivered       -> justState(
			previous.log(ExtendedResFormattable(R.string.lifecycle_log_delivered, event.sentAt.asFormattable(TIME_FORMAT)))
		)
		else                                              -> null
	}

	private fun LifecycleEvent.name() = when (this) {
		LifecycleEvent.OnCreate  -> "OnCreate"
		LifecycleEvent.OnStart   -> "OnStart"
		LifecycleEvent.OnResume  -> "OnResume"
		LifecycleEvent.OnPause   -> "OnPause"
		LifecycleEvent.OnStop    -> "OnStop"
		LifecycleEvent.OnDestroy -> "OnDestroy"
	}
}

class LoadGreetingHandler : RxSingleSideEffectHandler<LifecycleScenarioEffect.LoadGreeting>() {
	override fun checkClass(effect: SideEffect) = effect is LifecycleScenarioEffect.LoadGreeting
	override fun effectToFlowable(effect: LifecycleScenarioEffect.LoadGreeting): Flowable<Event> =
		Flowable.timer(1, TimeUnit.SECONDS).map { LifecycleScenarioEvent.SetGreeting("Hello from a start effect") }
}

class ScheduleSignalHandler : RxSingleSideEffectHandler<LifecycleScenarioEffect.ScheduleSignal>(disposeOnNewEffect = true) {
	override fun checkClass(effect: SideEffect) = effect is LifecycleScenarioEffect.ScheduleSignal
	override fun effectToFlowable(effect: LifecycleScenarioEffect.ScheduleSignal): Flowable<Event> =
		Flowable.timer(5, TimeUnit.SECONDS).map { LifecycleScenarioEvent.OnSignalDue(Date()) }
}
