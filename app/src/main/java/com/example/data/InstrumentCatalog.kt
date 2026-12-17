package com.example.data

object InstrumentCatalog {
    private fun buildInstrumentCourses(
        id: String,
        name: String,
        beginnerNotes: List<Int>,
        intermediateNotes: List<Int>
    ): List<CourseItem> = listOf(
        CourseItem(
            id = "${id}_desde_cero",
            title = "$name desde Cero",
            academyId = "musica",
            academyName = "Instrumentos • $name",
            level = SkillLevel.PRINCIPIANTE,
            description = "Domina postura, primeras notas, ritmo esencial y tu primera melodía en $name.",
            premiumOnly = false,
            xpReward = 150,
            lessons = listOf(
                LessonItem(
                    id = "${id}_l1",
                    title = "Postura, afinación y primeras notas",
                    durationMinutes = 8,
                    level = SkillLevel.PRINCIPIANTE,
                    summary = "Aprende la posición anatómica correcta, cómo producir un sonido limpio y las notas fundamentales.",
                    theorySteps = listOf(
                        "1. Coloca manos y hombros relajados manteniendo la espalda recta.",
                        "2. Identifica la nota raíz (Do / C4) y su quinta justa (Sol / G4).",
                        "3. Toca pulsos constantes de 4 tiempos contando 1-2-3-4 con el metrónomo."
                    ),
                    practiceExercise = "Pulsa la secuencia Do – Re – Mi – Sol lentamente en el panel interactivo.",
                    sampleNotes = beginnerNotes
                ),
                LessonItem(
                    id = "${id}_l2",
                    title = "Acordes básicos y ritmo de acompañamiento",
                    durationMinutes = 12,
                    level = SkillLevel.PRINCIPIANTE,
                    summary = "Construye tríadas mayores y menores para acompañar alabanzas y canciones populares.",
                    theorySteps = listOf(
                        "1. Acorde Mayor = Tónica + 3ra Mayor (+4 semitonos) + 5ta Justa (+7 semitonos).",
                        "2. Practica el cambio fluido entre Do Mayor (C) y Sol Mayor (G).",
                        "3. Mantén el pulso estable sin acelerar en los cambios de acorde."
                    ),
                    practiceExercise = "Alterna los acordes C → G → Am → F en compás 4/4.",
                    sampleNotes = listOf(60, 64, 67, 67, 71, 74)
                )
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "${id}_q1",
                    prompt = "¿Qué intervalos forman una tríada mayor básica en $name?",
                    options = listOf(
                        "Tónica, 3ra mayor y 5ta justa",
                        "Tónica, 2da menor y 4ta",
                        "Solo dos notas al unísono",
                        "Tónica y 7ma disminuida"
                    ),
                    correctIndex = 0,
                    explanation = "Toda tríada mayor se construye con la fundamental, su 3ra mayor (+4 semitonos) y su 5ta justa (+7 semitonos)."
                ),
                QuizQuestion(
                    id = "${id}_q2",
                    prompt = "¿Cuál es la prioridad técnica al iniciar una práctica en $name?",
                    options = listOf(
                        "Tocar lo más rápido posible desde el segundo 1",
                        "Postura relajada, sonido limpio y pulso estable a tempo lento",
                        "Ignorar la afinación del instrumento",
                        "Evitar usar metrónomo"
                    ),
                    correctIndex = 1,
                    explanation = "La precisión rítmica y la relajación muscular a tempo lento consolidan la memoria motriz."
                )
            )
        ),
        CourseItem(
            id = "${id}_intermedio",
            title = "$name Intermedio y Adoración",
            academyId = "musica",
            academyName = "Instrumentos • $name",
            level = SkillLevel.INTERMEDIO,
            description = "Escalas pentatónicas, arpegios expresivos, dinámicas y arreglos para banda o iglesia.",
            premiumOnly = true,
            xpReward = 240,
            lessons = listOf(
                LessonItem(
                    id = "${id}_l3",
                    title = "Escalas, articulación y fraseo melódico",
                    durationMinutes = 15,
                    level = SkillLevel.INTERMEDIO,
                    summary = "Desarrolla expresividad con ligaduras, dinámicas piano-forte y escalas mayores.",
                    theorySteps = listOf(
                        "1. Domina la escala pentatónica mayor para improvisar intros y puentes.",
                        "2. Controla la dinámica: suave en estrofas, brillante en el coro.",
                        "3. Respira musicalmente entre frases de 4 compases."
                    ),
                    practiceExercise = "Ejecuta la escala ascendente y descendente a 90 BPM.",
                    sampleNotes = intermediateNotes,
                    premiumOnly = true
                ),
                LessonItem(
                    id = "${id}_l4",
                    title = "Ensamble en vivo y progresiones modernas",
                    durationMinutes = 18,
                    level = SkillLevel.AVANZADO,
                    summary = "Aplica inversiones, tensiones sus4/add9 y lectura rápida de cifrado americano.",
                    theorySteps = listOf(
                        "1. Sustituye tríadas simples por acordes Cadd9 y G/B para transiciones suaves.",
                        "2. Coordina tu registro con el bajo y la batería para evitar choque de frecuencias.",
                        "3. Improvisa rellenos cortos únicamente al final de cada frase."
                    ),
                    practiceExercise = "Practica la progresión C – G/B – Am7 – Fadd9 a tempo normal.",
                    sampleNotes = listOf(60, 62, 64, 67, 72, 74),
                    premiumOnly = true
                )
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "${id}_q3",
                    prompt = "¿Para qué sirve el acorde sus4 en una progresión de adoración?",
                    options = listOf(
                        "Para crear una suspensión suave que resuelve hacia la 3ra del acorde",
                        "Para silenciar toda la banda",
                        "Para cambiar de instrumento",
                        "No tiene función armónica"
                    ),
                    correctIndex = 0,
                    explanation = "El acorde sus4 reemplaza temporalmente la 3ra por la 4ta justa, generando una atmósfera abierta y emotiva."
                )
            )
        )
    )

    val allInstruments: List<InstrumentSpec> = listOf(
        InstrumentSpec(
            id = "piano",
            name = "Piano",
            family = "Teclas",
            timbre = InstrumentTimbre.PIANO,
            tagline = "Armonía completa, lectura de partituras y acompañamiento.",
            chordsGuide = listOf("C (Do)" to listOf(60, 64, 67), "G (Sol)" to listOf(55, 59, 62), "Am (Lam)" to listOf(57, 60, 64), "F (Fa)" to listOf(53, 57, 60)),
            practiceSongTitle = "Preludio en Do Mayor",
            practiceSongBpm = 84,
            practiceNotes = listOf("Do" to 60, "Mi" to 64, "Sol" to 67, "Do5" to 72, "Si" to 71, "La" to 69, "Sol" to 67),
            courses = buildInstrumentCourses("piano", "Piano", listOf(60, 62, 64, 65, 67), listOf(60, 64, 67, 71, 72))
        ),
        InstrumentSpec(
            id = "guitarra_acustica",
            name = "Guitarra acústica",
            family = "Cuerdas",
            timbre = InstrumentTimbre.ACOUSTIC_GUITAR,
            tagline = "Rasgueos, arpegios y acordes abiertos para todo género.",
            chordsGuide = listOf("G" to listOf(43, 47, 50, 55), "C" to listOf(48, 52, 55, 60), "D" to listOf(50, 54, 57, 62), "Em" to listOf(40, 47, 52, 55)),
            practiceSongTitle = "Arpegio de Adoración",
            practiceSongBpm = 78,
            practiceNotes = listOf("Mi" to 52, "Si" to 59, "Sol" to 55, "Re" to 50, "Do" to 48, "Sol" to 55),
            courses = buildInstrumentCourses("guitarra_acustica", "Guitarra acústica", listOf(48, 52, 55, 60), listOf(52, 55, 59, 64))
        ),
        InstrumentSpec(
            id = "guitarra_electrica",
            name = "Guitarra eléctrica",
            family = "Cuerdas",
            timbre = InstrumentTimbre.ELECTRIC_GUITAR,
            tagline = "Power chords, riffs melódicos, bendings y solos con tono.",
            chordsGuide = listOf("E5" to listOf(40, 47, 52), "A5" to listOf(45, 52, 57), "D5" to listOf(50, 57, 62), "Cadd9" to listOf(48, 52, 55, 62)),
            practiceSongTitle = "Riff Eléctrico Brillante",
            practiceSongBpm = 104,
            practiceNotes = listOf("Mi" to 52, "Sol" to 55, "La" to 57, "Si" to 59, "Re" to 62, "Mi5" to 64),
            courses = buildInstrumentCourses("guitarra_electrica", "Guitarra eléctrica", listOf(52, 55, 57, 59), listOf(52, 57, 62, 64))
        ),
        InstrumentSpec(
            id = "bajo_electrico",
            name = "Bajo eléctrico",
            family = "Cuerdas",
            timbre = InstrumentTimbre.ELECTRIC_BASS,
            tagline = "Groove, enlace con el bombo y líneas melódicas profundas.",
            chordsGuide = listOf("C1" to listOf(36, 43), "G1" to listOf(31, 38), "A1" to listOf(33, 40), "F1" to listOf(29, 36)),
            practiceSongTitle = "Base Groove 4/4",
            practiceSongBpm = 92,
            practiceNotes = listOf("Do" to 36, "Sol" to 43, "La" to 33, "Fa" to 29, "Sol" to 31, "Do" to 36),
            courses = buildInstrumentCourses("bajo_electrico", "Bajo eléctrico", listOf(36, 38, 40, 43), listOf(36, 40, 43, 48))
        ),
        InstrumentSpec(
            id = "bateria",
            name = "Batería",
            family = "Percusión",
            timbre = InstrumentTimbre.DRUMS,
            tagline = "Independencia de extremidades, fills y ritmos de banda.",
            chordsGuide = listOf("Bombo" to listOf(36), "Caja" to listOf(38), "Hi-Hat" to listOf(42), "Crash" to listOf(49)),
            practiceSongTitle = "Ritmo Rock & Alabanza",
            practiceSongBpm = 96,
            practiceNotes = listOf("Bombo" to 36, "Hat" to 42, "Caja" to 38, "Hat" to 42, "Tom" to 45, "Crash" to 49),
            courses = buildInstrumentCourses("bateria", "Batería", listOf(36, 42, 38, 42), listOf(36, 38, 45, 49))
        ),
        InstrumentSpec(
            id = "violin",
            name = "Violín",
            family = "Cuerdas frotadas",
            timbre = InstrumentTimbre.VIOLIN,
            tagline = "Control de arco, afinación precisa y melodías clásicas.",
            chordsGuide = listOf("G3" to listOf(55), "D4" to listOf(62), "A4" to listOf(69), "E5" to listOf(76)),
            practiceSongTitle = "Melodía Lírica en Sol",
            practiceSongBpm = 76,
            practiceNotes = listOf("Sol" to 55, "La" to 57, "Si" to 59, "Re" to 62, "Mi" to 64, "La" to 69),
            courses = buildInstrumentCourses("violin", "Violín", listOf(55, 62, 69, 76), listOf(62, 66, 69, 74))
        ),
        InstrumentSpec(
            id = "saxofon",
            name = "Saxofón",
            family = "Viento madera",
            timbre = InstrumentTimbre.SAXOPHONE,
            tagline = "Embocadura, columna de aire y solos cálidos expresivos.",
            chordsGuide = listOf("Do" to listOf(60), "Mi" to listOf(64), "Sol" to listOf(67), "Sib" to listOf(70)),
            practiceSongTitle = "Balada Soul Instrumental",
            practiceSongBpm = 80,
            practiceNotes = listOf("Sol" to 67, "Sib" to 70, "Do" to 72, "Re" to 74, "Fa" to 77, "Sol" to 79),
            courses = buildInstrumentCourses("saxofon", "Saxofón", listOf(60, 62, 64, 67), listOf(64, 67, 70, 72))
        ),
        InstrumentSpec(
            id = "flauta",
            name = "Flauta",
            family = "Viento madera",
            timbre = InstrumentTimbre.FLUTE,
            tagline = "Respiración diafragmática, agilidad y timbre cristalino.",
            chordsGuide = listOf("Do5" to listOf(72), "Re5" to listOf(74), "Mi5" to listOf(76), "Sol5" to listOf(79)),
            practiceSongTitle = "Brisa Matinal",
            practiceSongBpm = 86,
            practiceNotes = listOf("Do5" to 72, "Re5" to 74, "Mi5" to 76, "Sol5" to 79, "La5" to 81, "Sol5" to 79),
            courses = buildInstrumentCourses("flauta", "Flauta", listOf(72, 74, 76, 79), listOf(74, 76, 79, 84))
        ),
        InstrumentSpec(
            id = "trompeta",
            name = "Trompeta",
            family = "Viento metal",
            timbre = InstrumentTimbre.TRUMPET,
            tagline = "Vibración labial, pistones y fanfarrias brillantes.",
            chordsGuide = listOf("Sib3" to listOf(58), "Re4" to listOf(62), "Fa4" to listOf(65), "Sib4" to listOf(70)),
            practiceSongTitle = "Fanfarria de Júbilo",
            practiceSongBpm = 100,
            practiceNotes = listOf("Do" to 60, "Mi" to 64, "Sol" to 67, "Do5" to 72, "Sol" to 67, "Do5" to 72),
            courses = buildInstrumentCourses("trompeta", "Trompeta", listOf(60, 64, 67, 72), listOf(62, 65, 69, 74))
        ),
        InstrumentSpec(
            id = "acordeon",
            name = "Acordeón",
            family = "Lengüetas libres",
            timbre = InstrumentTimbre.ACCORDION,
            tagline = "Manejo del fuelle, bajos Stradella y melodías folklóricas.",
            chordsGuide = listOf("C" to listOf(60, 64, 67), "F" to listOf(65, 69, 72), "G7" to listOf(67, 71, 74, 77)),
            practiceSongTitle = "Vals Alegre en Do",
            practiceSongBpm = 108,
            practiceNotes = listOf("Do" to 60, "Mi" to 64, "Sol" to 67, "Fa" to 65, "Re" to 62, "Do" to 60),
            courses = buildInstrumentCourses("acordeon", "Acordeón", listOf(60, 64, 67, 65), listOf(60, 65, 67, 72))
        ),
        InstrumentSpec(
            id = "teclado",
            name = "Teclado",
            family = "Teclas electrónicas",
            timbre = InstrumentTimbre.KEYBOARD,
            tagline = "Pads atmosféricos, capas de sintetizador y acompañamientos.",
            chordsGuide = listOf("Cmaj7" to listOf(60, 64, 67, 71), "Am9" to listOf(57, 60, 64, 71), "Fmaj7" to listOf(53, 57, 60, 64)),
            practiceSongTitle = "Pad Celestial",
            practiceSongBpm = 72,
            practiceNotes = listOf("Do" to 60, "Sol" to 67, "Si" to 71, "La" to 69, "Mi" to 64, "Fa" to 65),
            courses = buildInstrumentCourses("teclado", "Teclado", listOf(60, 64, 67, 71), listOf(57, 60, 64, 69))
        ),
        InstrumentSpec(
            id = "ukelele",
            name = "Ukelele",
            family = "Cuerdas",
            timbre = InstrumentTimbre.UKULELE,
            tagline = "Fácil de iniciar, acordes alegres y rasgueo isleño.",
            chordsGuide = listOf("C" to listOf(60, 64, 67, 72), "G" to listOf(55, 59, 62, 67), "Am" to listOf(57, 60, 64, 69), "F" to listOf(53, 57, 60, 65)),
            practiceSongTitle = "Canto Tropical en Do",
            practiceSongBpm = 98,
            practiceNotes = listOf("Sol" to 67, "Do" to 60, "Mi" to 64, "La" to 69, "Sol" to 67, "Do" to 72),
            courses = buildInstrumentCourses("ukelele", "Ukelele", listOf(67, 60, 64, 69), listOf(60, 64, 67, 72))
        ),
        InstrumentSpec(
            id = "arpa",
            name = "Arpa",
            family = "Cuerdas pulsadas",
            timbre = InstrumentTimbre.HARP,
            tagline = "Arpegios celestiales, digitación limpia y glissandos.",
            chordsGuide = listOf("C Arpegio" to listOf(60, 64, 67, 72), "Am Arpegio" to listOf(57, 60, 64, 69), "F Arpegio" to listOf(53, 57, 60, 65)),
            practiceSongTitle = "Salmo en Cuerdas",
            practiceSongBpm = 74,
            practiceNotes = listOf("Do" to 60, "Mi" to 64, "Sol" to 67, "Do5" to 72, "Mi5" to 76, "Sol5" to 79),
            courses = buildInstrumentCourses("arpa", "Arpa", listOf(60, 64, 67, 72), listOf(60, 64, 67, 72, 76))
        ),
        InstrumentSpec(
            id = "organo",
            name = "Órgano",
            family = "Teclas clásicas",
            timbre = InstrumentTimbre.ORGAN,
            tagline = "Armonía litúrgica, registros sostenidos y coros de iglesia.",
            chordsGuide = listOf("C" to listOf(48, 52, 55, 60), "F" to listOf(53, 57, 60, 65), "G" to listOf(55, 59, 62, 67)),
            practiceSongTitle = "Coral de Domingo",
            practiceSongBpm = 76,
            practiceNotes = listOf("Do" to 60, "Mi" to 64, "Fa" to 65, "Sol" to 67, "La" to 69, "Sol" to 67, "Do" to 60),
            courses = buildInstrumentCourses("organo", "Órgano", listOf(60, 64, 67, 72), listOf(48, 55, 60, 64))
        ),
        InstrumentSpec(
            id = "percusion",
            name = "Percusión",
            family = "Percusión latina y menor",
            timbre = InstrumentTimbre.PERCUSSION,
            tagline = "Congas, cajón peruano, pandero y clave rítmica.",
            chordsGuide = listOf("Bajo Cajón" to listOf(36), "Agudo Cajón" to listOf(40), "Clave" to listOf(75), "Pandereta" to listOf(54)),
            practiceSongTitle = "Coro Pentecostal con Cajón",
            practiceSongBpm = 116,
            practiceNotes = listOf("Grave" to 36, "Clave" to 75, "Slap" to 40, "Pandereta" to 54, "Grave" to 36, "Slap" to 40),
            courses = buildInstrumentCourses("percusion", "Percusión", listOf(36, 40, 75, 54), listOf(36, 40, 36, 54))
        )
    )
}
