package com.muscleplay.app.feature.games.pushup

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.muscleplay.app.feature.games.camera.ExerciseCameraConfigs
import com.muscleplay.app.feature.games.camera.ExerciseCameraScreen

@Composable
actual fun PushUpCameraScreen(
    sessionId: String,
    onBack: () -> Unit,
    onGameCompleted: (
        reps: Int,
        durationSeconds: Int,
    ) -> Unit,
) {
    ExerciseCameraScreen(
        detector = remember { PushUpExerciseDetector() },
        config = ExerciseCameraConfigs.PushUp,
        onBack = onBack
    )
}
