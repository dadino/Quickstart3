package com.dadino.quickstart3.sample.scenarios.tasks

import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.base.Operation
import com.dadino.quickstart3.core.components.BaseViewModel
import com.dadino.quickstart3.core.components.RxSingleSideEffectHandler
import com.dadino.quickstart3.core.components.Updater
import com.dadino.quickstart3.core.entities.Next
import com.dadino.quickstart3.core.entities.Next.Companion.justEffect
import com.dadino.quickstart3.core.entities.Next.Companion.justState
import com.dadino.quickstart3.core.entities.NextBuilder
import com.dadino.quickstart3.core.entities.SideEffect
import com.dadino.quickstart3.core.entities.Start
import com.dadino.quickstart3.core.utils.toAsync
import com.dadino.quickstart3.core.utils.toggleElement
import com.dadino.quickstart3.selectable.Id
import com.dadino.quickstart3.selectable.toId
import com.dadino.quickstart3.ui.adapters.SelectionType
import io.reactivex.Flowable
import java.util.concurrent.TimeUnit

class TasksViewModel : BaseViewModel<TasksState>() {
	override fun updater(): Updater<TasksState> = TasksUpdater()
	override fun getSideEffectHandlers() = listOf(LoadTasksHandler())
}

class TasksUpdater : Updater<TasksState> {

	override fun getInitialMainState() = TasksState(loadOperation = Operation.inProgress())

	override fun start(): Start<TasksState> = Start.start(getInitialMainState(), effects = listOf(TasksEffect.Load))

	override fun update(previous: TasksState, event: Event): Next<TasksState>? = when (event) {
		is TasksEvent.OnExpandClicked          -> justState(previous.copy(expanded = previous.expanded.toggle(event.id)))
		is TasksEvent.OnTaskClicked            -> justState(previous.copy(selected = select(previous, event.id)))
		is TasksEvent.OnSelectionTypeChanged   -> justState(
			previous.copy(
				selectionType = event.selectionType,
				selected = if (event.selectionType == SelectionType.SingleSelection) previous.selected.take(1) else previous.selected
			)
		)
		is OnReloadClicked                     -> justEffect(TasksEffect.Load)
		is OnClearSelectionClicked             -> justState(previous.copy(selected = emptyList()))
		is OnCompleteClicked                   -> justState(
			previous.copy(tasks = previous.tasks.complete(previous.selected), selected = emptyList())
		)
		is OnDeleteClicked                     -> {
			val remaining = previous.tasks.without(previous.selected)
			NextBuilder<TasksState>()
				.state(previous.copy(tasks = remaining, selected = emptyList()))
				.addSignal(TasksSignal.Deleted(previous.tasks.total() - remaining.total()))
				.build()
		}
		is TasksEvent.SetLoading               -> justState(previous.copy(loadOperation = Operation.inProgress()))
		is TasksEvent.SetTasks                 -> justState(
			previous.copy(
				tasks = event.tasks,
				expanded = previous.expanded.ifEmpty { event.tasks.take(1).map { it.id } },
				loadOperation = Operation.done()
			)
		)
		else                                   -> null
	}

	private fun select(state: TasksState, id: Id): List<Id> = when (state.selectionType) {
		SelectionType.NoSelection       -> emptyList()
		SelectionType.SingleSelection   -> if (id in state.selected) emptyList() else listOf(id)
		SelectionType.MultipleSelection -> state.selected.toggle(id)
	}

	private fun List<Id>.toggle(id: Id) = toggleElement(id) { it == id }

	private fun List<Task>.complete(ids: List<Id>): List<Task> =
		map { it.copy(done = it.done || it.id in ids, children = it.children.complete(ids)) }

	/** Deleting a task also deletes those under it. */
	private fun List<Task>.without(ids: List<Id>): List<Task> =
		filter { it.id !in ids }.map { it.copy(children = it.children.without(ids)) }

	private fun List<Task>.total(): Int = sumOf { 1 + it.children.total() }
}

class LoadTasksHandler : RxSingleSideEffectHandler<TasksEffect.Load>(disposeOnNewEffect = true) {

	override fun checkClass(effect: SideEffect) = effect is TasksEffect.Load

	override fun effectToFlowable(effect: TasksEffect.Load): Flowable<Event> =
		Flowable.timer(2, TimeUnit.SECONDS)
			.map<Event> { TasksEvent.SetTasks(SAMPLE_TASKS) }
			.startWith(TasksEvent.SetLoading)
			.toAsync()
}

private fun task(name: String, vararg children: Task) = Task(id = name.toId(), name = name, children = children.toList())

private val SAMPLE_TASKS = listOf(
	task(
		"Release the library",
		task("Update dependencies", task("Gradle"), task("Kotlin")),
		task("Rebuild the sample app", task("Launchpad"), task("Scenarios"), task("Loop inspector")),
		task("Write the changelog")
	),
	task("Prepare the demo", task("Pick a scenario"), task("Charge the phone")),
	task("Celebrate")
)
