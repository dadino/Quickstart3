package com.dadino.quickstart3.sample.scenarios.effects

import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.base.Operation
import com.dadino.quickstart3.contextformattable.Error
import com.dadino.quickstart3.core.entities.SideEffect
import com.dadino.quickstart3.core.entities.State

data class EffectsState(
	val dice: Int? = null,
	val latestOnly: Requests = Requests(),
	val everyRequest: Requests = Requests(),
	val downloads: List<Download> = listOf(Download("photos.zip"), Download("video.mp4"), Download("notes.pdf")),
	val failNextLoad: Boolean = true,
	val loadOperation: Operation = Operation.idle(),
	val loadError: Error? = null
) : State {
	val downloadsOperation: Operation get() = Operation.combine(downloads.map { it.operation })
}

data class Requests(val sent: Int = 0, val answered: Int = 0)

data class Download(val file: String, val progress: Int = 0, val operation: Operation = Operation.idle())

sealed class EffectsEvent : Event() {
	data object OnRollClicked : EffectsEvent()
	data class SetDice(val value: Int) : EffectsEvent()

	data object OnLatestOnlyClicked : EffectsEvent()
	data object SetLatestOnlyAnswer : EffectsEvent()
	data object OnEveryRequestClicked : EffectsEvent()
	data object SetEveryRequestAnswer : EffectsEvent()

	data class OnDownloadClicked(val file: String) : EffectsEvent()
	data class OnCancelDownloadClicked(val file: String) : EffectsEvent()
	data class SetDownloadProgress(val file: String, val progress: Int) : EffectsEvent()

	data class OnFailNextLoadChanged(val fail: Boolean) : EffectsEvent()
	data object OnLoadClicked : EffectsEvent()
	data object SetLoadInProgress : EffectsEvent()
	data object SetLoadCompleted : EffectsEvent()
	data class SetLoadError(val error: Throwable, val message: Error) : EffectsEvent()
}

sealed class EffectsEffect : SideEffect() {
	data object RollDice : EffectsEffect()
	data object AskLatestOnly : EffectsEffect()
	data object AskEveryRequest : EffectsEffect()
	data class StartDownload(val file: String) : EffectsEffect()
	data class CancelDownload(val file: String) : EffectsEffect()
	data class Load(val fail: Boolean) : EffectsEffect()
}
