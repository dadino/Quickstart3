package com.dadino.quickstart3.sample.scenarios.counter

import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.core.entities.Signal
import com.dadino.quickstart3.core.entities.State

data class CounterState(val count: Int = 0) : State {

	val isHigh get() = count >= HIGH_THRESHOLD

	/** The badge is emitted only when it changes, so what renders it is untouched by most of the increments. */
	override fun getStatesToPropagate(isInitialization: Boolean, previousState: State): List<State> {
		val badgeChanged = (previousState as? CounterState)?.isHigh != isHigh
		return super.getStatesToPropagate(isInitialization, previousState) +
				if (isInitialization || badgeChanged) listOf(CounterBadge(isHigh)) else emptyList()
	}

	companion object {
		const val HIGH_THRESHOLD = 5
	}
}

data class CounterBadge(val isHigh: Boolean = false) : State

sealed class CounterEvent : Event() {
	data object OnIncrementClicked : CounterEvent()
	data object OnDecrementClicked : CounterEvent()
	data object OnResetClicked : CounterEvent()
	data object OnShowValueClicked : CounterEvent()
}

sealed class CounterSignal : Signal() {
	data class ShowValue(val count: Int) : CounterSignal()
	data class ThresholdCrossed(val isHigh: Boolean) : CounterSignal()
}
