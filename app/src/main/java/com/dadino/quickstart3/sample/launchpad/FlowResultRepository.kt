package com.dadino.quickstart3.sample.launchpad

import com.dadino.quickstart3.base.Optional
import com.jakewharton.rxrelay2.BehaviorRelay
import io.reactivex.BackpressureStrategy
import io.reactivex.Flowable

data class FlowResult(val scenario: Scenario, val results: Map<String, Any>)

/** Carries what a flow returned in its CloseFlow signal back to the launchpad. */
class FlowResultRepository {

	private val relay = BehaviorRelay.createDefault<Optional<FlowResult>>(Optional.None)

	fun retrieve(): Flowable<Optional<FlowResult>> = relay.toFlowable(BackpressureStrategy.LATEST)

	fun publish(scenario: Scenario, results: Map<String, Any>) = relay.accept(Optional.create(FlowResult(scenario, results)))

	fun clear() = relay.accept(Optional.None)
}
