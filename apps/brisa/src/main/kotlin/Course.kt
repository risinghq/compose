package com.risinghq.brisa

data class Line(
    val target: String,
    val english: String,
    val reading: String = "",
    val tiles: List<String> = target.split(" "),
    val otherWritings: List<String> = emptyList()
) {
    val display get() = if (reading.isEmpty()) target else "$target\n$reading"
}

class Scene(val title: String, val goal: String, val hint: String, val lines: List<Line>)

enum class Mode { Read, Listen, Build, Write }

data class Task(val scene: Int, val turn: Int, val mode: Mode, val episode: Scene) {
    val line get() = episode.lines[turn]
    val answer get() = if (mode == Mode.Read) line.english else line.target

    fun choices(): List<String> {
        val options = episode.lines.map { if (mode == Mode.Read) it.english else it.target }
        return (options.filterNot { it == answer }.shuffled().take(2) + answer).shuffled()
    }

    fun accepts(text: String): Boolean {
        fun canonical(value: String): String {
            val normalized = normalize(value)
            return if (mode != Mode.Read && line.reading.isNotEmpty()) normalized.replace(" ", "") else normalized
        }
        val typed = canonical(text)
        if (typed == canonical(answer)) return true
        return mode == Mode.Write && line.otherWritings.any { typed == canonical(it) }
    }

    fun feedbackDetail(): String = when {
        mode == Mode.Read -> line.display
        mode == Mode.Write && line.otherWritings.isNotEmpty() ->
            line.english + "\nYou can also write " + line.otherWritings.joinToString(" / ")
        else -> line.english
    }
}

private fun normalize(text: String) = text.lowercase().replace("ß", "ss").replace('’', '\'')
    .replace(Regex("[¿?¡!.,，。？！、]"), "").trim().replace(Regex("\\s+"), " ")

class Course(
    val name: String,
    val tag: String,
    val scenes: List<Scene>,
    val vocabulary: List<Line>,
    val praise: String
) {
    val episodes = scenes.mapIndexed { index, scene ->
        Mode.entries.flatMap { mode ->
            scene.lines.indices.map { turn -> Task(index, turn, mode, scene) }
        }
    }
    val tasks = episodes.flatten()
    val starts = episodes.runningFold(0) { offset, turns -> offset + turns.size }

    fun progressFile(owner: String) = if (tag == "es-PE") "radio-$owner" else "radio-$tag-$owner"
}

private fun translatedLine(text: String, original: Line): Line {
    if ('|' !in text) return Line(text, original.english)
    val tiles = text.substringBefore('|').split(" ")
    return Line(tiles.joinToString(""), original.english, text.substringAfter('|'), tiles)
}

fun pictureWords(words: List<String>): List<Line> {
    require(words.size == spanishWords.size)
    return words.zip(spanishWords, ::translatedLine)
}

fun translatedCourse(name: String, tag: String, praise: String, words: List<String>, scripts: List<Script>): Course {
    require(scripts.size == spanish.scenes.size)
    val vocabulary = pictureWords(words)
    val scenes = scripts.zip(spanish.scenes) { script, original ->
        require(script.lines.size == original.lines.size)
        val lines = script.lines.toList().zip(original.lines) { text, source -> translatedLine(text, source) }
        Scene(original.title, original.goal, script.hint, lines)
    }
    return Course(name, tag, scenes, vocabulary, praise)
}

class Script(val hint: String, vararg val lines: String)
