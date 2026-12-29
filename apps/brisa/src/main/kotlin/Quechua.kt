package com.risinghq.brisa

val quechua = Course("Quechua", "quy-PE", listOf(
    Scene("On the air", "Introduce yourself at Radio Mar", "Suti means name. Add -y for my name and -yki for your name.", listOf(
        Line("Imaynallam kachkanki?", "How are you?"),
        Line("Allinllam kachkani.", "I’m fine."),
        Line("Imataq sutiyki?", "What is your name?"),
        Line("Sutiymi Inés.", "My name is Inés."),
        Line("Maymantataq kanki?", "Where are you from?"),
        Line("Ayakuchumantam kani.", "I’m from Ayacucho.")
    )),
    Scene("The missing cable", "Find things in the studio", "Maypi asks where. Attach -pi to a place to say in or at.", listOf(
        Line("Maypitaq qipiy?", "Where is my bundle?"),
        Line("Mesapa uranpim kachkan.", "It’s under the table."),
        Line("Imataq qipiykipi kachkan?", "What’s in your bundle?"),
        Line("Huk cajam kachkan.", "There’s a box."),
        Line("Maypitaq cable?", "Where’s the cable?"),
        Line("Cajapa ukunpim kachkan.", "It’s inside the box.")
    )),
    Scene("Market voices", "Ask what people sell", "The ending -ta marks what someone buys, sells or eats.", listOf(
        Line("Imatataq rantikunki?", "What do you sell?"),
        Line("Papata rantikuni.", "I sell potatoes."),
        Line("Sarapas kanchu?", "Is there corn too?"),
        Line("Ari, sarapas kanmi.", "Yes, there’s corn too."),
        Line("Imatataq munanki?", "What do you want?"),
        Line("Sandíata munani.", "I want watermelon.")
    )),
    Scene("A ride south", "Say where you are going", "Add -man to the destination and -manta to the place you leave.", listOf(
        Line("Maymantaq richkanki?", "Where are you going?"),
        Line("Limaman richkani.", "I’m going to Lima."),
        Line("Maymantataq hamuchkanki?", "Where are you coming from?"),
        Line("Wasiymantam hamuchkani.", "I’m coming from my house."),
        Line("Piwantaq rinki?", "Who will you go with?"),
        Line("Mamaywan risaq.", "I’ll go with my mother.")
    )),
    Scene("Behind the stage", "Ask who is singing", "The ending -chka- marks an action in progress.", listOf(
        Line("Pitaq takichkan?", "Who is singing?"),
        Line("Inésmi takichkan.", "Inés is singing."),
        Line("Maypitaq takichkan?", "Where is she singing?"),
        Line("Teatropim takichkan.", "She’s singing in the theater."),
        Line("Qampas takinkichu?", "Do you sing too?"),
        Line("Ari, ñuqapas takini.", "Yes, I sing too.")
    )),
    Scene("Wood and rhythm", "Describe two instruments", "Hatun means big and huchuy means small. Put them before the noun.", listOf(
        Line("Hayka cajontaq kan?", "How many box drums are there?"),
        Line("Iskay cajonmi kan.", "There are two box drums."),
        Line("Mayqintataq munanki?", "Which one do you want?"),
        Line("Huchuy cajonta munani.", "I want the small box drum."),
        Line("Hatun cajontachu apanki?", "Will you take the big box drum?"),
        Line("Ari, chayta apasaq.", "Yes, I’ll take that one.")
    )),
    Scene("Sudden drizzle", "Talk about the weather", "Add -chu to ask a yes-or-no question. Mana and -chu work together to say no.", listOf(
        Line("Kunan paramuchkanchu?", "Is it raining now?"),
        Line("Ari, sinchitam paramuchkan.", "Yes, it’s raining hard."),
        Line("Chirichu kachkan?", "Is it cold?"),
        Line("Mana chirichu.", "It’s not cold."),
        Line("Maypitaq suyasun?", "Where shall we wait?"),
        Line("Kaypi suyasun.", "Let’s wait here.")
    )),
    Scene("The lost take", "Ask about yesterday", "Add -rqa- before a personal ending to describe a past action.", listOf(
        Line("Qayna punchaw imatataq rurarqanki?", "What did you do yesterday?"),
        Line("Huk takita uyarirqani.", "I listened to a song."),
        Line("Pitaq takirqan?", "Who sang?"),
        Line("Leom takirqan.", "Leo sang."),
        Line("Qampas uyarirqankichu?", "Did you listen too?"),
        Line("Mana uyarirqanichu.", "I didn’t listen.")
    )),
    Scene("At the pier", "Talk about childhood", "Use -wan for with someone. Turay is how a woman refers to her brother.", listOf(
        Line("Maypitaq pukllarqanki?", "Where did you play?"),
        Line("Quchapa patanpi pukllarqani.", "I played by the lake."),
        Line("Piwantaq pukllarqanki?", "Who did you play with?"),
        Line("Turaywan pukllarqani.", "I played with my brother."),
        Line("Imatataq rurarqankichik?", "What did you do together?"),
        Line("Challwakunata qawarqaniku.", "We watched the fish.")
    )),
    Scene("The final mix", "Give studio instructions", "Use a verb ending in -y to give a command to one person.", listOf(
        Line("Kay takita uyariy.", "Listen to this song."),
        Line("Pitaq takichkan?", "Who is singing?"),
        Line("Mamaymi takichkan.", "My mother is singing."),
        Line("Sumaqtam takin.", "She sings beautifully."),
        Line("Hukmanta uyariy.", "Listen again."),
        Line("Añay, Inés.", "Thank you, Inés.")
    )),
    Scene("One minute left", "Say what you will do", "Add -saq to say what you will do and -sun to include your listener.", listOf(
        Line("Paqarin imatataq ruranki?", "What will you do tomorrow?"),
        Line("Wayra wasiman risaq.", "I’ll go to the radio station."),
        Line("Piwantaq rimanki?", "Who will you talk to?"),
        Line("Inéswan rimasaq.", "I’ll talk to Inés."),
        Line("Kuska risunchu?", "Shall we go together?"),
        Line("Ari, kuska risun.", "Yes, let’s go together.")
    )),
    Scene("Letters from Lima", "Plan a new story", "Munani means I want. Put the action you want to do before it with -yta.", listOf(
        Line("Imatataq rurayta munanki?", "What do you want to do?"),
        Line("Huk willakuyta qillqayta munani.", "I want to write a story."),
        Line("Imamantataq qillqanki?", "What will you write about?"),
        Line("Llaqtaymanta qillqasaq.", "I’ll write about my town."),
        Line("Pitaq ñawinchanqa?", "Who will read it?"),
        Line("Mamaymi ñawinchanqa.", "My mother will read it.")
    ))
), listOf(
    Line("radiyu", "radio"), Line("micrófono", "microphone"), Line("grabadora", "recorder"), Line("audífonos", "headphones"),
    Line("qipi", "bundle"), Line("caja", "box"), Line("cable", "cable"), Line("mesa", "table"),
    Line("sandía", "watermelon"), Line("bus", "bus"), Line("teatro", "theater"), Line("cajón", "box drum"),
    Line("para", "rain"), Line("pila", "battery"), Line("yaku", "water"), Line("guitarra", "guitar")
), "Allinmi!")
