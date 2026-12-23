package com.dadino.quickstart3.sample.scenarios.editor

import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.base.Operation
import com.dadino.quickstart3.core.components.RxSingleSideEffectHandler
import com.dadino.quickstart3.core.components.SideEffectHandler
import com.dadino.quickstart3.core.components.UpdaterDecorator
import com.dadino.quickstart3.core.components.ViewModelDecorator
import com.dadino.quickstart3.core.entities.Next
import com.dadino.quickstart3.core.entities.Next.Companion.justEffect
import com.dadino.quickstart3.core.entities.Next.Companion.justSignal
import com.dadino.quickstart3.core.entities.Next.Companion.justState
import com.dadino.quickstart3.core.entities.SideEffect
import io.reactivex.Flowable
import java.util.concurrent.TimeUnit

/** Remembers each text before it changes. Decorators run before the main updater, so [previous] still has the old one. */
class HistoryDecorator : ViewModelDecorator<EditorState>, UpdaterDecorator<EditorState> {

	override fun provideAdditionalSideEffectHandlers(): List<SideEffectHandler> = emptyList()
	override fun getUpdaterDecorators(): List<UpdaterDecorator<EditorState>> = listOf(this)

	override fun skipEventEvaluation(previous: EditorState, event: Event) = !previous.isHistoryEnabled

	override fun update(previous: EditorState, event: Event): Next<EditorState>? = when (event) {
		is EditorEvent.OnTextChanged -> justState(previous.copy(history = previous.history + previous.text))
		is EditorEvent.OnUndoClicked -> previous.history.lastOrNull()?.let { text ->
			justState(previous.copy(text = text, history = previous.history.dropLast(1)))
		}
		else                         -> null
	}
}

/** Brings both the updater logic and the side effect handler that it needs. */
class AutosaveDecorator : ViewModelDecorator<EditorState>, UpdaterDecorator<EditorState> {

	override fun provideAdditionalSideEffectHandlers(): List<SideEffectHandler> = listOf(SaveHandler())
	override fun getUpdaterDecorators(): List<UpdaterDecorator<EditorState>> = listOf(this)

	override fun skipEventEvaluation(previous: EditorState, event: Event) =
		event is EditorEvent.OnTextChanged && !previous.isAutosaveEnabled

	override fun update(previous: EditorState, event: Event): Next<EditorState>? = when (event) {
		is EditorEvent.OnTextChanged     -> justEffect(EditorEffect.Save(event.text))
		is EditorEvent.SetSaveInProgress -> justState(previous.copy(saveOperation = Operation.inProgress()))
		is EditorEvent.SetSaved          -> justState(previous.copy(saveOperation = Operation.done(), savedText = event.text))
		else                             -> null
	}
}

/** Runs in a second pass, and only if nobody else produced a state, a signal or an effect. */
class UnhandledEventDecorator : ViewModelDecorator<EditorState>, UpdaterDecorator<EditorState> {

	override fun provideAdditionalSideEffectHandlers(): List<SideEffectHandler> = emptyList()
	override fun getUpdaterDecorators(): List<UpdaterDecorator<EditorState>> = listOf(this)

	override fun evaluateOnlyOnNullOrNoChanges(event: Event) = true

	override fun update(previous: EditorState, event: Event): Next<EditorState>? =
		justSignal(EditorSignal.EventNotHandled(event.javaClass.simpleName))
}

/** An updater can also declare its own decorators: see EditorUpdater.getDecorators. */
class EditCountDecorator : UpdaterDecorator<EditorState> {
	override fun update(previous: EditorState, event: Event): Next<EditorState>? =
		if (event is EditorEvent.OnTextChanged) justState(previous.copy(editCount = previous.editCount + 1)) else null
}

/** Each new text cancels the pending save, so it is written only when the user stops typing. */
class SaveHandler : RxSingleSideEffectHandler<EditorEffect.Save>(disposeOnNewEffect = true) {

	override fun checkClass(effect: SideEffect) = effect is EditorEffect.Save

	override fun effectToFlowable(effect: EditorEffect.Save): Flowable<Event> =
		Flowable.timer(1, TimeUnit.SECONDS)
			.map<Event> { EditorEvent.SetSaved(effect.text) }
			.startWith(EditorEvent.SetSaveInProgress)
}
