package com.dadino.quickstart3.sample.scenarios.effects

import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.contextformattable.Error
import com.dadino.quickstart3.contextformattable.asFormattable
import com.dadino.quickstart3.core.components.ErrorHandler
import com.dadino.quickstart3.core.components.RxSingleSideEffectHandler
import com.dadino.quickstart3.core.components.SideEffectHandler
import com.dadino.quickstart3.core.components.SingleSideEffectHandler
import com.dadino.quickstart3.core.entities.SideEffect
import com.dadino.quickstart3.core.utils.toAsync
import com.dadino.quickstart3.sample.R
import io.reactivex.Flowable
import io.reactivex.disposables.Disposable
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.random.Random

private const val ANSWER_DELAY_MS = 1500L

/** The simplest handler: one effect in, one event out, on the same thread. */
class RollDiceHandler : SingleSideEffectHandler<EffectsEffect.RollDice>() {
	override fun checkClass(effect: SideEffect) = effect is EffectsEffect.RollDice
	override fun effectToEvent(effect: EffectsEffect.RollDice): Event = EffectsEvent.SetDice(Random.nextInt(1, 7))
}

/** A new effect cancels the running one: right for a search or a reload. */
class LatestOnlyHandler : RxSingleSideEffectHandler<EffectsEffect.AskLatestOnly>(disposeOnNewEffect = true) {
	override fun checkClass(effect: SideEffect) = effect is EffectsEffect.AskLatestOnly
	override fun effectToFlowable(effect: EffectsEffect.AskLatestOnly): Flowable<Event> =
		Flowable.timer(ANSWER_DELAY_MS, TimeUnit.MILLISECONDS).map { EffectsEvent.SetLatestOnlyAnswer }
}

/** Effects run side by side: right for writes that must all complete. */
class EveryRequestHandler : RxSingleSideEffectHandler<EffectsEffect.AskEveryRequest>(disposeOnNewEffect = false) {
	override fun checkClass(effect: SideEffect) = effect is EffectsEffect.AskEveryRequest
	override fun effectToFlowable(effect: EffectsEffect.AskEveryRequest): Flowable<Event> =
		Flowable.timer(ANSWER_DELAY_MS, TimeUnit.MILLISECONDS).map { EffectsEvent.SetEveryRequestAnswer }
}

/**
 * Neither of the two above fits downloads: different files must run in parallel, but restarting a file must cancel only that file.
 * The key returned by createKeyedFlowable comes back in setDisposable, so each file can own its subscription.
 */
class DownloadHandler : SideEffectHandler {

	private val downloads = hashMapOf<String, Disposable>()

	override fun createFlowable(effect: SideEffect): Pair<Boolean, Flowable<Event>?> {
		val (handled, flowable) = createKeyedFlowable(effect)
		return handled to flowable
	}

	override fun createKeyedFlowable(effect: SideEffect): Triple<Boolean, Flowable<Event>?, String?> = when (effect) {
		is EffectsEffect.StartDownload  -> {
			downloads.remove(effect.file)?.dispose()
			Triple(true, download(effect.file), effect.file)
		}

		is EffectsEffect.CancelDownload -> {
			downloads.remove(effect.file)?.dispose()
			Triple(true, null, null) // handled, with nothing to feed back
		}

		else                            -> Triple(false, null, null)
	}

	override fun setDisposable(disposable: Disposable, key: String?) {
		if (key != null) downloads[key] = disposable
	}

	override fun onClear() {
		downloads.values.forEach { it.dispose() }
		downloads.clear()
	}

	private fun download(file: String): Flowable<Event> =
		Flowable.intervalRange(0, 21, 0, 200, TimeUnit.MILLISECONDS)
			.map<Event> { step -> EffectsEvent.SetDownloadProgress(file, step.toInt() * 5) }
			.toAsync()
}

class LoadHandler(private val errorHandler: ErrorHandler) : RxSingleSideEffectHandler<EffectsEffect.Load>(disposeOnNewEffect = true) {

	override fun checkClass(effect: SideEffect) = effect is EffectsEffect.Load

	override fun effectToFlowable(effect: EffectsEffect.Load): Flowable<Event> =
		Flowable.timer(ANSWER_DELAY_MS, TimeUnit.MILLISECONDS)
			.map<Event> { if (effect.fail) throw IOException("Simulated failure") else EffectsEvent.SetLoadCompleted }
			.startWith(EffectsEvent.SetLoadInProgress)
			.onErrorReturn { EffectsEvent.SetLoadError(it, errorHandler.getError(it)) }
}

/** Turns exceptions into messages for the user. */
class SampleErrorHandler : ErrorHandler {
	override fun getError(error: Throwable?): Error = Error(
		error = error,
		formattable = (if (error is IOException) R.string.effects_error_network else R.string.effects_error_unknown).asFormattable()
	)
}
