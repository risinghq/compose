package com.risinghq.brisa

data class Recall(val stage: Int = 0, val due: Long = 0) {
    fun after(firstTry: Boolean, now: Long): Recall {
        if (!firstTry) return Recall(0, now + 600_000L)
        if (due > now) return this
        val days = listOf(1, 3, 7, 14, 30)
        val next = (stage + 1).coerceAtMost(days.size)
        return Recall(next, now + days[next - 1] * 86_400_000L)
    }
}

fun dueTurns(records: Map<Int, Recall>, now: Long): IntArray =
    records.entries.filter { it.value.due <= now }.sortedBy { it.value.due }
        .take(12).map { it.key }.toIntArray()
