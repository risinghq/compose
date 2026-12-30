package com.risinghq.brisa

data class ListeningPrompt(
    val question: String,
    val answers: List<String>,
    val correct: Int,
    val cue: Int,
    val hint: String,
    val explanation: String
)

data class Recording(
    val title: String,
    val introduction: String,
    val audio: Int,
    val sourceSecond: Int,
    val captions: List<Pair<Int, String>>,
    val amplitudes: IntArray,
    val prompts: List<ListeningPrompt>
) {
    fun captionAt(milliseconds: Int) = captions.last { it.first <= milliseconds }.second
}

val radioSeries = listOf(
    Recording("Pez in the studio",
        "The interviewer thinks recording each instrument separately is a first for the band. Listen for the pushback.",
        R.raw.pez, 18,
        listOf(0 to "¿Se había hecho en algún disco eso?", 2350 to "¿En qué disco se había hecho?",
            4350 to "Lo hiciste en el primer disco…", 6200 to "¿En tu primer disco hicimos eso?",
            7540 to "Grabamos la base…", 9200 to "[Several voices overlap]",
            11680 to "¿Qué te pasa?", 12940 to "Yo grabé en vivo, querido."),
        intArrayOf(35,46,46,45,41,42,40,33,20,34,39,49,27,22,14,26,48,35,
            50,45,34,41,18,28,29,38,24,7,9,9,10,19,31,20,48,55,18,35,40,33,47,29,63,23,33,31,50,56,53,34,8,4),
        listOf(
            ListeningPrompt("What do they disagree about?", listOf("Which instrument to record first",
                "Whether they’ve recorded this way before", "Where to play their next concert"), 1, 2250,
                "Listen for algún disco, then qué disco. What changes?",
                "He shifts from asking whether it happened to asking which album it happened on. Se había hecho means “it had been done”."),
            ListeningPrompt("Why does he say “¿Qué te pasa?”", listOf("He’s pushing back on a bandmate’s story",
                "He’s asking if someone feels ill", "He’s introducing the next song"), 0, 11500,
                "Listen to the words just after the question. What is he insisting on?",
                "He insists he recorded live. Try saying “¿Qué te pasa?” with concern, then in disbelief. What changes?")
        )),
    Recording("Cut that part!",
        "The interviewer tries to rescue his question. Listen for the moment the interview itself becomes the joke.",
        R.raw.retake, 33,
        listOf(0 to "Bueno, pero esta es la primera vez que…", 3100 to "¿Cuál es el disco…?",
            4730 to "Ah… ¿uno por uno?", 6760 to "Cortá, cortá…", 7950 to "[Laughter]", 10900 to "Cortá esta parte."),
        intArrayOf(53,35,24,22,44,51,43,62,54,15,31,5,16,33,52,34,42,62,49,61,33,34,46,42,46,50,
            22,21,26,27,30,35,59,31,31,30,25,24,22,39,40,33,25,24,20,19,43,42,8,9,14,12),
        listOf(
            ListeningPrompt("What happens to the opening sentence?", listOf("He changes to English",
                "He repeats it word for word", "Another question cuts it short"), 2, 0,
                "Does he finish the thought after que?",
                "He starts “This is the first time that…” and trails off. The next voice jumps in with a question."),
            ListeningPrompt("What makes the ending funny?", listOf("The bit they want cut is still in the interview",
                "They ask for a shorter song", "They forget the name of the band"), 0, 6600,
                "What does esta parte refer to?",
                "Cortá esta parte means “Cut this part.” In Argentina, the command with vos puts the stress on the last syllable of cortá.")
        )),
    Recording("Wait or get to work?",
        "The band explains how it became independent. Listen for how a practical choice turned into a habit.",
        R.raw.laburar, 293,
        listOf(0 to "Tenemos esto. ¿Qué vamos a hacer?", 1450 to "¿Vamos a quedarnos esperando…",
            2950 to "…o vamos a ponernos a laburar?", 6900 to "Después de diez años nos acostumbramos a eso…",
            9350 to "Le vimos todo el lado bueno.", 11250 to "Conocemos perfectamente todo el lado malo…",
            13650 to "Pero le vimos el lado bueno…"),
        intArrayOf(27,44,36,30,28,36,27,32,58,35,43,38,64,16,13,14,19,44,46,8,25,10,14,24,55,43,
            38,50,36,31,30,27,41,48,65,53,13,9,29,46,31,44,66,51,46,6,32,58,44,54,23,13),
        listOf(
            ListeningPrompt("What does laburar mean here?", listOf("Take a break", "Get to work", "Wait for news"), 1, 1100,
                "He contrasts it with quedarse esperando.",
                "Laburar is informal Spanish for trabajar. Ponernos a laburar means “get to work”."),
            ListeningPrompt("How does he feel after ten years?", listOf("He regrets the choice",
                "He thinks it was effortless", "He sees the benefits despite the drawbacks"), 2, 6750,
                "Listen for the contrast after pero.",
                "He knows the downsides well. Pero shifts the emphasis back to what they gained. Which side would you emphasize?")
        ))
)
