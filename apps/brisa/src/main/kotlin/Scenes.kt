package com.risinghq.brisa

val scenes = listOf(
    Scene("On the air", "Introduce yourself at Radio Mar", "Soy means I am. Use it for names and roles.", listOf(
        "Hola, soy Inés.|Hi, I’m Inés.",
        "Mucho gusto, soy Leo.|Nice to meet you, I’m Leo.",
        "¿Trabajas en la radio?|Do you work at the radio station?",
        "Sí, grabo los sonidos de Lima.|Yes, I record the sounds of Lima.",
        "¿Necesitas ayuda con el programa?|Do you need help with the show?",
        "Claro, vamos al mercado.|Of course, let’s go to the market."
    )),
    Scene("The missing cable", "Ask where equipment is", "Use está to locate one thing and están for several.", listOf(
        "¿Dónde está mi mochila?|Where is my backpack?",
        "Está debajo de la mesa.|It’s under the table.",
        "¿Y los cables del micrófono?|And the microphone cables?",
        "Están dentro de la caja.|They’re inside the box.",
        "Solo hay un cable aquí.|There’s only one cable here.",
        "El otro está en mi bolsillo.|The other one is in my pocket."
    )),
    Scene("Market voices", "Ask permission before recording", "¿Puedo…? asks for permission. Follow it with an infinitive.", listOf(
        "Buenos días, ¿puedo hacerle una pregunta?|Good morning, may I ask you a question?",
        "Sí, pero tengo poco tiempo.|Yes, but I don’t have much time.",
        "¿Puedo grabar su voz?|May I record your voice?",
        "Prefiero que grabes las frutas.|I’d prefer you to record the fruit.",
        "¿Qué sonido hace una fruta?|What sound does a fruit make?",
        "Escucha cuando corto esta sandía.|Listen when I cut this watermelon."
    )),
    Scene("A ride south", "Confirm a route and fare", "Hasta marks the destination or end point of a trip.", listOf(
        "¿Este bus va hasta Barranco?|Does this bus go to Barranco?",
        "Sí, pasa por la plaza.|Yes, it goes past the square.",
        "¿Cuánto cuesta el pasaje?|How much is the fare?",
        "Son dos soles por persona.|It’s two soles per person.",
        "¿Me avisa cuando lleguemos?|Will you let me know when we arrive?",
        "Claro, siéntate cerca de la puerta.|Sure, sit near the door."
    )),
    Scene("Behind the stage", "Arrange a meeting with a musician", "Use a la una for one o’clock and a las for other hours.", listOf(
        "¿A qué hora empieza el ensayo?|What time does rehearsal begin?",
        "Empezamos a las cuatro.|We start at four.",
        "¿Podemos llegar un poco antes?|Can we arrive a little earlier?",
        "El teatro abre a las tres.|The theater opens at three.",
        "Entonces nos vemos a las tres y media.|Then let’s meet at three thirty.",
        "Los espero en la entrada.|I’ll wait for you at the entrance."
    )),
    Scene("Wood and rhythm", "Compare two instruments", "Más … que compares two things. Tan … como describes equality.", listOf(
        "¿Cuál de los dos prefieres?|Which of the two do you prefer?",
        "El cajón pequeño suena más fuerte.|The small cajón sounds louder.",
        "El grande es más antiguo que este.|The big one is older than this one.",
        "¿Es tan pesado como parece?|Is it as heavy as it looks?",
        "Pesa menos que tu mochila.|It weighs less than your backpack.",
        "Entonces llevamos los dos.|Then we’ll take both."
    )),
    Scene("Sudden drizzle", "Make a backup plan", "Si introduces a condition. The other half says what happens next.", listOf(
        "Está empezando a lloviznar.|It’s starting to drizzle.",
        "Si llueve, guardamos el equipo.|If it rains, we’ll put the equipment away.",
        "Hay una cafetería en la esquina.|There’s a café on the corner.",
        "Podemos esperar allí un rato.|We can wait there for a while.",
        "¿Y si grabamos la lluvia?|What if we record the rain?",
        "Buena idea, abre la ventana.|Good idea, open the window."
    )),
    Scene("The lost take", "Explain what just happened", "The preterite describes completed actions. Grabé means I recorded.", listOf(
        "¿Grabaste toda la canción?|Did you record the whole song?",
        "Solo grabé los primeros segundos.|I only recorded the first few seconds.",
        "¿Qué pasó con la grabadora?|What happened to the recorder?",
        "Se acabó la batería.|The battery ran out.",
        "Por suerte traje otra.|Luckily I brought another one.",
        "Voy a pedir otra toma.|I’m going to ask for another take."
    )),
    Scene("At the pier", "Interview a neighbor about childhood", "Use the imperfect for habits in the past, like venía and jugaba.", listOf(
        "¿Venía mucho aquí de niña?|Did you come here often as a child?",
        "Venía todos los domingos.|I used to come every Sunday.",
        "¿Con quién pasaba la tarde?|Who did you spend the afternoon with?",
        "Jugaba con mis primos en la arena.|I played with my cousins in the sand.",
        "¿Qué recuerda de esos días?|What do you remember about those days?",
        "Siempre escuchábamos las olas.|We always listened to the waves."
    )),
    Scene("The final mix", "Give instructions in the studio", "Use direct commands like sube and baja with a friend.", listOf(
        "Pon primero el sonido del mar.|Play the sound of the sea first.",
        "¿Cuándo entra la música?|When does the music come in?",
        "Espera hasta el final de la entrevista.|Wait until the end of the interview.",
        "La guitarra casi no se oye.|You can barely hear the guitar.",
        "Sube un poco el volumen.|Turn the volume up a little.",
        "Ahora se escucha mucho mejor.|Now it sounds much better."
    )),
    Scene("One minute left", "Describe plans for a live broadcast", "Ir a plus an infinitive describes a plan.", listOf(
        "Vamos a salir al aire en un minuto.|We’re going on air in one minute.",
        "¿Quién va a presentar el programa?|Who’s going to introduce the show?",
        "Tú vas a contar nuestra historia.|You’re going to tell our story.",
        "Me voy a poner nervioso.|I’m going to get nervous.",
        "Respira y habla despacio.|Breathe and speak slowly.",
        "Voy a empezar con una pregunta.|I’m going to start with a question."
    )),
    Scene("Letters from Lima", "Reflect on a project and imagine the next one", "The conditional ending -ría expresses what someone would do.", listOf(
        "¿Qué cambiarías del programa?|What would you change about the show?",
        "Me gustaría incluir más voces.|I’d like to include more voices.",
        "¿A quién entrevistarías primero?|Who would you interview first?",
        "Hablaría con la gente del puerto.|I’d talk to the people at the port.",
        "Podríamos viajar por toda la costa.|We could travel along the entire coast.",
        "Sería el comienzo de otra historia.|It would be the beginning of another story."
    ))
)
