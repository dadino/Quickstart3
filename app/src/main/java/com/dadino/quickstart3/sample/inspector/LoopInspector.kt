package com.dadino.quickstart3.sample.inspector

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import timber.log.Timber

/** Keeps the latest events (IN) and Next (OUT) logged by the updaters, so that the app can show its own loops at work. */
object LoopInspector {

	private const val MAX_ENTRIES = 200
	private const val UPDATER_SUFFIX = "Updater"

	enum class Direction(val prefix: String) {
		In("IN: "),
		Out("OUT: ")
	}

	data class Entry(val id: Long, val loop: String, val direction: Direction, val message: String)

	private val mutableEntries = MutableStateFlow<List<Entry>>(emptyList())

	/** Newest first. */
	val entries: StateFlow<List<Entry>> = mutableEntries

	val tree: Timber.Tree = object : Timber.Tree() {
		override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
			if (tag?.endsWith(UPDATER_SUFFIX) != true) return
			val direction = Direction.entries.firstOrNull { message.startsWith(it.prefix) } ?: return
			mutableEntries.update { entries ->
				val entry = Entry(
					id = (entries.firstOrNull()?.id ?: 0L) + 1,
					loop = tag.removeSuffix(UPDATER_SUFFIX),
					direction = direction,
					message = message.removePrefix(direction.prefix)
				)
				(listOf(entry) + entries).take(MAX_ENTRIES)
			}
		}
	}

	fun clear() {
		mutableEntries.value = emptyList()
	}
}
