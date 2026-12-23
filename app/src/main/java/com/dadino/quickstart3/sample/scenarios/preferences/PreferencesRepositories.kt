package com.dadino.quickstart3.sample.scenarios.preferences

import android.content.Context
import android.content.SharedPreferences
import com.dadino.quickstart3.core.repositories.PrefBooleanRepository
import com.dadino.quickstart3.core.repositories.PrefIntRepository
import com.dadino.quickstart3.core.repositories.PrefLongRepository
import com.dadino.quickstart3.core.repositories.PrefStringRepository

const val DEFAULT_TEXT_SIZE = 16

/** One repository for each preference. They emit the stored value first, then every change to it, whoever makes it. */

class NotificationsRepository(context: Context) : PrefBooleanRepository(context.samplePreferences()) {
	override val key = "notifications"
	override val default = true
}

class TextSizeRepository(context: Context) : PrefIntRepository(context.samplePreferences()) {
	override val key = "text_size"
	override val default = DEFAULT_TEXT_SIZE
}

/** When a preference was last saved, in milliseconds. */
class LastChangeRepository(context: Context) : PrefLongRepository(context.samplePreferences()) {
	override val key = "last_change"
	override val default = 0L
}

/** A string can be missing, so this one emits an Optional. */
class NicknameRepository(context: Context) : PrefStringRepository(context.samplePreferences()) {
	override val key = "nickname"
	override val default: String? = null
}

private fun Context.samplePreferences(): SharedPreferences = getSharedPreferences("sample", Context.MODE_PRIVATE)
