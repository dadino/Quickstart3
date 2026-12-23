package com.dadino.quickstart3.sample.scenarios.editor

import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.base.Operation
import com.dadino.quickstart3.core.entities.SideEffect
import com.dadino.quickstart3.core.entities.Signal
import com.dadino.quickstart3.core.entities.State

data class EditorState(
	val text: String = "",
	val history: List<String> = emptyList(),
	val isHistoryEnabled: Boolean = true,
	val isAutosaveEnabled: Boolean = true,
	val savedText: String = "",
	val saveOperation: Operation = Operation.idle(),
	val editCount: Int = 0
) : State

sealed class EditorEvent : Event() {
	data class OnTextChanged(val text: String) : EditorEvent()
	data class OnHistoryEnabledChanged(val enabled: Boolean) : EditorEvent()
	data class OnAutosaveEnabledChanged(val enabled: Boolean) : EditorEvent()
	data object OnUnknownClicked : EditorEvent()

	// Handled only by the decorators
	data object OnUndoClicked : EditorEvent()
	data object SetSaveInProgress : EditorEvent()
	data class SetSaved(val text: String) : EditorEvent()
}

sealed class EditorSignal : Signal() {
	data class EventNotHandled(val event: String) : EditorSignal()
}

sealed class EditorEffect : SideEffect() {
	data class Save(val text: String) : EditorEffect()
}
