package com.example.data

object ChristianMusicCatalog {
    val categories: List<String> = listOf(
        "Todos",
        "Coros de Dios",
        "Coros pentecostales",
        "Alabanzas",
        "Música de adoración",
        "Himnos cristianos",
        "Música para iglesias",
        "Música para cultos",
        "Coros tradicionales",
        "Música instrumental cristiana"
    )

    val songs: List<ChristianSong> = listOf(
        ChristianSong(
            id = "santo_senor_coros",
            title = "Santo es Tu Nombre, Señor",
            category = "Coros de Dios",
            keySignature = "Do Mayor (C)",
            bpm = 84,
            rhythmPattern = "Balada 4/4 (↓  ↓↑  ↑↓↑)",
            chords = listOf("C", "G", "Am", "F"),
            lyricsLines = listOf(
                "C                 G" to "Santo es Tu nombre, oh mi Dios creador,",
                "Am                F" to "Toda la tierra proclama Tu amor.",
                "C                 G" to "Alzo mis manos en gratitud hoy,",
                "F          G      C" to "Solo a Ti, Señor, mi canto doy."
            ),
            tutorialSteps = listOf(
                "1. Inicia suavemente marcando las blancas en C y G.",
                "2. Mantén el bajo en Do mientras cambias al acorde F para darle calidez.",
                "3. En el coro sube la intensidad del rasgueo o arpegio."
            ),
            melodyNotes = listOf(60, 64, 67, 67, 65, 64, 62, 60, 64, 67, 69, 67, 64, 60)
        ),
        ChristianSong(
            id = "fuego_pentecostal",
            title = "Fuego del Cielo Hoy Desciende",
            category = "Coros pentecostales",
            keySignature = "La menor (Am)",
            bpm = 122,
            rhythmPattern = "Marcha alegre 2/4 (Bajo - Acorde)",
            chords = listOf("Am", "G", "F", "E7"),
            lyricsLines = listOf(
                "Am                G" to "Fuego del cielo hoy desciende aquí,",
                "F                 E7" to "Llena este templo con Tu poder.",
                "Am                G" to "Danzan los pueblos cantando a Ti,",
                "F          E7     Am" to "Cristo vive y reina por siempre amén."
            ),
            tutorialSteps = listOf(
                "1. Marca el pulso alegre en el tiempo 1 con el bajo y el acorde en el 2.",
                "2. Usa el acorde E7 para resolver con fuerza de regreso a Am.",
                "3. Ideal para tocar con teclado, bajo eléctrico, batería y pandero."
            ),
            melodyNotes = listOf(57, 60, 64, 64, 62, 60, 59, 57, 60, 64, 65, 64, 59, 57)
        ),
        ChristianSong(
            id = "aleluya_gloria",
            title = "Aleluya, Rey de Gloria",
            category = "Alabanzas",
            keySignature = "Sol Mayor (G)",
            bpm = 104,
            rhythmPattern = "Pop Worship 4/4 (↓ ↓↑ ↑↓↑)",
            chords = listOf("G", "D/F#", "Em7", "Cadd9"),
            lyricsLines = listOf(
                "G                 D/F#" to "Cantemos juntos al Rey de gloria,",
                "Em7               Cadd9" to "Suya es la fuerza y la victoria.",
                "G                 D/F#" to "Aleluya, aleluya al Salvador,",
                "Cadd9      D      G" to "Digno de honra y eterno loor."
            ),
            tutorialSteps = listOf(
                "1. En guitarra y piano deja sonando las notas Sol y Re arriba.",
                "2. Usa ritmo constante de corcheas con acento en los tiempos 2 y 4.",
                "3. Practica primero en modo Lento (0.65x) antes de subir a 104 BPM."
            ),
            melodyNotes = listOf(67, 69, 71, 74, 71, 69, 67, 64, 67, 69, 71, 69, 67)
        ),
        ChristianSong(
            id = "en_tu_presencia",
            title = "En Tu Presencia Descanso",
            category = "Música de adoración",
            keySignature = "Re Mayor (D)",
            bpm = 70,
            rhythmPattern = "Arpegio lento 4/4 (T-3-2-1-2-3)",
            chords = listOf("D", "A/C#", "Bm7", "G"),
            lyricsLines = listOf(
                "D                 A/C#" to "En Tu presencia encuentro paz,",
                "Bm7               G" to "Tu luz abraza mi corazón.",
                "D                 A/C#" to "No necesito nada más,",
                "G          A      D" to "Solo adorarte en oración."
            ),
            tutorialSteps = listOf(
                "1. Toca con dinámica muy suave (pianissimo) en la primera vuelta.",
                "2. Deja que el pedal de sustain del piano conecte cada acorde.",
                "3. Respeta los silencios entre frases para mantener el ambiente reverente."
            ),
            melodyNotes = listOf(62, 66, 69, 67, 66, 64, 62, 66, 69, 71, 69, 66, 62)
        ),
        ChristianSong(
            id = "subli_gracia",
            title = "Sublime Gracia (Himno Clásico)",
            category = "Himnos cristianos",
            keySignature = "Sol Mayor (G)",
            bpm = 76,
            rhythmPattern = "Vals 3/4 (1 - 2 - 3)",
            chords = listOf("G", "G7", "C", "D7"),
            lyricsLines = listOf(
                "G          G7     C       G" to "Sublime gracia del Señor,",
                "G                 D7" to "Que a un pecador salvó.",
                "G          G7     C       G" to "Fui ciego mas hoy veo yo,",
                "Em         D7     G" to "Perdido y Él me halló."
            ),
            tutorialSteps = listOf(
                "1. Cuenta siempre en compás ternario: UN-dos-tres, UN-dos-tres.",
                "2. En órgano o piano usa voces llenas en la mano derecha.",
                "3. Himno de dominio público ideal para practicar lectura melódica."
            ),
            melodyNotes = listOf(62, 67, 71, 67, 71, 69, 67, 64, 62, 62, 67, 71, 67, 71, 69, 74)
        ),
        ChristianSong(
            id = "congregados_iglesia",
            title = "Unidos Como Iglesia",
            category = "Música para iglesias",
            keySignature = "Fa Mayor (F)",
            bpm = 90,
            rhythmPattern = "Gospel suave 4/4",
            chords = listOf("F", "C/E", "Dm7", "Bb"),
            lyricsLines = listOf(
                "F                 C/E" to "Unidos hoy en un mismo sentir,",
                "Dm7               Bb" to "Tu iglesia canta con devoción.",
                "F                 C/E" to "Tu Espíritu nos guía al vivir,",
                "Bb         C      F" to "Brillando en fe y comunión."
            ),
            tutorialSteps = listOf(
                "1. Cuida el acorde Bb (Sib Mayor) con cejilla en guitarra o posición cómoda en teclado.",
                "2. Invita a las voces a entrar en armonía de 3ras en el coro.",
                "3. Mantén el tempo firme para dirigir a toda la congregación."
            ),
            melodyNotes = listOf(65, 69, 72, 70, 69, 67, 65, 69, 72, 74, 72, 69, 65)
        ),
        ChristianSong(
            id = "apertura_culto",
            title = "Entramos por Tus Atrios",
            category = "Música para cultos",
            keySignature = "Mi Mayor (E)",
            bpm = 96,
            rhythmPattern = "Congregacional 4/4",
            chords = listOf("E", "B/D#", "C#m7", "A"),
            lyricsLines = listOf(
                "E                 B/D#" to "Entramos por Tus atrios con canción,",
                "C#m7              A" to "Dando gracias por Tu fidelidad.",
                "E                 B/D#" to "Recibe hoy nuestra adoración,",
                "A          B      E" to "Rey eterno de gracia y verdad."
            ),
            tutorialSteps = listOf(
                "1. Ideal para el inicio del culto; comienza con guitarra acústica y teclado.",
                "2. Suma batería y bajo eléctrico a partir de la segunda estrofa.",
                "3. Usa el acorde Aadd9 sin cejilla para un sonido más abierto."
            ),
            melodyNotes = listOf(64, 68, 71, 71, 69, 68, 66, 64, 68, 71, 73, 71, 68, 64)
        ),
        ChristianSong(
            id = "coro_tradicional_gozo",
            title = "Yo Tengo Gozo en Mi Alma",
            category = "Coros tradicionales",
            keySignature = "Do Mayor (C)",
            bpm = 114,
            rhythmPattern = "Coro tradicional 4/4",
            chords = listOf("C", "F", "G7", "C"),
            lyricsLines = listOf(
                "C" to "Yo tengo gozo en mi alma hoy,",
                "F                 C" to "Gozo en mi alma, gozo en mi ser.",
                "C                 G7" to "Como un río de agua viva,",
                "G7                C" to "Que brota dentro de mi corazón."
            ),
            tutorialSteps = listOf(
                "1. Aprende estos 3 acordes clásicos (I - IV - V7) presentes en cientos de coros.",
                "2. Practica el paso de Do a Fa sin detener el rasgueo.",
                "3. Puedes transportarlo fácilmente a Sol (G - C - D7)."
            ),
            melodyNotes = listOf(60, 64, 67, 67, 69, 67, 64, 60, 62, 65, 64, 62, 60),
            premiumOnly = false
        ),
        ChristianSong(
            id = "meditacion_instrumental",
            title = "Ríos de Paz (Instrumental)",
            category = "Música instrumental cristiana",
            keySignature = "Re menor (Dm)",
            bpm = 68,
            rhythmPattern = "Arpegio continuo / Pad",
            chords = listOf("Dm9", "Bb", "F", "C"),
            lyricsLines = listOf(
                "Dm9               Bb" to "[Intro suave en piano, arpa o guitarra limpia]",
                "F                 C" to "[Melodía expresiva en registro medio-agudo]",
                "Dm9               Bb" to "[Sube intensidad para tiempo de oración]",
                "F          C      Dm9" to "[Resolución serena en acorde Dm9]"
            ),
            tutorialSteps = listOf(
                "1. Selecciona Piano, Arpa, Violín o Flauta para interpretar la melodía.",
                "2. Mantén el tempo lento y respira entre frases de 4 compases.",
                "3. Ideal como fondo musical para oración y lectura bíblica."
            ),
            melodyNotes = listOf(62, 65, 69, 72, 70, 69, 65, 67, 69, 65, 64, 62),
            premiumOnly = true
        )
    )
}
