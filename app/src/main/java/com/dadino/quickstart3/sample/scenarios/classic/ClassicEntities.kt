package com.dadino.quickstart3.sample.scenarios.classic

import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.base.Operation
import com.dadino.quickstart3.base.ParcelableEvent
import com.dadino.quickstart3.contextformattable.asFormattable
import com.dadino.quickstart3.core.entities.SideEffect
import com.dadino.quickstart3.core.entities.Signal
import com.dadino.quickstart3.core.entities.State
import com.dadino.quickstart3.sample.R
import com.dadino.quickstart3.ui.adapters.RecycledListItem
import com.dadino.quickstart3.ui.adapters.metadata
import kotlinx.parcelize.Parcelize

data class Person(val id: Long, val name: String)

data class ClassicState(
	val people: List<Person> = emptyList(),
	val loadOperation: Operation = Operation.idle(),
	val selectedPersonId: Long? = null,
	val cells: Map<Int, Int> = DEFAULT_CELLS,
	val cellsBeforeReset: Map<Int, Int>? = null
) : State {

	val selectedPerson get() = people.firstOrNull { it.id == selectedPersonId }

	override fun getStatesToPropagate(isInitialization: Boolean, previousState: State): List<State> {
		val cellsChanged = (previousState as? ClassicState)?.cells != cells
		return super.getStatesToPropagate(isInitialization, previousState) +
				if (isInitialization || cellsChanged) listOf(ClassicGridState(cells)) else emptyList()
	}

	companion object {
		const val MAX_CELL_SIZE = 3
		val DEFAULT_CELLS = (1..9).associateWith { 1 }
	}
}

data class ClassicGridState(val cells: Map<Int, Int>) : State {

	fun getListItems(): List<RecycledListItem> = cells.map { (index, size) ->
		GridCell(
			id = index.toString(),
			message = size.toString().asFormattable(),
			onMinusClick = ClassicEvent.OnMinusClicked(index),
			onPlusClick = ClassicEvent.OnPlusClicked(index),
			metadata = metadata {
				showInCard = true
				spanSizeRes = when (size) {
					1    -> R.integer.grid_span_size_1
					2    -> R.integer.grid_span_size_2
					else -> R.integer.grid_span_size_3
				}
			}
		)
	}
}

sealed class ClassicEvent : Event() {
	data class OnMinusClicked(val index: Int) : ClassicEvent()
	data class OnPlusClicked(val index: Int) : ClassicEvent()
	data object OnResetClicked : ClassicEvent()
	data class OnPersonSelected(val id: Long?) : ClassicEvent()

	/** What the EventTransformer turns the generic LoadingSpinnerEvent.OnRetryClicked into. */
	data object OnReloadPeopleRequested : ClassicEvent()
	data object SetPeopleLoading : ClassicEvent()
	data class SetPeople(val people: List<Person>) : ClassicEvent()
	data class SetPeopleError(val error: Throwable) : ClassicEvent()
}

/** Parcelable because it travels inside an Action. */
@Parcelize
data object OnUndoResetClicked : ParcelableEvent()

sealed class ClassicSignal : Signal() {
	data object GridReset : ClassicSignal()
}

sealed class ClassicEffect : SideEffect() {
	data object LoadPeople : ClassicEffect()
}
