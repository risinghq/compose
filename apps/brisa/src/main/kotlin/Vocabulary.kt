package com.risinghq.brisa

val spanishWords = listOf(
    Line("la radio", "radio"),
    Line("el micrófono", "microphone"),
    Line("la grabadora", "recorder"),
    Line("los audífonos", "headphones"),
    Line("la mochila", "backpack"),
    Line("la caja", "box"),
    Line("el cable", "cable"),
    Line("la mesa", "table"),
    Line("la sandía", "watermelon"),
    Line("el bus", "bus"),
    Line("el teatro", "theater"),
    Line("el cajón", "box drum"),
    Line("la lluvia", "rain"),
    Line("la batería", "battery"),
    Line("la ola", "wave"),
    Line("la guitarra", "guitar")
)

val soundChecks = listOf(
    listOf(0, 1, 3), listOf(4, 5, 6, 7), listOf(8, 2, 1),
    listOf(9, 4, 3), listOf(10, 1, 15), listOf(11, 15, 4),
    listOf(12, 2, 7), listOf(13, 2, 6), listOf(14, 12, 9),
    listOf(15, 14, 3), listOf(0, 1, 2), listOf(11, 10, 14)
)

fun Course.pictureChoices(word: Int): List<Int> {
    val others = vocabulary.indices.filterNot { it == word }.shuffled().take(3)
    return (others + word).shuffled()
}

fun Course.openingWords(queue: IntArray): List<Int> {
    val first = tasks[queue.first()]
    val start = starts[first.scene]
    if (queue.size != episodes[first.scene].size || queue.indices.any { queue[it] != start + it }) {
        return emptyList()
    }
    return soundChecks[first.scene]
}
