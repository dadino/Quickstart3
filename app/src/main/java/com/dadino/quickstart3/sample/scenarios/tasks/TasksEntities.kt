package com.dadino.quickstart3.sample.scenarios.tasks

import com.dadino.quickstart3.action.Action
import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.base.Operation
import com.dadino.quickstart3.base.ParcelableEvent
import com.dadino.quickstart3.contextformattable.ContextFormattable
import com.dadino.quickstart3.contextformattable.asFormattable
import com.dadino.quickstart3.core.entities.SideEffect
import com.dadino.quickstart3.core.entities.Signal
import com.dadino.quickstart3.core.entities.State
import com.dadino.quickstart3.sample.R
import com.dadino.quickstart3.selectable.Id
import com.dadino.quickstart3.selectable.toId
import com.dadino.quickstart3.ui.adapters.ListItem
import com.dadino.quickstart3.ui.adapters.ListItemMetadata
import com.dadino.quickstart3.ui.adapters.SelectionType
import com.dadino.quickstart3.ui.adapters.metadata
import com.dadino.quickstart3.ui.adapters.mutate
import com.dadino.quickstart3.ui.utils.Indent
import kotlinx.parcelize.Parcelize

data class Task(val id: Id, val name: String, val done: Boolean = false, val children: List<Task> = emptyList())

data class TasksState(
	val tasks: List<Task> = emptyList(),
	val expanded: List<Id> = emptyList(),
	val selected: List<Id> = emptyList(),
	val selectionType: SelectionType = SelectionType.SingleSelection,
	val loadOperation: Operation = Operation.idle()
) : State {

	/** The rows to show. While loading, the current ones are redacted: or some placeholders, the first time. */
	fun getListItems(): List<TaskItem> {
		val items = tasks.ifEmpty { if (loadOperation is Operation.InProgress) PLACEHOLDERS else emptyList() }.toItems()
		return if (loadOperation is Operation.InProgress) items.map { it.mutate { redacted = true } } else items
	}

	/** The top bar follows the selection. */
	fun getActions(): List<Action> = if (selected.isEmpty()) listOf(
		Action(
			id = R.id.action_reload,
			text = R.string.tasks_action_reload.asFormattable(),
			icon = com.dadino.quickstart3.ui.R.drawable.ic_refresh,
			operation = loadOperation,
			eventOnClick = OnReloadClicked
		)
	) else listOf(
		Action(
			id = R.id.action_complete,
			text = R.string.tasks_action_complete.asFormattable(),
			icon = R.drawable.ic_check,
			eventOnClick = OnCompleteClicked
		),
		Action(
			id = R.id.action_delete,
			text = R.string.tasks_action_delete.asFormattable(),
			icon = R.drawable.ic_delete,
			eventOnClick = OnDeleteClicked
		),
		Action(
			id = R.id.action_clear_selection,
			text = R.string.tasks_action_clear.asFormattable(),
			icon = R.drawable.ic_close,
			eventOnClick = OnClearSelectionClicked
		)
	)

	/** [parentLines] are the levels whose line continues below, because the ancestor there has other siblings. */
	private fun List<Task>.toItems(depth: Int = 0, parentLines: List<Int> = emptyList()): List<TaskItem> =
		flatMapIndexed { index, task ->
			val hasNext = index < lastIndex
			val item = TaskItem(
				id = task.id,
				name = task.name.asFormattable(),
				done = task.done,
				expanded = if (task.children.isEmpty()) null else task.id in expanded,
				metadata = metadata {
					selected = task.id in this@TasksState.selected
					selectionType = this@TasksState.selectionType
					indent = Indent(depth, hasFollowingSibling = hasNext, isFirstChild = depth > 0 && index == 0, activeParentLines = parentLines)
				}
			)
			val childLines = if (hasNext && depth > 0) parentLines + depth else parentLines
			listOf(item) + if (item.expanded == true) task.children.toItems(depth + 1, childLines) else emptyList()
		}

	companion object {
		private val PLACEHOLDERS = List(5) { Task("placeholder$it".toId(), "") }
	}
}

data class TaskItem(
	val id: Id,
	val name: ContextFormattable,
	val done: Boolean,
	/** Null when the task has no children. */
	val expanded: Boolean?,
	override val metadata: ListItemMetadata
) : ListItem(metadata) {
	override fun getStringId() = "task:$id"
	override fun copyWithMetadata(metadata: ListItemMetadata): ListItem = copy(metadata = metadata)
}

sealed class TasksEvent : Event() {
	data class OnTaskClicked(val id: Id) : TasksEvent()
	data class OnExpandClicked(val id: Id) : TasksEvent()
	data class OnSelectionTypeChanged(val selectionType: SelectionType) : TasksEvent()

	data object SetLoading : TasksEvent()
	data class SetTasks(val tasks: List<Task>) : TasksEvent()
}

/** The events of an Action travel with it, so they are parcelable. */
@Parcelize
data object OnReloadClicked : ParcelableEvent()

@Parcelize
data object OnCompleteClicked : ParcelableEvent()

@Parcelize
data object OnDeleteClicked : ParcelableEvent()

@Parcelize
data object OnClearSelectionClicked : ParcelableEvent()

sealed class TasksSignal : Signal() {
	data class Deleted(val count: Int) : TasksSignal()
}

sealed class TasksEffect : SideEffect() {
	data object Load : TasksEffect()
}
