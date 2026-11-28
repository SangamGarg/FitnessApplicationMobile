package com.muscleplay.app.feature.workout.model

enum class ExerciseDifficulty(val label: String) {
    ALL("All"),
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced")
}

enum class ExerciseEquipment(val label: String) {
    ALL("All"),
    BODYWEIGHT("Bodyweight"),
    DUMBBELL("Dumbbell"),
    BARBELL("Barbell"),
    CABLE("Cable"),
    MACHINE("Machine")
}

data class Exercise(
    val id: String,
    val name: String,
    val primaryMuscleGroup: String,
    val secondaryMuscleGroups: List<String>,
    val difficulty: ExerciseDifficulty,
    val equipment: ExerciseEquipment,
    val movementPattern: String,
    val supportsAiTracking: Boolean,
    val description: String,
    val steps: List<String>,
    val defaultSets: Int = 3,
    val defaultTargetReps: Int = 10,
    val defaultWeightKg: Double = 0.0
)

data class SetLog(
    val setNumber: Int,
    val targetWeightKg: Double,
    val targetReps: Int,
    var actualWeightKg: Double,
    var actualReps: Int,
    var isCompleted: Boolean = false
)

data class SessionExercise(
    val exercise: Exercise,
    val sets: MutableList<SetLog>
)

data class ActiveWorkoutSession(
    val id: String,
    val routineTitle: String,
    val exercises: List<SessionExercise>,
    var currentExerciseIndex: Int = 0,
    var startTimeSeconds: Long = 0L
)

data class WorkoutSummaryData(
    val workoutTitle: String,
    val durationSeconds: Long,
    val totalVolumeKg: Double,
    val totalReps: Int,
    val completedSetsCount: Int,
    val totalSetsCount: Int,
    val exercises: List<SessionExercise>
)

val mockExercisesList: List<Exercise> = emptyList()

private var sessionCounter = 1000

fun createDefaultSession(exercise: Exercise? = null): ActiveWorkoutSession {
    sessionCounter++
    val ex = exercise ?: Exercise(
        id = "pushup",
        name = "Standard Push-ups",
        primaryMuscleGroup = "Chest",
        secondaryMuscleGroups = listOf("Triceps", "Front Delts", "Core"),
        difficulty = ExerciseDifficulty.BEGINNER,
        equipment = ExerciseEquipment.BODYWEIGHT,
        movementPattern = "Push",
        supportsAiTracking = true,
        description = "Classic upper body compound movement for developing chest, triceps, and core strength.",
        steps = listOf(
            "Place hands slightly wider than shoulder-width in high plank position.",
            "Keep body in a straight line from head to heels.",
            "Lower chest toward floor by bending elbows at a 45-degree angle.",
            "Push firmly away from floor back to starting plank position."
        ),
        defaultSets = 3,
        defaultTargetReps = 15,
        defaultWeightKg = 0.0
    )

    val sets = (1..ex.defaultSets).map { setNum ->
        SetLog(
            setNumber = setNum,
            targetWeightKg = ex.defaultWeightKg,
            targetReps = ex.defaultTargetReps,
            actualWeightKg = ex.defaultWeightKg,
            actualReps = ex.defaultTargetReps,
            isCompleted = false
        )
    }.toMutableList()

    return ActiveWorkoutSession(
        id = "session_${ex.id}_$sessionCounter",
        routineTitle = "${ex.name} Focus Session",
        exercises = listOf(SessionExercise(ex, sets)),
        currentExerciseIndex = 0,
        startTimeSeconds = 0L
    )
}
