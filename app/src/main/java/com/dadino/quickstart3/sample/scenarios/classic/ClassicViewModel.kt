package com.dadino.quickstart3.sample.scenarios.classic

import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.base.Operation
import com.dadino.quickstart3.core.components.BaseViewModel
import com.dadino.quickstart3.core.components.RxSingleSideEffectHandler
import com.dadino.quickstart3.core.components.Updater
import com.dadino.quickstart3.core.entities.Next
import com.dadino.quickstart3.core.entities.Next.Companion.justEffect
import com.dadino.quickstart3.core.entities.Next.Companion.justState
import com.dadino.quickstart3.core.entities.Next.Companion.stateAndSignal
import com.dadino.quickstart3.core.entities.SideEffect
import com.dadino.quickstart3.core.entities.Start
import com.dadino.quickstart3.core.entities.State
import io.reactivex.Flowable
import java.io.IOException
import java.util.concurrent.TimeUnit

class ClassicViewModel : BaseViewModel<ClassicState>() {
	override fun updater(): Updater<ClassicState> = ClassicUpdater()
	override fun getSideEffectHandlers() = listOf(LoadPeopleHandler())
}

class ClassicUpdater : Updater<ClassicState> {

	override fun getInitialMainState() = ClassicState()
	override fun getInitialSubStates(): List<State> = listOf(ClassicGridState(ClassicState.DEFAULT_CELLS))

	override fun start(): Start<ClassicState> =
		Start.start(state = getInitialMainState(), effects = listOf(ClassicEffect.LoadPeople))

	override fun update(previous: ClassicState, event: Event): Next<ClassicState>? = when (event) {
		is ClassicEvent.OnMinusClicked          -> justState(previous.resizeCell(event.index, -1))
		is ClassicEvent.OnPlusClicked           -> justState(previous.resizeCell(event.index, +1))
		is ClassicEvent.OnResetClicked          -> stateAndSignal(
			previous.copy(cells = ClassicState.DEFAULT_CELLS, cellsBeforeReset = previous.cells),
			ClassicSignal.GridReset
		)
		is OnUndoResetClicked                   -> justState(
			previous.copy(cells = previous.cellsBeforeReset ?: previous.cells, cellsBeforeReset = null)
		)
		is ClassicEvent.OnPersonSelected        -> justState(previous.copy(selectedPersonId = event.id))
		is ClassicEvent.OnReloadPeopleRequested -> justEffect(ClassicEffect.LoadPeople)
		is ClassicEvent.SetPeopleLoading        -> justState(previous.copy(loadOperation = Operation.inProgress()))
		is ClassicEvent.SetPeople               -> justState(previous.copy(people = event.people, loadOperation = Operation.done()))
		is ClassicEvent.SetPeopleError          -> justState(previous.copy(loadOperation = Operation.error(event.error)))
		else                                    -> null
	}

	private fun ClassicState.resizeCell(index: Int, delta: Int): ClassicState {
		val size = (cells.getValue(index) + delta).coerceIn(1, ClassicState.MAX_CELL_SIZE)
		return copy(cells = cells + (index to size))
	}
}

/** The first attempt always fails, to show the retry of LoadingSpinner. */
class LoadPeopleHandler : RxSingleSideEffectHandler<ClassicEffect.LoadPeople>(disposeOnNewEffect = true) {

	private var attempts = 0

	override fun checkClass(effect: SideEffect) = effect is ClassicEffect.LoadPeople

	override fun effectToFlowable(effect: ClassicEffect.LoadPeople): Flowable<Event> =
		Flowable.timer(1500, TimeUnit.MILLISECONDS)
			.map<Event> {
				if (attempts++ == 0) throw IOException("Simulated failure")
				ClassicEvent.SetPeople(listOf(Person(1, "Ada Lovelace"), Person(2, "Alan Turing"), Person(3, "Grace Hopper")))
			}
			.startWith(ClassicEvent.SetPeopleLoading)
			.onErrorReturn { ClassicEvent.SetPeopleError(it) }
}
