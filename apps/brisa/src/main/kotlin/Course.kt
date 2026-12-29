package com.risinghq.brisa

data class Phrase(val spanish: String, val english: String)

data class Lesson(val title: String, val phrases: List<Phrase>) {
    val size = phrases.size * 2

    fun question(step: Int): Question {
        val reverse = step >= phrases.size
        val phrase = phrases[step % phrases.size]
        val choices = phrases.map { if (reverse) it.spanish else it.english }
        return Question(
            if (reverse) phrase.english else phrase.spanish,
            if (reverse) phrase.spanish else phrase.english,
            choices.shuffled()
        )
    }
}

data class Question(val prompt: String, val answer: String, val choices: List<String>)

val course = listOf(
    Lesson("First greetings", listOf(
        Phrase("Buenos días", "Good morning"),
        Phrase("Hasta mañana", "See you tomorrow"),
        Phrase("¿Cómo estás?", "How are you?")
    )),
    Lesson("At the café", listOf(
        Phrase("Un café, por favor", "A coffee, please"),
        Phrase("Agua sin gas", "Still water"),
        Phrase("La cuenta, gracias", "The bill, thank you")
    )),
    Lesson("Getting around", listOf(
        Phrase("A la derecha", "To the right"),
        Phrase("Todo recto", "Straight ahead"),
        Phrase("A la izquierda", "To the left")
    ))
)
