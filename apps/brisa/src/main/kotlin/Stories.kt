package com.risinghq.brisa

data class Turn(val start: Int, val end: Int, val speaker: String, val text: String)
data class Phrase(val time: Int, val english: String, val spanish: String, val tip: String, val example: String)
data class Prompt(val time: Int, val question: String, val hint: String)
data class Story(
    val id: String, val title: String, val level: String, val setup: String,
    val vocabulary: String, val prompts: List<Prompt>, val phrases: List<Phrase>,
    val conclusion: String, val duration: Int
)

fun readTurns(rows: List<String>): List<Turn> = rows.filter(String::isNotBlank).map { row ->
    val (start, end, speaker, words) = row.split('\t', limit = 4)
    Turn(start.toInt(), end.toInt(), speaker, words)
}.also { turns ->
    require(turns.isNotEmpty() && turns.all { it.start >= 0 && it.end > it.start })
    require(turns.zipWithNext().all { (a, b) -> a.start <= b.start })
}

fun List<Turn>.atTime(time: Int) = indexOfLast { it.start <= time }.coerceAtLeast(0)

fun nextPrompt(prompts: List<Prompt>, before: Int, now: Int) =
    prompts.firstOrNull { before < it.time && it.time <= now }

fun listeningRate(positionMs: Int, fixed: Float?): Float {
    if (fixed != null) return fixed
    val step = (positionMs / 12_000).coerceIn(0, 10)
    return (90 + step) / 100f
}

fun nextReview(day: Long, streak: Int) = day + listOf(1, 3, 7, 14, 30)[streak.coerceIn(0, 4)]

val mysteries = listOf(
    Story("CAVmZQqudPE", "La lista más inútil del mundo", "B1+",
        "Un piloto tiene la lista de emergencia delante de los ojos. ¿Por qué no puede usarla cuando más la necesita?",
        "checklist   ·   lista de comprobación\ncockpit   ·   cabina del piloto\ncanopy   ·   cubierta de la cabina\nejector seat   ·   asiento eyectable",
        listOf(Prompt(93370, "¿Qué cambia al saber que es un avión militar?", "It might be…  ·  Podría ser…"),
            Prompt(177909, "¿Qué le pasará a la lista durante una emergencia?", "What if…?  ·  ¿Y si…?")),
        listOf(Phrase(35362, "Not quite", "No exactamente", "Suaviza una corrección cuando alguien acierta en parte.", "Not quite. We leave on Friday."),
            Phrase(122893, "That’s pretty close", "Estás bastante cerca", "Aquí pretty aumenta el grado de cercanía de una respuesta.", "That’s pretty close. It was 1998."),
            Phrase(217940, "I assumed", "Daba por hecho", "Presenta una creencia previa que ahora pones en duda.", "I assumed you had the keys.")),
        "El primer paso desprende la cubierta donde está escrita la lista. El piloto pierde el resto de las instrucciones.", 254280),
    Story("8E_vDRaiWfc", "Las cartas manchadas", "B2",
        "En el siglo XIX, las cartas que pasaban por una isla de Malta llegaban con manchas y cortes. ¿Qué ocurría en el camino?",
        "ink   ·   tinta\nslit   ·   corte estrecho\nmail   ·   correo",
        listOf(Prompt(93540, "¿Qué sospechan que alguien hacía con las cartas?", "They might have…  ·  Puede que hayan…"),
            Prompt(283860, "Si la carta sigue intacta, ¿para qué sirven los cortes?", "Maybe they wanted to…  ·  Quizás querían…")),
        listOf(Phrase(55300, "Not necessarily", "No necesariamente", "Cuestiona una conclusión sin descartarla.", "Is it expensive? Not necessarily."),
            Phrase(171580, "Is it still…?", "¿Sigue siendo…?", "Still comprueba si algo se mantiene tras un cambio.", "Is it still available?"),
            Phrase(183340, "That was gonna be", "Esa iba a ser", "Gonna es la forma oral informal de going to. Con was expresa un plan anterior.", "That was gonna be my answer.")),
        "Los cortes dejaban pasar el humo con el que intentaban desinfectar las cartas. El tratamiento podía mancharlas.", 386160),
    Story("VkIjf793I_M", "Las noches naranjas de Hawái", "B2",
        "En Hawái elegían farolas antiguas que teñían la calle de naranja. ¿Qué querían ver en el cielo?",
        "streetlamp   ·   farola\nsodium   ·   sodio\nwavelength   ·   longitud de onda",
        listOf(Prompt(97300, "¿Qué tiene de especial la luz de estas farolas?", "It makes things look…  ·  Hace que las cosas se vean…"),
            Prompt(352900, "¿Quién necesitaría oscuridad en un volcán?", "My guess is…  ·  Creo que…")),
        listOf(Phrase(74060, "Just in case", "Por si acaso", "Explica una precaución sin repetir el riesgo.", "Take a jacket, just in case."),
            Phrase(122260, "I also suspect", "También sospecho", "Añade una teoría que todavía no puedes confirmar.", "I also suspect he knew."),
            Phrase(143340, "I’m wondering if", "Me pregunto si", "Propone una posibilidad de forma indirecta. El sujeto va antes del verbo.", "I’m wondering if we missed a clue.")),
        "Los observatorios podían filtrar la luz del sodio para ver mejor el cielo nocturno.", 502830),
    Story("4w3v5C-ToSs", "Una zapatilla, un vaso y un perro", "B2",
        "Tras jugar al hockey, Pearl busca una zapatilla. En Argentina buscaría un vaso de agua. ¿Qué se le ha caído?",
        "slipper   ·   zapatilla de casa\nfetch   ·   ir a buscar\ncontainer   ·   recipiente",
        listOf(Prompt(189820, "¿Qué tienen en común los países que mencionan?", "They all have…  ·  Todos tienen…"),
            Prompt(288540, "¿Qué objeto podría servir de recipiente?", "It could be…  ·  Podría ser…")),
        listOf(Phrase(271020, "I can’t figure out", "No logro entender", "Úsalo cuando intentas resolver algo y todavía no ves la solución.", "I can’t figure out why it stopped."),
            Phrase(445500, "As well", "También", "Suele ir al final de la frase para sumar otra idea.", "We play hockey as well."),
            Phrase(447740, "I probably should have", "Probablemente debí", "Con un participio, evalúa una decisión pasada.", "I probably should have called.")),
        "Pearl perdió un diente de leche. En el Reino Unido lo dejaría bajo la almohada. ¿Dónde lo dejabas tú?", 544640)
)

fun List<Story>.nextStory(last: String?, completed: (Story) -> Boolean): Story {
    val previous = firstOrNull { it.id == last }
    if (previous != null && !completed(previous)) return previous

    return firstOrNull { !completed(it) } ?: previous ?: first()
}
