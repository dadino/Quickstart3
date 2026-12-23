package com.dadino.quickstart3.sample.scenarios.editor

import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.core.components.BaseViewModel
import com.dadino.quickstart3.core.components.SideEffectHandler
import com.dadino.quickstart3.core.components.Updater
import com.dadino.quickstart3.core.components.UpdaterDecorator
import com.dadino.quickstart3.core.entities.Next
import com.dadino.quickstart3.core.entities.Next.Companion.justState
import com.dadino.quickstart3.core.entities.Start

class EditorViewModel : BaseViewModel<EditorState>(
	decorators = listOf(HistoryDecorator(), AutosaveDecorator(), UnhandledEventDecorator())
) {
	override fun updater(): Updater<EditorState> = EditorUpdater()
	override fun getSideEffectHandlers(): List<SideEffectHandler> = emptyList()
}

/** Only edits text: undo, autosave and the rest are added from outside. */
class EditorUpdater : Updater<EditorState> {

	override fun getInitialMainState() = EditorState()

	override fun start(): Start<EditorState> = Start.start(getInitialMainState())

	override fun getDecorators(): List<UpdaterDecorator<EditorState>> = listOf(EditCountDecorator())

	override fun update(previous: EditorState, event: Event): Next<EditorState>? = when (event) {
		is EditorEvent.OnTextChanged            -> justState(previous.copy(text = event.text))
		is EditorEvent.OnHistoryEnabledChanged  -> justState(previous.copy(isHistoryEnabled = event.enabled))
		is EditorEvent.OnAutosaveEnabledChanged -> justState(previous.copy(isAutosaveEnabled = event.enabled))
		else                                    -> null
	}
}
