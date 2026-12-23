package com.dadino.quickstart3.sample

import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.core.components.Updater
import com.dadino.quickstart3.core.entities.SideEffect
import com.dadino.quickstart3.core.entities.Signal
import com.dadino.quickstart3.core.entities.State

/** Feeds events to an updater as the loop does, keeping the state and what the last event produced. Updaters are pure, so no loop is needed. */
class UpdaterRunner<STATE : State>(private val updater: Updater<STATE>) {
	var state: STATE = updater.start().startState
		private set
	var signals: List<Signal> = emptyList()
		private set
	var effects: List<SideEffect> = emptyList()
		private set

	fun send(vararg events: Event): UpdaterRunner<STATE> {
		events.forEach { event ->
			val next = updater.internalUpdate(state, event)
			state = next.state ?: state
			signals = next.signals
			effects = next.effects
		}
		return this
	}
}
