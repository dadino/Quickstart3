package com.dadino.quickstart3.sample.scenarios.counter

import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.core.components.BaseViewModel
import com.dadino.quickstart3.core.components.SideEffectHandler
import com.dadino.quickstart3.core.components.Updater
import com.dadino.quickstart3.core.entities.Next
import com.dadino.quickstart3.core.entities.Next.Companion.justSignal
import com.dadino.quickstart3.core.entities.NextBuilder
import com.dadino.quickstart3.core.entities.Start
import com.dadino.quickstart3.core.entities.State

class CounterViewModel : BaseViewModel<CounterState>() {
	override fun updater(): Updater<CounterState> = CounterUpdater()
	override fun getSideEffectHandlers(): List<SideEffectHandler> = emptyList()
}

class CounterUpdater : Updater<CounterState> {

	override fun getInitialMainState() = CounterState()

	/** A sub-state that is not declared here is silently dropped by the loop. */
	override fun getInitialSubStates(): List<State> = listOf(CounterBadge())

	override fun start(): Start<CounterState> = Start.start(getInitialMainState())

	override fun update(previous: CounterState, event: Event): Next<CounterState>? = when (event) {
		is CounterEvent.OnIncrementClicked -> setCount(previous, previous.count + 1)
		is CounterEvent.OnDecrementClicked -> setCount(previous, (previous.count - 1).coerceAtLeast(0))
		is CounterEvent.OnResetClicked     -> setCount(previous, 0)
		is CounterEvent.OnShowValueClicked -> justSignal(CounterSignal.ShowValue(previous.count))
		else                               -> null
	}

	private fun setCount(previous: CounterState, count: Int): Next<CounterState> {
		val updated = previous.copy(count = count)
		return NextBuilder<CounterState>()
			.state(updated)
			.addSignal(if (previous.isHigh != updated.isHigh) CounterSignal.ThresholdCrossed(updated.isHigh) else null)
			.build()
	}
}
