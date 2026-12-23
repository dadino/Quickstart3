package com.dadino.quickstart3.sample

import com.dadino.quickstart3.core.components.DecoratedUpdater
import com.dadino.quickstart3.sample.scenarios.editor.AutosaveDecorator
import com.dadino.quickstart3.sample.scenarios.editor.EditorEffect
import com.dadino.quickstart3.sample.scenarios.editor.EditorEvent
import com.dadino.quickstart3.sample.scenarios.editor.EditorSignal
import com.dadino.quickstart3.sample.scenarios.editor.EditorUpdater
import com.dadino.quickstart3.sample.scenarios.editor.HistoryDecorator
import com.dadino.quickstart3.sample.scenarios.editor.UnhandledEventDecorator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EditorDecoratorsTests {

	private val editor = UpdaterRunner(
		DecoratedUpdater(EditorUpdater(), listOf(HistoryDecorator(), AutosaveDecorator(), UnhandledEventDecorator()))
	)

	@Test
	fun anEdit_goesThroughAllTheDecorators() {
		editor.send(EditorEvent.OnTextChanged("a"))

		assertEquals("a", editor.state.text)
		assertEquals(listOf(""), editor.state.history)
		assertEquals(1, editor.state.editCount)
		assertEquals(listOf(EditorEffect.Save("a")), editor.effects)
		assertTrue(editor.signals.isEmpty())
	}

	@Test
	fun undo_restoresThePreviousText() {
		editor.send(EditorEvent.OnTextChanged("a"), EditorEvent.OnTextChanged("ab"), EditorEvent.OnUndoClicked)

		assertEquals("a", editor.state.text)
		assertEquals(listOf(""), editor.state.history)
	}

	@Test
	fun aDisabledDecorator_skipsTheEvent_butTheOthersDoNot() {
		editor.send(EditorEvent.OnHistoryEnabledChanged(false), EditorEvent.OnTextChanged("a"))

		assertTrue(editor.state.history.isEmpty())
		assertEquals("a", editor.state.text)
		assertEquals(listOf(EditorEffect.Save("a")), editor.effects)
	}

	@Test
	fun theFallback_isCalledOnlyForUnhandledEvents() {
		editor.send(EditorEvent.OnUnknownClicked)
		assertEquals(listOf(EditorSignal.EventNotHandled("OnUnknownClicked")), editor.signals)
	}
}
