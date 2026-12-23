package com.dadino.quickstart3.sample

import com.dadino.quickstart3.sample.scenarios.tasks.OnDeleteClicked
import com.dadino.quickstart3.sample.scenarios.tasks.Task
import com.dadino.quickstart3.sample.scenarios.tasks.TasksEvent
import com.dadino.quickstart3.sample.scenarios.tasks.TasksSignal
import com.dadino.quickstart3.sample.scenarios.tasks.TasksUpdater
import com.dadino.quickstart3.selectable.toId
import com.dadino.quickstart3.ui.adapters.SelectionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class TasksUpdaterTests {

	private val list = UpdaterRunner(TasksUpdater())

	private fun task(name: String, vararg children: Task) = Task(name.toId(), name, children = children.toList())
	private fun row(name: String) = list.state.getListItems().single { it.id == name.toId() }

	@Before
	fun setup() {
		assertTrue(list.state.getListItems().all { it.metadata.redacted })
		// root > (a > (a1 > a11), b), last
		list.send(TasksEvent.SetTasks(listOf(task("root", task("a", task("a1", task("a11"))), task("b")), task("last"))))
	}

	@Test
	fun onlyTheExpandedTasks_showTheirChildren() {
		assertEquals(listOf("root", "a", "b", "last"), list.state.getListItems().map { it.id.identifier })

		list.send(TasksEvent.OnExpandClicked("root".toId()))
		assertEquals(listOf("root", "last"), list.state.getListItems().map { it.id.identifier })
	}

	@Test
	fun theLinesOfAnAncestor_continueOnlyIfItHasOtherSiblings() {
		list.send(TasksEvent.OnExpandClicked("a".toId()), TasksEvent.OnExpandClicked("a1".toId()))

		assertTrue(row("a").indent.hasFollowingSibling)
		assertEquals(listOf(1), row("a1").indent.activeParentLines)
		assertEquals(3, row("a11").indent.indent)
		assertEquals(listOf(1), row("a11").indent.activeParentLines)
	}

	@Test
	fun singleSelection_keepsOneTask() {
		list.send(TasksEvent.OnTaskClicked("a".toId()), TasksEvent.OnTaskClicked("b".toId()))
		assertEquals(listOf("b".toId()), list.state.selected)
	}

	@Test
	fun deleting_removesTheChildrenToo() {
		list.send(
			TasksEvent.OnSelectionTypeChanged(SelectionType.MultipleSelection),
			TasksEvent.OnTaskClicked("a".toId()),
			TasksEvent.OnTaskClicked("last".toId()),
			OnDeleteClicked
		)

		assertEquals(listOf("root", "b"), list.state.getListItems().map { it.id.identifier })
		assertEquals(listOf(TasksSignal.Deleted(4)), list.signals)
	}
}
