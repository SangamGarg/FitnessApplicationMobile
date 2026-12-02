package com.muscleplay.app.feature.games.squat

import androidx.compose.runtime.Composable

@Composable
expect fun SquatCameraScreen(
    sessionId: String = "",
    onBack: () -> Unit,
    onGameCompleted: (
        reps: Int,
        durationSeconds: Int
    ) -> Unit = { _, _ -> }
)
