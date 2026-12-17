package com.example.data

enum class SkillLevel(val label: String) {
    PRINCIPIANTE("Principiante"),
    INTERMEDIO("Intermedio"),
    AVANZADO("Avanzado")
}

enum class InstrumentTimbre {
    PIANO,
    ACOUSTIC_GUITAR,
    ELECTRIC_GUITAR,
    ELECTRIC_BASS,
    DRUMS,
    VIOLIN,
    SAXOPHONE,
    FLUTE,
    TRUMPET,
    ACCORDION,
    KEYBOARD,
    UKULELE,
    HARP,
    ORGAN,
    PERCUSSION
}

data class QuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class LessonItem(
    val id: String,
    val title: String,
    val durationMinutes: Int,
    val level: SkillLevel,
    val summary: String,
    val theorySteps: List<String>,
    val practiceExercise: String,
    val sampleNotes: List<Int> = listOf(60, 64, 67, 72), // MIDI note numbers
    val premiumOnly: Boolean = false
)

data class CourseItem(
    val id: String,
    val title: String,
    val academyId: String,
    val academyName: String,
    val level: SkillLevel,
    val description: String,
    val premiumOnly: Boolean,
    val xpReward: Int,
    val lessons: List<LessonItem>,
    val quiz: List<QuizQuestion>
)

data class InstrumentSpec(
    val id: String,
    val name: String,
    val family: String,
    val timbre: InstrumentTimbre,
    val tagline: String,
    val chordsGuide: List<Pair<String, List<Int>>>, // Chord name -> MIDI notes
    val practiceSongTitle: String,
    val practiceSongBpm: Int,
    val practiceNotes: List<Pair<String, Int>>, // Label -> MIDI note
    val courses: List<CourseItem>
)

data class ChristianSong(
    val id: String,
    val title: String,
    val category: String,
    val keySignature: String,
    val bpm: Int,
    val rhythmPattern: String,
    val chords: List<String>,
    val lyricsLines: List<Pair<String, String>>, // Chord line + Lyric line
    val tutorialSteps: List<String>,
    val melodyNotes: List<Int>,
    val premiumOnly: Boolean = false
)

data class AcademySpec(
    val id: String,
    val name: String,
    val subtitle: String,
    val iconKey: String,
    val accentHex: Long,
    val courses: List<CourseItem>
)

data class DailyChallengeSpec(
    val id: String,
    val title: String,
    val description: String,
    val xpReward: Int,
    val targetRoute: String
)
