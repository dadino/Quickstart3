package com.dadino.quickstart3.sample.quickloop

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.dadino.quickstart3.core.components.BaseViewModel
import com.dadino.quickstart3.core.entities.Signal
import com.dadino.quickstart3.core.entities.State
import io.reactivex.Flowable
import io.reactivex.android.schedulers.AndroidSchedulers
import kotlin.reflect.KClass
import androidx.compose.runtime.State as ComposeState

/*
 * Everything needed to use a BaseViewModel from Compose:
 *
 *   val state by viewModel.collectMainState()
 *   val badge by viewModel.collectSubState<CounterBadge>()
 *   SignalEffect(viewModel) { signal -> ... }
 *   LifecycleEventsEffect(viewModel)
 *   Button(onClick = { viewModel.receiveEvent(SomeEvent) })
 */

/**
 * The main state of the loop.
 *
 * Values are written to the Compose state on the thread that produced them, without hopping through a scheduler:
 * an event sent from the UI is already reflected in the state when receiveEvent returns, which text fields rely on.
 */
@Composable
fun <STATE : State> BaseViewModel<STATE>.collectMainState(): ComposeState<STATE> {
	val current = remember(this) { currentState() }
	return collect(current::class, current)
}

/** A sub-state of the loop. It must be registered in Updater.getInitialSubStates(). */
@Composable
inline fun <reified SUB : State> BaseViewModel<*>.collectSubState(): ComposeState<SUB> {
	val current = remember(this) {
		subState(SUB::class) as? SUB ?: error("${SUB::class.simpleName} is not in getInitialSubStates()")
	}
	return collect(SUB::class, current)
}

@PublishedApi
@Composable
internal fun <S : State> BaseViewModel<*>.collect(stateClass: KClass<out S>, initial: S): ComposeState<S> {
	val composeState = remember(this) { mutableStateOf(initial) }
	DisposableEffect(this) {
		val disposable = statesOf(stateClass).subscribe { composeState.value = it }
		onDispose { disposable.dispose() }
	}
	return composeState
}

/** How many times the loop has emitted a state while this composable was shown. Only here to make propagation visible. */
@Composable
fun BaseViewModel<*>.countEmissions(stateClass: KClass<out State>): ComposeState<Int> {
	val count = remember(this) { mutableIntStateOf(0) }
	DisposableEffect(this) {
		val disposable = statesOf(stateClass)
			.skip(1) // the replayed current value
			.observeOn(AndroidSchedulers.mainThread())
			.subscribe { count.intValue++ }
		onDispose { disposable.dispose() }
	}
	return count
}

@Suppress("UNCHECKED_CAST")
private fun <S : State> BaseViewModel<*>.statesOf(stateClass: KClass<out S>): Flowable<S> =
	Flowable.merge(statesFlows())
		.filter { stateClass.isInstance(it) }
		.map { it as S }

/**
 * Delivers the one-shot signals of the loop while the screen is at least STARTED.
 * With no subscriber the loop buffers signals, so those sent in background arrive when the user comes back.
 */
@Composable
fun SignalEffect(viewModel: BaseViewModel<*>, onSignal: (Signal) -> Unit) {
	val currentOnSignal by rememberUpdatedState(onSignal)
	LifecycleStartEffect(viewModel) {
		val disposable = viewModel.signalsFlows()
			.observeOn(AndroidSchedulers.mainThread())
			.subscribe { currentOnSignal(it) }
		onStopOrDispose { disposable.dispose() }
	}
}

/**
 * Forwards the screen lifecycle to the view model, which turns it into LifecycleEvents for the wantOnXxxEvent() it opted into.
 *
 * The lifecycle replays to a new observer the events needed to reach its current state, and the loop keeps them until it has started.
 */
@Composable
fun LifecycleEventsEffect(viewModel: BaseViewModel<*>) {
	val lifecycle = LocalLifecycleOwner.current.lifecycle
	DisposableEffect(viewModel, lifecycle) {
		lifecycle.addObserver(viewModel)
		onDispose { lifecycle.removeObserver(viewModel) }
	}
}
