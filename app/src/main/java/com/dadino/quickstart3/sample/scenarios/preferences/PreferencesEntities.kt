package com.dadino.quickstart3.sample.scenarios.preferences

import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.base.Optional
import com.dadino.quickstart3.core.entities.SideEffect
import com.dadino.quickstart3.core.entities.Signal
import com.dadino.quickstart3.core.entities.State

data class PreferencesState(
	val notifications: Boolean = true,
	val textSize: Int = DEFAULT_TEXT_SIZE,
	val nickname: String? = null,
	/** What the user is typing: stored only when they save it. */
	val nicknameDraft: String = "",
	val lastChange: Long? = null
) : State {
	val canSaveNickname get() = nicknameDraft.isNotBlank() && nicknameDraft != nickname
}

sealed class PreferencesEvent : Event() {
	data class OnNotificationsChanged(val enabled: Boolean) : PreferencesEvent()
	data class OnTextSizeChanged(val size: Int) : PreferencesEvent()
	data class OnNicknameDraftChanged(val nickname: String) : PreferencesEvent()
	data object OnSaveNicknameClicked : PreferencesEvent()
	data object OnResetClicked : PreferencesEvent()

	data class SetNotifications(val enabled: Boolean) : PreferencesEvent()
	data class SetTextSize(val size: Int) : PreferencesEvent()
	data class SetNickname(val nickname: Optional<String>) : PreferencesEvent()
	data class SetLastChange(val time: Long) : PreferencesEvent()
	data object SetResetCompleted : PreferencesEvent()
}

sealed class PreferencesSignal : Signal() {
	data object ResetCompleted : PreferencesSignal()
}

sealed class PreferencesEffect : SideEffect() {
	data object Observe : PreferencesEffect()

	sealed class Write : PreferencesEffect()
	data class SaveNotifications(val enabled: Boolean) : Write()
	data class SaveTextSize(val size: Int) : Write()
	data class SaveNickname(val nickname: String) : Write()
	data object Reset : Write()
}
