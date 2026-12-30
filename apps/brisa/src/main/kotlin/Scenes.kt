package com.risinghq.brisa

val studioVisit = listOf(
    Line("Hola, soy Ana. ¿Trabajas en la radio?", "Hi, I’m Ana. Do you work at the radio station?"),
    Line("Sí, soy Leo. ¿Necesitas ayuda?", "Yes, I’m Leo. Do you need help?"),
    Line("Sí, con el programa.", "Yes, with the show.")
)

private val scenes = listOf(
    Scene("On the air", "Introduce yourself at Radio Mar", "Soy means I am. Use it for names and roles.", listOf(
        Line("Hola, soy Inés.", "Hi, I’m Inés."),
        Line("Mucho gusto, soy Leo.", "Nice to meet you, I’m Leo."),
        Line("¿Trabajas en la radio?", "Do you work at the radio station?"),
        Line("Sí, grabo los sonidos de Lima.", "Yes, I record the sounds of Lima."),
        Line("¿Necesitas ayuda con el programa?", "Do you need help with the show?"),
        Line("Claro, vamos al mercado.", "Of course, let’s go to the market.")
    )),
    Scene("The missing cable", "Ask where equipment is", "Use está to locate one thing and están for several.", listOf(
        Line("¿Dónde está mi mochila?", "Where is my backpack?"),
        Line("Está debajo de la mesa.", "It’s under the table."),
        Line("¿Y los cables del micrófono?", "And the microphone cables?"),
        Line("Están dentro de la caja.", "They’re inside the box."),
        Line("Solo hay un cable aquí.", "There’s only one cable here."),
        Line("El otro está en mi bolsillo.", "The other one is in my pocket.")
    )),
    Scene("Market voices", "Ask permission before recording", "¿Puedo…? asks for permission. Follow it with an infinitive.", listOf(
        Line("Buenos días, ¿puedo hacerle una pregunta?", "Good morning, may I ask you a question?"),
        Line("Sí, pero tengo poco tiempo.", "Yes, but I don’t have much time."),
        Line("¿Puedo grabar su voz?", "May I record your voice?"),
        Line("Prefiero que grabes las frutas.", "I’d prefer you to record the fruit."),
        Line("¿Qué sonido hace una fruta?", "What sound does a fruit make?"),
        Line("Escucha cuando corto esta sandía.", "Listen when I cut this watermelon.")
    )),
    Scene("A ride south", "Confirm a route and fare", "Hasta marks the destination or end point of a trip.", listOf(
        Line("¿Este bus va hasta Barranco?", "Does this bus go to Barranco?"),
        Line("Sí, pasa por la plaza.", "Yes, it goes past the square."),
        Line("¿Cuánto cuesta el pasaje?", "How much is the fare?"),
        Line("Son dos soles por persona.", "It’s two soles per person."),
        Line("¿Me avisa cuando lleguemos?", "Will you let me know when we arrive?"),
        Line("Claro, siéntate cerca de la puerta.", "Sure, sit near the door.")
    )),
    Scene("Behind the stage", "Arrange a meeting with a musician", "Use a la una for one o’clock and a las for other hours.", listOf(
        Line("¿A qué hora empieza el ensayo?", "What time does rehearsal begin?"),
        Line("Empezamos a las cuatro.", "We start at four."),
        Line("¿Podemos llegar un poco antes?", "Can we arrive a little earlier?"),
        Line("El teatro abre a las tres.", "The theater opens at three."),
        Line("Entonces nos vemos a las tres y media.", "Then let’s meet at three thirty."),
        Line("Los espero en la entrada.", "I’ll wait for you at the entrance.")
    )),
    Scene("Wood and rhythm", "Compare two instruments", "Más … que compares two things. Tan … como describes equality.", listOf(
        Line("¿Cuál de los dos prefieres?", "Which of the two do you prefer?"),
        Line("El cajón pequeño suena más fuerte.", "The small cajón sounds louder."),
        Line("El grande es más antiguo que este.", "The big one is older than this one."),
        Line("¿Es tan pesado como parece?", "Is it as heavy as it looks?"),
        Line("Pesa menos que tu mochila.", "It weighs less than your backpack."),
        Line("Entonces llevamos los dos.", "Then we’ll take both.")
    )),
    Scene("Sudden drizzle", "Make a backup plan", "Si introduces a condition. The other half says what happens next.", listOf(
        Line("Está empezando a lloviznar.", "It’s starting to drizzle."),
        Line("Si llueve, guardamos el equipo.", "If it rains, we’ll put the equipment away."),
        Line("Hay una cafetería en la esquina.", "There’s a café on the corner."),
        Line("Podemos esperar allí un rato.", "We can wait there for a while."),
        Line("¿Y si grabamos la lluvia?", "What if we record the rain?"),
        Line("Buena idea, abre la ventana.", "Good idea, open the window.")
    )),
    Scene("The lost take", "Explain what just happened", "The preterite describes completed actions. Grabé means I recorded.", listOf(
        Line("¿Grabaste toda la canción?", "Did you record the whole song?"),
        Line("Solo grabé los primeros segundos.", "I only recorded the first few seconds."),
        Line("¿Qué pasó con la grabadora?", "What happened to the recorder?"),
        Line("Se acabó la batería.", "The battery ran out."),
        Line("Por suerte traje otra.", "Luckily I brought another one."),
        Line("Voy a pedir otra toma.", "I’m going to ask for another take.")
    )),
    Scene("At the pier", "Interview a neighbor about childhood", "Use the imperfect for habits in the past, like venía and jugaba.", listOf(
        Line("¿Venía mucho aquí de niña?", "Did you come here often as a child?"),
        Line("Venía todos los domingos.", "I used to come every Sunday."),
        Line("¿Con quién pasaba la tarde?", "Who did you spend the afternoon with?"),
        Line("Jugaba con mis primos en la arena.", "I played with my cousins in the sand."),
        Line("¿Qué recuerda de esos días?", "What do you remember about those days?"),
        Line("Siempre escuchábamos las olas.", "We always listened to the waves.")
    )),
    Scene("The final mix", "Give instructions in the studio", "Use direct commands like sube and baja with a friend.", listOf(
        Line("Pon primero el sonido del mar.", "Play the sound of the sea first."),
        Line("¿Cuándo entra la música?", "When does the music come in?"),
        Line("Espera hasta el final de la entrevista.", "Wait until the end of the interview."),
        Line("La guitarra casi no se oye.", "You can barely hear the guitar."),
        Line("Sube un poco el volumen.", "Turn the volume up a little."),
        Line("Ahora se escucha mucho mejor.", "Now it sounds much better.")
    )),
    Scene("One minute left", "Describe plans for a live broadcast", "Ir a plus an infinitive describes a plan.", listOf(
        Line("Vamos a salir al aire en un minuto.", "We’re going on air in one minute."),
        Line("¿Quién va a presentar el programa?", "Who’s going to introduce the show?"),
        Line("Tú vas a contar nuestra historia.", "You’re going to tell our story."),
        Line("Me voy a poner nervioso.", "I’m going to get nervous."),
        Line("Respira y habla despacio.", "Breathe and speak slowly."),
        Line("Voy a empezar con una pregunta.", "I’m going to start with a question.")
    )),
    Scene("Letters from Lima", "Reflect on a project and imagine the next one", "The conditional ending -ría expresses what someone would do.", listOf(
        Line("¿Qué cambiarías del programa?", "What would you change about the show?"),
        Line("Me gustaría incluir más voces.", "I’d like to include more voices."),
        Line("¿A quién entrevistarías primero?", "Who would you interview first?"),
        Line("Hablaría con la gente del puerto.", "I’d talk to the people at the port."),
        Line("Podríamos viajar por toda la costa.", "We could travel along the entire coast."),
        Line("Sería el comienzo de otra historia.", "It would be the beginning of another story.")
    ))
)

val spanish = Course("Spanish", "es-PE", scenes, spanishWords, "¡Muy bien!")
