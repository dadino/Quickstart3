package com.dadino.quickstart3.sample.scenarios.effects

import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.base.Operation
import com.dadino.quickstart3.core.components.BaseViewModel
import com.dadino.quickstart3.core.components.ErrorHandler
import com.dadino.quickstart3.core.components.SideEffectHandler
import com.dadino.quickstart3.core.components.Updater
import com.dadino.quickstart3.core.entities.Next
import com.dadino.quickstart3.core.entities.Next.Companion.justEffect
import com.dadino.quickstart3.core.entities.Next.Companion.justState
import com.dadino.quickstart3.core.entities.Next.Companion.stateAndEffect
import com.dadino.quickstart3.core.entities.Start

class EffectsViewModel(private val errorHandler: ErrorHandler) : BaseViewModel<EffectsState>() {

	override fun updater(): Updater<EffectsState> = EffectsUpdater()

	/** The first handler that claims an effect gets it. An effect that nobody claims throws SideEffectNotHandledException. */
	override fun getSideEffectHandlers(): List<SideEffectHandler> = listOf(
		RollDiceHandler(),
		LatestOnlyHandler(),
		EveryRequestHandler(),
		DownloadHandler(),
		LoadHandler(errorHandler)
	)
}

class EffectsUpdater : Updater<EffectsState> {

	override fun getInitialMainState() = EffectsState()

	override fun start(): Start<EffectsState> = Start.start(getInitialMainState())

	override fun update(previous: EffectsState, event: Event): Next<EffectsState>? = when (event) {
		is EffectsEvent.OnRollClicked           -> justEffect(EffectsEffect.RollDice)
		is EffectsEvent.SetDice                 -> justState(previous.copy(dice = event.value))

		is EffectsEvent.OnLatestOnlyClicked     -> stateAndEffect(
			previous.copy(latestOnly = previous.latestOnly.let { it.copy(sent = it.sent + 1) }),
			EffectsEffect.AskLatestOnly
		)
		is EffectsEvent.SetLatestOnlyAnswer     -> justState(previous.copy(latestOnly = previous.latestOnly.let { it.copy(answered = it.answered + 1) }))
		is EffectsEvent.OnEveryRequestClicked   -> stateAndEffect(
			previous.copy(everyRequest = previous.everyRequest.let { it.copy(sent = it.sent + 1) }),
			EffectsEffect.AskEveryRequest
		)
		is EffectsEvent.SetEveryRequestAnswer   -> justState(previous.copy(everyRequest = previous.everyRequest.let { it.copy(answered = it.answered + 1) }))

		is EffectsEvent.OnDownloadClicked       -> stateAndEffect(
			previous.updateDownload(event.file, progress = 0, operation = Operation.inProgress()),
			EffectsEffect.StartDownload(event.file)
		)
		is EffectsEvent.OnCancelDownloadClicked -> stateAndEffect(
			previous.updateDownload(event.file, progress = 0, operation = Operation.idle()),
			EffectsEffect.CancelDownload(event.file)
		)
		is EffectsEvent.SetDownloadProgress     -> justState(
			previous.updateDownload(
				file = event.file,
				progress = event.progress,
				operation = if (event.progress >= 100) Operation.done() else Operation.inProgress()
			)
		)

		is EffectsEvent.OnFailNextLoadChanged   -> justState(previous.copy(failNextLoad = event.fail))
		is EffectsEvent.OnLoadClicked           -> stateAndEffect(previous.copy(failNextLoad = false), EffectsEffect.Load(previous.failNextLoad))
		is EffectsEvent.SetLoadInProgress       -> justState(previous.copy(loadOperation = Operation.inProgress(), loadError = null))
		is EffectsEvent.SetLoadCompleted        -> justState(previous.copy(loadOperation = Operation.done()))
		is EffectsEvent.SetLoadError            -> justState(previous.copy(loadOperation = Operation.error(event.error), loadError = event.message))
		else                                    -> null
	}

	private fun EffectsState.updateDownload(file: String, progress: Int, operation: Operation) = copy(
		downloads = downloads.map { if (it.file == file) it.copy(progress = progress, operation = operation) else it }
	)
}
