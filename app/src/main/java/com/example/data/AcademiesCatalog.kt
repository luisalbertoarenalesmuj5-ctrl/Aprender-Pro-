package com.example.data

object AcademiesCatalog {

    val singingCourses: List<CourseItem> = listOf(
        CourseItem(
            id = "canto_tecnica_base",
            title = "Técnica Vocal, Respiración y Afinación",
            academyId = "canto",
            academyName = "Academia de Canto",
            level = SkillLevel.PRINCIPIANTE,
            description = "Control diafragmático, proyección sin tensión y afinación precisa con micrófono.",
            premiumOnly = false,
            xpReward = 180,
            lessons = listOf(
                LessonItem(
                    id = "canto_l1",
                    title = "Respiración diafragmática y apoyo vocal",
                    durationMinutes = 10,
                    level = SkillLevel.PRINCIPIANTE,
                    summary = "Aprende a expandir costillas y abdomen sin elevar los hombros para sostener frases largas.",
                    theorySteps = listOf(
                        "1. Inhala por la nariz en 4 segundos expandiendo el abdomen.",
                        "2. Sostén suavemente el aire durante 4 segundos sin cerrar la garganta.",
                        "3. Exhala emitiendo una 'S' constante durante 12 segundos."
                    ),
                    practiceExercise = "Completa 3 ciclos en el entrenador de respiración y prueba tu afinación en el afinador vocal.",
                    sampleNotes = listOf(60, 62, 64, 65, 67)
                ),
                LessonItem(
                    id = "canto_l2",
                    title = "Vocalización: escalas Do-Re-Mi-Fa-Sol",
                    durationMinutes = 12,
                    level = SkillLevel.PRINCIPIANTE,
                    summary = "Calienta tus cuerdas vocales con sílabas suaves (Ma-Me-Mi-Mo-Mu) sobre el piano.",
                    theorySteps = listOf(
                        "1. Escucha la nota de referencia antes de emitir la voz.",
                        "2. Mantén la mandíbula relajada y el velo del paladar elevado.",
                        "3. Verifica en el medidor de afinación que la aguja quede dentro de ±15 cents."
                    ),
                    practiceExercise = "Canta la escala Do4–Sol4 intentando mantener cada nota centrada.",
                    sampleNotes = listOf(60, 62, 64, 65, 67, 65, 64, 62, 60)
                )
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "canto_q1",
                    prompt = "¿Qué músculos deben trabajar principalmente en la respiración para cantar?",
                    options = listOf(
                        "El diafragma y la expansión costal baja",
                        "Los hombros y el cuello tensos",
                        "Únicamente los labios",
                        "No hace falta controlar el aire"
                    ),
                    correctIndex = 0,
                    explanation = "El apoyo diafragmático evita la fatiga laríngea y da estabilidad a la afinación."
                )
            )
        ),
        CourseItem(
            id = "canto_cristiano_pro",
            title = "Canto Profesional y Canto Cristiano",
            academyId = "canto",
            academyName = "Academia de Canto",
            level = SkillLevel.AVANZADO,
            description = "Voz mixta, vibrato natural, dinámicas de adoración y armonías corales.",
            premiumOnly = true,
            xpReward = 260,
            lessons = listOf(
                LessonItem(
                    id = "canto_l3",
                    title = "Transición a voz mixta y agudos sin esfuerzo",
                    durationMinutes = 16,
                    level = SkillLevel.INTERMEDIO,
                    summary = "Conecta tu registro de pecho con el de cabeza sin quiebres bruscos.",
                    theorySteps = listOf(
                        "1. Practica sirenas suaves con 'Ng' desde notas graves hasta agudas.",
                        "2. Reduce el volumen al subir de tono manteniendo el apoyo constante.",
                        "3. Aplica la técnica en coros de adoración de amplio rango."
                    ),
                    practiceExercise = "Repite el arpegio Do4 – Mi4 – Sol4 – Do5 con vocal 'Ne'.",
                    sampleNotes = listOf(60, 64, 67, 72, 67, 64, 60),
                    premiumOnly = true
                )
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "canto_q2",
                    prompt = "¿Qué caracteriza a la voz mixta en el canto moderno?",
                    options = listOf(
                        "Un puente equilibrado entre resonancia de pecho y cabeza",
                        "Gritar con fuerza desde la garganta",
                        "Cantar exclusivamente en susurro",
                        "Evitar las notas agudas"
                    ),
                    correctIndex = 0,
                    explanation = "La voz mixta combina cuerpo y ligereza para alcanzar agudos con potencia saludable."
                )
            )
        )
    )

    val musicSchoolCourses: List<CourseItem> = listOf(
        CourseItem(
            id = "escuela_solfeo",
            title = "Lectura Musical, Pentagrama y Solfeo",
            academyId = "escuela_musica",
            academyName = "Escuela de Música",
            level = SkillLevel.PRINCIPIANTE,
            description = "Lee partituras en clave de Sol y Fa, figuras rítmicas y compases.",
            premiumOnly = false,
            xpReward = 170,
            lessons = listOf(
                LessonItem(
                    id = "escuela_l1",
                    title = "Clave de Sol, líneas y espacios",
                    durationMinutes = 10,
                    level = SkillLevel.PRINCIPIANTE,
                    summary = "Memoriza Mi-Sol-Si-Re-Fa en líneas y Fa-La-Do-Mi en espacios.",
                    theorySteps = listOf(
                        "1. El pentagrama tiene 5 líneas y 4 espacios contados de abajo hacia arriba.",
                        "2. La clave de Sol fija la nota Sol en la 2da línea.",
                        "3. La redonda vale 4 tiempos, la blanca 2 y la negra 1."
                    ),
                    practiceExercise = "Identifica y reproduce las notas Sol4, Si4, Re5.",
                    sampleNotes = listOf(67, 71, 74)
                )
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "esc_q1",
                    prompt = "¿En qué línea del pentagrama nace la Clave de Sol?",
                    options = listOf("Segunda línea", "Quinta línea", "Primera línea", "Cuarto espacio"),
                    correctIndex = 0,
                    explanation = "La espiral de la Clave de Sol rodea la 2da línea indicando la nota Sol4."
                )
            )
        ),
        CourseItem(
            id = "escuela_armonia",
            title = "Armonía Moderna, Intervalos y Entrenamiento Auditivo",
            academyId = "escuela_musica",
            academyName = "Escuela de Música",
            level = SkillLevel.INTERMEDIO,
            description = "Reconoce intervalos de oído, escalas modales y progresiones II-V-I.",
            premiumOnly = true,
            xpReward = 250,
            lessons = listOf(
                LessonItem(
                    id = "escuela_l2",
                    title = "Grados armónicos y círculos mayores",
                    durationMinutes = 15,
                    level = SkillLevel.INTERMEDIO,
                    summary = "Comprende tónica (I), subdominante (IV) y dominante (V) para transportar canciones.",
                    theorySteps = listOf(
                        "1. En Do Mayor: I=C, IV=F, V=G, vi=Am.",
                        "2. Transporta la misma progresión I-V-vi-IV a Sol Mayor: G-D-Em-C.",
                        "3. Entrena el oído comparando intervalos de 3ra mayor y 5ta justa."
                    ),
                    practiceExercise = "Escucha la cadencia C → F → G → C y reprodúcela.",
                    sampleNotes = listOf(60, 65, 67, 72),
                    premiumOnly = true
                )
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "esc_q2",
                    prompt = "En la tonalidad de Sol Mayor, ¿cuáles son los acordes I - IV - V?",
                    options = listOf("G - C - D", "C - F - G", "D - G - A", "Am - Dm - E"),
                    correctIndex = 0,
                    explanation = "Contando desde Sol (I): La(ii), Si(iii), Do(IV), Re(V)."
                )
            )
        )
    )

    private fun makeAcademyCourse(
        academyId: String,
        academyName: String,
        courseTitle: String,
        description: String,
        lesson1Title: String,
        lesson1Summary: String,
        steps1: List<String>,
        exercise1: String,
        lesson2Title: String,
        lesson2Summary: String,
        steps2: List<String>,
        quizPrompt: String,
        quizOptions: List<String>,
        correctIdx: Int,
        explanation: String,
        premiumAdvanced: Boolean = true
    ): List<CourseItem> = listOf(
        CourseItem(
            id = "${academyId}_fundamentos",
            title = courseTitle,
            academyId = academyId,
            academyName = academyName,
            level = SkillLevel.PRINCIPIANTE,
            description = description,
            premiumOnly = false,
            xpReward = 160,
            lessons = listOf(
                LessonItem(
                    id = "${academyId}_l1",
                    title = lesson1Title,
                    durationMinutes = 12,
                    level = SkillLevel.PRINCIPIANTE,
                    summary = lesson1Summary,
                    theorySteps = steps1,
                    practiceExercise = exercise1,
                    premiumOnly = false
                ),
                LessonItem(
                    id = "${academyId}_l2",
                    title = lesson2Title,
                    durationMinutes = 18,
                    level = SkillLevel.INTERMEDIO,
                    summary = lesson2Summary,
                    theorySteps = steps2,
                    practiceExercise = "Completa la evaluación interactiva al final de esta clase.",
                    premiumOnly = premiumAdvanced
                )
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "${academyId}_q1",
                    prompt = quizPrompt,
                    options = quizOptions,
                    correctIndex = correctIdx,
                    explanation = explanation
                )
            )
        )
    )

    val allAcademies: List<AcademySpec> = listOf(
        AcademySpec(
            id = "matematicas",
            name = "Matemáticas",
            subtitle = "Álgebra, cálculo, geometría y lógica aplicada.",
            iconKey = "calculate",
            accentHex = 0xFF2979FF,
            courses = makeAcademyCourse(
                academyId = "matematicas",
                academyName = "Matemáticas",
                courseTitle = "Matemáticas Prácticas y Álgebra",
                description = "Domina fracciones, ecuaciones lineales, porcentajes y pensamiento lógico.",
                lesson1Title = "Ecuaciones de primer grado y proporciones",
                lesson1Summary = "Resuelve incógnitas paso a paso despejando variables con precisión.",
                steps1 = listOf(
                    "1. Identifica términos con variable y términos independientes.",
                    "2. Aplica la operación inversa a ambos lados de la igualdad.",
                    "3. Comprueba sustituyendo el resultado en la ecuación original."
                ),
                exercise1 = "Resuelve mentalmente: si 3x + 6 = 21, entonces x = 5.",
                lesson2Title = "Funciones cuadráticas y geometría analítica",
                lesson2Summary = "Grafica parábolas, calcula pendientes y resuelve problemas reales.",
                steps2 = listOf(
                    "1. Pendiente m = (y2 - y1) / (x2 - x1).",
                    "2. Fórmula general: x = (-b ± √(b² - 4ac)) / 2a.",
                    "3. Discriminante positivo indica dos raíces reales."
                ),
                quizPrompt = "Si 4x - 8 = 12, ¿cuál es el valor de x?",
                quizOptions = listOf("5", "3", "4", "8"),
                correctIdx = 0,
                explanation = "4x = 12 + 8 = 20, por lo tanto x = 20 / 4 = 5."
            )
        ),
        AcademySpec(
            id = "idiomas",
            name = "Inglés y Otros Idiomas",
            subtitle = "Inglés conversacional, pronunciación, portugués y francés.",
            iconKey = "translate",
            accentHex = 0xFF8B5CF6,
            courses = makeAcademyCourse(
                academyId = "idiomas",
                academyName = "Inglés y Otros Idiomas",
                courseTitle = "Inglés Conversacional desde Cero",
                description = "Vocabulario esencial, tiempos verbales y fluidez auditiva.",
                lesson1Title = "Presente simple, saludos y conectores diarios",
                lesson1Summary = "Construye oraciones reales para presentarte y conversar con confianza.",
                steps1 = listOf(
                    "1. Estructura afirmativa: Sujeto + Verbo + Complemento.",
                    "2. En tercera persona (he/she/it) añade -s al verbo.",
                    "3. Usa 'Do/Does' para preguntas claras."
                ),
                exercise1 = "Practica en voz alta con el Profesor IA un diálogo de presentación.",
                lesson2Title = "Tiempos pasados, futuros y phrasal verbs",
                lesson2Summary = "Expresa planes, experiencias y conversaciones laborales en inglés.",
                steps2 = listOf(
                    "1. Futuro con 'going to' para planes decididos y 'will' para decisiones espontáneas.",
                    "2. Present Perfect: have/has + participio para experiencias.",
                    "3. Phrasal verbs clave: look up, figure out, carry on."
                ),
                quizPrompt = "¿Cuál es la forma correcta en presente simple para 'She'?",
                quizOptions = listOf("She plays the piano every day.", "She play the piano every day.", "She playing the piano.", "She to play piano."),
                correctIdx = 0,
                explanation = "En presente simple, la tercera persona del singular añade -s al verbo ('plays')."
            )
        ),
        AcademySpec(
            id = "informatica",
            name = "Informática",
            subtitle = "Sistemas operativos, ofimática, redes y ciberseguridad.",
            iconKey = "computer",
            accentHex = 0xFF00E5FF,
            courses = makeAcademyCourse(
                academyId = "informatica",
                academyName = "Informática",
                courseTitle = "Fundamentos de Informática y Productividad",
                description = "Domina arquitectura de PC, hojas de cálculo, nube y seguridad digital.",
                lesson1Title = "Hardware, software y redes modernas",
                lesson1Summary = "Comprende CPU, RAM, almacenamiento SSD, IP y DNS de forma clara.",
                steps1 = listOf(
                    "1. La RAM guarda datos activos temporales; el SSD almacena archivos permanentes.",
                    "2. El protocolo DNS traduce nombres de dominio en direcciones IP.",
                    "3. Usa autenticación multifactor (2FA) en todas tus cuentas."
                ),
                exercise1 = "Revisa tu flujo de copias de seguridad en la nube.",
                lesson2Title = "Excel profesional y automatización de datos",
                lesson2Summary = "Tablas dinámicas, BUSCARV/XLOOKUP y validación de datos.",
                steps2 = listOf(
                    "1. Usa =SI(condición; verdadero; falso) para decisiones automáticas.",
                    "2. Normaliza fechas y monedas antes de crear tablas dinámicas.",
                    "3. Protege fórmulas clave contra edición accidental."
                ),
                quizPrompt = "¿Qué componente almacena temporalmente los programas que estás ejecutando ahora?",
                quizOptions = listOf("Memoria RAM", "Fuente de poder", "Tarjeta de red", "Monitor"),
                correctIdx = 0,
                explanation = "La memoria RAM es la memoria volátil de alta velocidad para procesos activos."
            )
        ),
        AcademySpec(
            id = "programacion",
            name = "Programación",
            subtitle = "Kotlin, Python, Web, algoritmos y arquitectura limpia.",
            iconKey = "code",
            accentHex = 0xFF2979FF,
            courses = makeAcademyCourse(
                academyId = "programacion",
                academyName = "Programación",
                courseTitle = "Programación Moderna con Kotlin y Python",
                description = "Variables, funciones, estructuras de datos y programación orientada a objetos.",
                lesson1Title = "Lógica, tipos de datos y control de flujo",
                lesson1Summary = "Aprende a pensar como desarrollador resolviendo problemas reales.",
                steps1 = listOf(
                    "1. Prefiere valores inmutables (val) sobre mutables (var) siempre que sea posible.",
                    "2. Divide tareas grandes en funciones pequeñas con un propósito único.",
                    "3. Usa listas, mapas y bucles for/map/filter para transformar datos."
                ),
                exercise1 = "Pide al Profesor IA un reto de código Kotlin y resuélvelo paso a paso.",
                lesson2Title = "Clases, asincronía con corrutinas y APIs",
                lesson2Summary = "Diseña aplicaciones escalables separando datos, lógica e interfaz.",
                steps2 = listOf(
                    "1. Modela datos con data classes y estados con sealed interfaces.",
                    "2. Ejecuta tareas de red o disco en dispatchers IO sin bloquear la UI.",
                    "3. Maneja errores explícitamente con Result<T>."
                ),
                quizPrompt = "En Kotlin, ¿qué palabra clave declara una referencia inmutable?",
                quizOptions = listOf("val", "var", "mutable", "let"),
                correctIdx = 0,
                explanation = "'val' crea una referencia de solo lectura, promoviendo código seguro y predecible."
            )
        ),
        AcademySpec(
            id = "inteligencia_artificial",
            name = "Inteligencia Artificial",
            subtitle = "Prompts avanzados, LLM, visión y automatización con IA.",
            iconKey = "psychology",
            accentHex = 0xFF8B5CF6,
            courses = makeAcademyCourse(
                academyId = "inteligencia_artificial",
                academyName = "Inteligencia Artificial",
                courseTitle = "IA Aplicada y Prompt Engineering",
                description = "Cómo funcionan los modelos generativos y cómo diseñar prompts profesionales.",
                lesson1Title = "Arquitectura de Prompts y Contexto",
                lesson1Summary = "Aprende el marco Rol + Contexto + Tarea + Formato para obtener resultados exactos.",
                steps1 = listOf(
                    "1. Asigna un rol experto claro al modelo (ej. profesor de armonía).",
                    "2. Proporciona restricciones de nivel, idioma y formato de salida.",
                    "3. Itera pidiendo ejemplos concretos y verificación de errores."
                ),
                exercise1 = "Aplica este marco ahora mismo en la pantalla Profesor IA.",
                lesson2Title = "Machine Learning, Embeddings y Agentes",
                lesson2Summary = "Comprende vectores semánticos, RAG y evaluación de modelos.",
                steps2 = listOf(
                    "1. Los embeddings convierten texto o audio en vectores numéricos comparables.",
                    "2. RAG conecta el modelo con tu propia base de conocimiento actualizada.",
                    "3. Evalúa siempre latencia, costo por token y precisión factual."
                ),
                quizPrompt = "¿Qué mejora más la precisión de un modelo LLM en una tarea especializada?",
                quizOptions = listOf(
                    "Dar contexto claro, ejemplos y formato de salida específico",
                    "Escribir una sola palabra ambigua",
                    "Repetir la misma pregunta sin detalles",
                    "Evitar definir restricciones"
                ),
                correctIdx = 0,
                explanation = "El contexto estructurado y los ejemplos (few-shot) reducen ambigüedades y alucinaciones."
            )
        ),
        AcademySpec(
            id = "diseno_grafico",
            name = "Diseño Gráfico",
            subtitle = "Identidad visual, tipografía, color y composición.",
            iconKey = "palette",
            accentHex = 0xFFEC4899,
            courses = makeAcademyCourse(
                academyId = "diseno_grafico",
                academyName = "Diseño Gráfico",
                courseTitle = "Diseño Visual, Color y Branding",
                description = "Crea piezas visuales profesionales con jerarquía, contraste y equilibrio.",
                lesson1Title = "Teoría del color y jerarquía tipográfica",
                lesson1Summary = "Combina paletas 60-30-10 y empareja fuentes display con cuerpo legible.",
                steps1 = listOf(
                    "1. Usa 60% color dominante, 30% secundario y 10% acento vibrante.",
                    "2. Mantén al menos 4.5:1 de contraste entre texto y fondo.",
                    "3. El espacio negativo da elegancia y legibilidad al diseño."
                ),
                exercise1 = "Analiza la paleta negro-violeta-azul eléctrico de Aprende Pro+.",
                lesson2Title = "Sistemas de diseño y exportación profesional",
                lesson2Summary = "Grillas modulares de 8px, vectores SVG y preparación para redes.",
                steps2 = listOf(
                    "1. Alinea todos los bloques a una retícula consistente.",
                    "2. Exporta logotipos en formato vectorial escalable.",
                    "3. Mantén consistencia de márgenes y radios de esquina."
                ),
                quizPrompt = "¿Qué representa la regla 60-30-10 en diseño?",
                quizOptions = listOf(
                    "Proporción de color dominante, secundario y acento",
                    "Resolución mínima de pantalla",
                    "Cantidad de fuentes diferentes por página",
                    "Peso máximo de un archivo"
                ),
                correctIdx = 0,
                explanation = "La regla 60-30-10 equilibra el peso visual evitando saturar la composición."
            )
        ),
        AcademySpec(
            id = "edicion_videos",
            name = "Edición de Videos",
            subtitle = "Narrativa audiovisual, ritmo, colorimetría y audio.",
            iconKey = "movie",
            accentHex = 0xFF3B82F6,
            courses = makeAcademyCourse(
                academyId = "edicion_videos",
                academyName = "Edición de Videos",
                courseTitle = "Montaje Audiovisual y Ritmo Cinematográfico",
                description = "Cortes invisibles, sincronización musical, títulos y corrección de color.",
                lesson1Title = "Cortes en movimiento, J-Cuts y L-Cuts",
                lesson1Summary = "Haz que tus videos fluyan manteniendo la atención del espectador.",
                steps1 = listOf(
                    "1. J-Cut: el audio de la siguiente escena entra antes que la imagen.",
                    "2. Corta sobre el movimiento para lograr transiciones naturales.",
                    "3. Nivela la voz entre -6 dB y -12 dB sobre la música de fondo (-24 dB)."
                ),
                exercise1 = "Graba un clip de 15 segundos y aplica un J-Cut mental en el cambio de plano.",
                lesson2Title = "Color grading, keyframes y exportación",
                lesson2Summary = "Balance de blancos, curvas LUT y codecs H.264/H.265.",
                steps2 = listOf(
                    "1. Corrige exposición y balance de blancos antes de aplicar un estilo LUT.",
                    "2. Anima zooms suaves con curvas bezier (ease-in-out).",
                    "3. Exporta a 1080p/4K con bitrate adecuado a la plataforma."
                ),
                quizPrompt = "¿Qué es un J-Cut en edición de video?",
                quizOptions = listOf(
                    "Cuando el audio de la siguiente escena comienza antes del corte visual",
                    "Un filtro blanco y negro",
                    "Acelerar el video al doble",
                    "Eliminar toda la música"
                ),
                correctIdx = 0,
                explanation = "El J-Cut suaviza las transiciones conectando auditivamente dos planos."
            )
        ),
        AcademySpec(
            id = "fotografia",
            name = "Fotografía",
            subtitle = "Triángulo de exposición, luz natural, retrato y composición.",
            iconKey = "camera",
            accentHex = 0xFF06B6D4,
            courses = makeAcademyCourse(
                academyId = "fotografia",
                academyName = "Fotografía",
                courseTitle = "Fotografía Profesional en Modo Manual",
                description = "Domina ISO, apertura f/ y velocidad de obturación en cualquier luz.",
                lesson1Title = "El triángulo de exposición y regla de tercios",
                lesson1Summary = "Controla profundidad de campo y congela movimiento con precisión.",
                steps1 = listOf(
                    "1. Apertura (f/1.8 - f/16): controla luz y desenfoque de fondo (bokeh).",
                    "2. Velocidad (1/250s): congela acción; velocidades lentas capturan estelas.",
                    "3. ISO: mantenlo lo más bajo posible para evitar ruido digital."
                ),
                exercise1 = "Encuadra un objeto ubicándolo en una intersección de los tercios.",
                lesson2Title = "Iluminación de estudio y revelado RAW",
                lesson2Summary = "Luz principal, relleno, contraluz y ajuste de rango dinámico.",
                steps2 = listOf(
                    "1. Dispara en RAW para recuperar luces altas y sombras sin perder detalle.",
                    "2. Usa luz suave lateral (45°) para dar volumen al rostro.",
                    "3. Separa al sujeto del fondo con una luz de recorte."
                ),
                quizPrompt = "¿Qué parámetro produce mayor desenfoque de fondo (bokeh) en un retrato?",
                quizOptions = listOf("Una apertura amplia como f/1.8", "Un ISO muy alto", "Cerrar el diafragma a f/22", "Usar flash directo"),
                correctIdx = 0,
                explanation = "Los números f pequeños indican aberturas grandes y menor profundidad de campo."
            )
        ),
        AcademySpec(
            id = "tecnologia",
            name = "Tecnología",
            subtitle = "Electrónica, IoT, audio digital y tendencias emergentes.",
            iconKey = "memory",
            accentHex = 0xFF6366F1,
            courses = makeAcademyCourse(
                academyId = "tecnologia",
                academyName = "Tecnología",
                courseTitle = "Innovación Tecnológica y Audio Digital",
                description = "Desde protocolo MIDI y muestreo de sonido hasta computación en la nube.",
                lesson1Title = "Audio digital, frecuencia de muestreo y MIDI",
                lesson1Summary = "Entiende cómo el sonido analógico se transforma en datos musicales.",
                steps1 = listOf(
                    "1. 44.1 kHz o 48 kHz son frecuencias de muestreo estándar para audio limpio.",
                    "2. MIDI no transmite audio, sino mensajes de nota, velocidad y duración.",
                    "3. La latencia baja (<10ms) es clave para grabar instrumentos en tiempo real."
                ),
                exercise1 = "Prueba el secuenciador y el detector MIDI en el Estudio Musical.",
                lesson2Title = "IoT, sensores inteligentes y computación móvil",
                lesson2Summary = "Cómo interactúan microcontroladores, Bluetooth LE y la nube.",
                steps2 = listOf(
                    "1. Los sensores convierten magnitudes físicas en señales eléctricas.",
                    "2. BLE optimiza energía para dispositivos portátiles.",
                    "3. Las APIs REST/gRPC sincronizan telemetría segura."
                ),
                quizPrompt = "¿Qué información transmite el protocolo MIDI?",
                quizOptions = listOf(
                    "Eventos de control musical como nota, intensidad y tempo",
                    "Archivos de video 4K",
                    "Corriente eléctrica de alto voltaje",
                    "Únicamente letras de canciones"
                ),
                correctIdx = 0,
                explanation = "MIDI envía instrucciones ligeras que permiten disparar cualquier instrumento virtual."
            )
        ),
        AcademySpec(
            id = "ciencias",
            name = "Ciencias",
            subtitle = "Física acústica, biología, química y método científico.",
            iconKey = "science",
            accentHex = 0xFF10B981,
            courses = makeAcademyCourse(
                academyId = "ciencias",
                academyName = "Ciencias",
                courseTitle = "Ciencias Naturales y Física del Sonido",
                description = "Descubre las leyes de la naturaleza, ondas sonoras y biología humana.",
                lesson1Title = "Física de las ondas sonoras y resonancia",
                lesson1Summary = "Por qué un La4 vibra a 440 Hz y cómo funcionan los armónicos.",
                steps1 = listOf(
                    "1. La frecuencia (Hz) determina la altura de la nota musical.",
                    "2. La amplitud determina el volumen en decibeles (dB).",
                    "3. Los armónicos superiores definen el timbre único de cada instrumento."
                ),
                exercise1 = "Observa la frecuencia exacta en Hz al usar el afinador vocal.",
                lesson2Title = "Método científico y energía sostenible",
                lesson2Summary = "Hipótesis verificables, experimentación y física moderna.",
                steps2 = listOf(
                    "1. Observación → Hipótesis → Experimento → Análisis → Conclusión.",
                    "2. La energía se transforma y conserva en sistemas cerrados.",
                    "3. Controla una sola variable a la vez para experimentos válidos."
                ),
                quizPrompt = "¿Qué magnitud física determina si una nota suena grave o aguda?",
                quizOptions = listOf("La frecuencia medida en Hertz (Hz)", "El color del instrumento", "La duración del silencio", "La temperatura ambiente"),
                correctIdx = 0,
                explanation = "A mayor frecuencia de vibración por segundo (Hz), más agudo es el sonido."
            )
        ),
        AcademySpec(
            id = "historia",
            name = "Historia",
            subtitle = "Historia universal, historia de la música y civilizaciones.",
            iconKey = "history",
            accentHex = 0xFFF59E0B,
            courses = makeAcademyCourse(
                academyId = "historia",
                academyName = "Historia",
                courseTitle = "Historia Universal y Evolución Cultural",
                description = "Recorre las grandes etapas de la humanidad, arte, ciencia y música.",
                lesson1Title = "De la antigüedad al Renacimiento",
                lesson1Summary = "El nacimiento de la escritura, la imprenta y la polifonía musical.",
                steps1 = listOf(
                    "1. Guido de Arezzo creó la notación musical moderna (Do-Re-Mi-Fa-Sol-La).",
                    "2. La imprenta de Gutenberg multiplicó el acceso al conocimiento en el siglo XV.",
                    "3. El Renacimiento unió ciencia, arquitectura y arte."
                ),
                exercise1 = "Relaciona la evolución del pentagrama con tus clases de Escuela de Música.",
                lesson2Title = "Edad Contemporánea y revolución digital",
                lesson2Summary = "Industrialización, telecomunicaciones y la era del conocimiento.",
                steps2 = listOf(
                    "1. Las revoluciones tecnológicas transformaron el trabajo y la educación.",
                    "2. El siglo XX dio origen a la radio, la grabación multipista y la informática.",
                    "3. Hoy cualquier estudiante puede aprender desde cualquier lugar."
                ),
                quizPrompt = "¿Quién sentó las bases del solfeo y las líneas del pentagrama?",
                quizOptions = listOf("Guido de Arezzo", "Isaac Newton", "Marco Polo", "Galileo Galilei"),
                correctIdx = 0,
                explanation = "El monje italiano Guido de Arezzo sistematizó las sílabas musicales y el tetragrama."
            )
        ),
        AcademySpec(
            id = "emprendimiento",
            name = "Emprendimiento",
            subtitle = "Modelos de negocio, liderazgo, ventas y proyectos propios.",
            iconKey = "rocket",
            accentHex = 0xFF8B5CF6,
            courses = makeAcademyCourse(
                academyId = "emprendimiento",
                academyName = "Emprendimiento",
                courseTitle = "Emprendimiento y Creación de Proyectos",
                description = "Valida ideas, diseña propuestas de valor y lidera equipos con propósito.",
                lesson1Title = "Propuesta de valor y validación rápida (MVP)",
                lesson1Summary = "Resuelve un problema real antes de invertir grandes recursos.",
                steps1 = listOf(
                    "1. Identifica un dolor concreto de tu cliente o comunidad.",
                    "2. Crea un Producto Mínimo Viable (MVP) para probar demanda real.",
                    "3. Escucha el feedback y ajusta tu solución semanalmente."
                ),
                exercise1 = "Redacta en 2 líneas la propuesta de valor de tu propio proyecto.",
                lesson2Title = "Estrategia de crecimiento y liderazgo ético",
                lesson2Summary = "Canales de adquisición, retención y alianzas clave.",
                steps2 = listOf(
                    "1. Mide el costo de adquisición frente al valor del cliente.",
                    "2. Construye reputación cumpliendo cada promesa de calidad.",
                    "3. Delega con claridad y objetivos medibles."
                ),
                quizPrompt = "¿Qué objetivo tiene lanzar un Producto Mínimo Viable (MVP)?",
                quizOptions = listOf(
                    "Validar una idea con usuarios reales de forma rápida y económica",
                    "Evitar hablar con clientes",
                    "Gastar todo el presupuesto antes de probar",
                    "Copiar sin cambios a la competencia"
                ),
                correctIdx = 0,
                explanation = "Un MVP permite aprender del mercado real con el menor riesgo posible."
            )
        ),
        AcademySpec(
            id = "finanzas",
            name = "Educación Financiera",
            subtitle = "Presupuesto, ahorro inteligente, inversión y libertad financiera.",
            iconKey = "savings",
            accentHex = 0xFF10B981,
            courses = makeAcademyCourse(
                academyId = "finanzas",
                academyName = "Educación Financiera",
                courseTitle = "Finanzas Personales e Inversión Inteligente",
                description = "Organiza tus ingresos, elimina deudas y construye patrimonio a largo plazo.",
                lesson1Title = "Presupuesto 50/30/20 y fondo de emergencia",
                lesson1Summary = "Toma el control de cada ingreso con hábitos financieros claros.",
                steps1 = listOf(
                    "1. Destina ~50% a necesidades básicas, 30% a metas/estilo y 20% a ahorro e inversión.",
                    "2. Construye primero un fondo de emergencia de 3 a 6 meses.",
                    "3. Evita deudas de consumo con intereses altos."
                ),
                exercise1 = "Calcula cuánto representa el 20% de ahorro sobre tu meta mensual.",
                lesson2Title = "Interés compuesto y diversificación",
                lesson2Summary = "Haz que el tiempo trabaje a favor de tus ahorros.",
                steps2 = listOf(
                    "1. El interés compuesto reinvierte rendimientos generando crecimiento exponencial.",
                    "2. Diversifica entre renta fija y activos productivos según tu horizonte.",
                    "3. Nunca inviertas en algo que no entiendes."
                ),
                quizPrompt = "¿Cuál es el primer paso recomendado antes de invertir en activos de riesgo?",
                quizOptions = listOf(
                    "Contar con un presupuesto y fondo de emergencia",
                    "Pedir un préstamo con intereses altos",
                    "Poner todo el dinero en un solo activo desconocido",
                    "Ignorar los gastos mensuales"
                ),
                correctIdx = 0,
                explanation = "El fondo de emergencia protege tus inversiones evitando vender en un mal momento."
            )
        ),
        AcademySpec(
            id = "escritura",
            name = "Escritura y Lectura",
            subtitle = "Redacción clara, lectura rápida, oratoria y composición de letras.",
            iconKey = "edit",
            accentHex = 0xFF2979FF,
            courses = makeAcademyCourse(
                academyId = "escritura",
                academyName = "Escritura y Lectura",
                courseTitle = "Lectura Comprensiva y Escritura Creativa",
                description = "Mejora tu ortografía, estructura narrativa y composición de canciones o ensayos.",
                lesson1Title = "Claridad, ritmo al escribir y lectura activa",
                lesson1Summary = "Comunica ideas poderosas con frases precisas y vocabulario rico.",
                steps1 = listOf(
                    "1. Una idea principal por párrafo; evita oraciones excesivamente largas.",
                    "2. Lee en voz alta lo que escribes para detectar tropiezos de ritmo.",
                    "3. En composición de letras, conecta métrica poética con acentos musicales."
                ),
                exercise1 = "Escribe una estrofa de 4 versos con rima asonante o consonante.",
                lesson2Title = "Narrativa, persuasión y edición de textos",
                lesson2Summary = "Cómo atrapar al lector desde la primera frase y pulir borradores.",
                steps2 = listOf(
                    "1. Estructura clásica: gancho inicial, desarrollo, clímax y cierre memorable.",
                    "2. Elimina palabras de relleno y verbos débiles.",
                    "3. Revisa puntuación y coherencia antes de publicar."
                ),
                quizPrompt = "¿Qué práctica ayuda de inmediato a mejorar el ritmo y naturalidad de un texto?",
                quizOptions = listOf(
                    "Leerlo en voz alta durante la revisión",
                    "Agregar palabras innecesariamente complejas",
                    "Eliminar los signos de puntuación",
                    "No releer nunca el borrador"
                ),
                correctIdx = 0,
                explanation = "Leer en voz alta revela pausas forzadas, repeticiones y problemas de cadencia."
            )
        )
    )

    val allCourses: List<CourseItem> by lazy {
        InstrumentCatalog.allInstruments.flatMap { it.courses } +
            singingCourses +
            musicSchoolCourses +
            allAcademies.flatMap { it.courses }
    }

    val dailyChallenges: List<DailyChallengeSpec> = listOf(
        DailyChallengeSpec(
            id = "reto_instrumento_5min",
            title = "Practica 5 notas en tu instrumento",
            description = "Entra a Instrumentos y reproduce una melodía o acorde.",
            xpReward = 60,
            targetRoute = "instruments"
        ),
        DailyChallengeSpec(
            id = "reto_alabanza",
            title = "Ensaya un coro cristiano",
            description = "Abre Música Cristiana y reproduce una alabanza con acordes.",
            xpReward = 70,
            targetRoute = "christian_music"
        ),
        DailyChallengeSpec(
            id = "reto_afinacion",
            title = "Calibra tu voz o metrónomo",
            description = "Practica afinación en Canto o crea un ritmo en Estudio Musical.",
            xpReward = 80,
            targetRoute = "singing"
        ),
        DailyChallengeSpec(
            id = "reto_academia",
            title = "Completa una lección de Academia",
            description = "Avanza en Matemáticas, Idiomas, Programación o IA.",
            xpReward = 90,
            targetRoute = "academies"
        )
    )
}
