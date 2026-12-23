package com.dadino.quickstart3.sample.scenarios.preferences

import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.base.NoOpEvent
import com.dadino.quickstart3.core.components.BaseViewModel
import com.dadino.quickstart3.core.components.RxSingleSideEffectHandler
import com.dadino.quickstart3.core.components.Updater
import com.dadino.quickstart3.core.entities.Next
import com.dadino.quickstart3.core.entities.Next.Companion.justEffect
import com.dadino.quickstart3.core.entities.Next.Companion.justSignal
import com.dadino.quickstart3.core.entities.Next.Companion.justState
import com.dadino.quickstart3.core.entities.SideEffect
import com.dadino.quickstart3.core.entities.Start
import com.dadino.quickstart3.core.utils.toAsync
import io.reactivex.Flowable
import io.reactivex.Single

class PreferencesViewModel(
	private val notifications: NotificationsRepository,
	private val textSize: TextSizeRepository,
	private val nickname: NicknameRepository,
	private val lastChange: LastChangeRepository
) : BaseViewModel<PreferencesState>() {

	override fun updater(): Updater<PreferencesState> = PreferencesUpdater()
	override fun getSideEffectHandlers() = listOf(
		ObservePreferencesHandler(notifications, textSize, nickname, lastChange),
		WritePreferencesHandler(notifications, textSize, nickname, lastChange)
	)
}

/**
 * A change by the user does not touch the state: it only asks to write the preference.
 * The new value comes back from the repository, so the state always matches what is stored.
 */
class PreferencesUpdater : Updater<PreferencesState> {

	override fun getInitialMainState() = PreferencesState()

	override fun start(): Start<PreferencesState> = Start.start(getInitialMainState(), effects = listOf(PreferencesEffect.Observe))

	override fun update(previous: PreferencesState, event: Event): Next<PreferencesState>? = when (event) {
		is PreferencesEvent.OnNotificationsChanged -> justEffect(PreferencesEffect.SaveNotifications(event.enabled))
		is PreferencesEvent.OnTextSizeChanged      ->
			if (event.size == previous.textSize) null else justEffect(PreferencesEffect.SaveTextSize(event.size))
		is PreferencesEvent.OnNicknameDraftChanged -> justState(previous.copy(nicknameDraft = event.nickname))
		is PreferencesEvent.OnSaveNicknameClicked  ->
			if (previous.canSaveNickname) justEffect(PreferencesEffect.SaveNickname(previous.nicknameDraft)) else null
		is PreferencesEvent.OnResetClicked         -> justEffect(PreferencesEffect.Reset)

		is PreferencesEvent.SetNotifications       -> justState(previous.copy(notifications = event.enabled))
		is PreferencesEvent.SetTextSize            -> justState(previous.copy(textSize = event.size))
		is PreferencesEvent.SetNickname            -> event.nickname.element().let {
			justState(previous.copy(nickname = it, nicknameDraft = it.orEmpty()))
		}
		is PreferencesEvent.SetLastChange          -> justState(previous.copy(lastChange = event.time.takeIf { it > 0 }))
		is PreferencesEvent.SetResetCompleted      -> justSignal(PreferencesSignal.ResetCompleted)
		else                                       -> null
	}
}

/** Never completes: it keeps feeding the loop until the view model is cleared. */
class ObservePreferencesHandler(
	private val notifications: NotificationsRepository,
	private val textSize: TextSizeRepository,
	private val nickname: NicknameRepository,
	private val lastChange: LastChangeRepository
) : RxSingleSideEffectHandler<PreferencesEffect.Observe>(disposeOnNewEffect = true) {

	override fun checkClass(effect: SideEffect) = effect is PreferencesEffect.Observe

	override fun effectToFlowable(effect: PreferencesEffect.Observe): Flowable<Event> = Flowable.merge(
		notifications.retrieve().map<Event> { PreferencesEvent.SetNotifications(it) },
		textSize.retrieve().map<Event> { PreferencesEvent.SetTextSize(it) },
		nickname.retrieve().map<Event> { PreferencesEvent.SetNickname(it) },
		lastChange.retrieve().map<Event> { PreferencesEvent.SetLastChange(it) }
	).toAsync()
}

class WritePreferencesHandler(
	private val notifications: NotificationsRepository,
	private val textSize: TextSizeRepository,
	private val nickname: NicknameRepository,
	private val lastChange: LastChangeRepository
) : RxSingleSideEffectHandler<PreferencesEffect.Write>(disposeOnNewEffect = false) {

	override fun checkClass(effect: SideEffect) = effect is PreferencesEffect.Write

	override fun effectToFlowable(effect: PreferencesEffect.Write): Flowable<Event> =
		// The repositories write as soon as they are called: defer moves that to the background thread
		Single.defer { write(effect) }
			.map<Event> { if (effect is PreferencesEffect.Reset) PreferencesEvent.SetResetCompleted else NoOpEvent }
			.toAsync()
			.toFlowable()

	private fun write(effect: PreferencesEffect.Write): Single<Boolean> = when (effect) {
		is PreferencesEffect.SaveNotifications -> notifications.update(effect.enabled).flatMap { saveTime() }
		is PreferencesEffect.SaveTextSize      -> textSize.update(effect.size).flatMap { saveTime() }
		is PreferencesEffect.SaveNickname      -> nickname.update(effect.nickname).flatMap { saveTime() }
		// Deleting a preference brings back its default
		is PreferencesEffect.Reset             -> notifications.delete()
			.flatMap { textSize.delete() }
			.flatMap { nickname.delete() }
			.flatMap { lastChange.delete() }
	}

	private fun saveTime() = lastChange.update(System.currentTimeMillis())
}
