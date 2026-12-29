package com.risinghq.brisa

data class Line(val spanish: String, val english: String)

class Scene(val title: String, val goal: String, val hint: String, dialogue: List<String>) {
    val lines = dialogue.map { Line(it.substringBefore('|'), it.substringAfter('|')) }
}

enum class Mode { Read, Listen, Build, Write }

data class Task(val scene: Int, val turn: Int, val mode: Mode) {
    val episode get() = scenes[scene]
    val line get() = episode.lines[turn]
    val answer get() = if (mode == Mode.Read) line.english else line.spanish

    fun choices(): List<String> {
        val options = episode.lines.map { if (mode == Mode.Read) it.english else it.spanish }
        return (options.filterNot { it == answer }.shuffled().take(2) + answer).shuffled()
    }

    fun accepts(text: String) = normalize(text) == normalize(answer)
}

private fun normalize(text: String) = text.lowercase()
    .replace(Regex("[¿?¡!.,]"), "").trim().replace(Regex("\\s+"), " ")

val episodes = scenes.mapIndexed { index, scene ->
    Mode.entries.flatMap { mode ->
        scene.lines.indices.map { turn -> Task(index, turn, mode) }
    }
}
val course = episodes.flatten()
val starts = episodes.runningFold(0) { offset, tasks -> offset + tasks.size }
