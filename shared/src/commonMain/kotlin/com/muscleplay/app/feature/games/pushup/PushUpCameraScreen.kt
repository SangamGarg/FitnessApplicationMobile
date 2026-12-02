package com.muscleplay.app.feature.games.pushup

import androidx.compose.runtime.Composable

@Composable
expect fun PushUpCameraScreen(
    sessionId: String = "",
    onBack: () -> Unit,
    onGameCompleted: (
        reps: Int,
        durationSeconds: Int
    ) -> Unit = { _, _ -> }
)
