package com.revenera.gcs

import org.springframework.stereotype.Component
import java.util.concurrent.ConcurrentHashMap
import kotlin.time.Duration
import kotlin.time.TimeSource

@Component
class TtlCache(
	private val ttl: Duration
) {
	private data class Entry(
		val value: Any,
		val created: TimeSource.Monotonic.ValueTimeMark
	)

	private val entries = ConcurrentHashMap<Any, Entry>()

	@Suppress("UNCHECKED_CAST")
	fun <K : Any, V : Any> get(key: K, loader: () -> V): V {
		val entry = entries[key]

		if (entry != null && entry.created.elapsedNow() < ttl)
			return entry.value as V

		return loader().also { value ->
			entries[key] = Entry(value, TimeSource.Monotonic.markNow())
		}
	}
}