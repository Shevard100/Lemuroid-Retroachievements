package com.swordfish.lemuroid.app.shared.game

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.swordfish.lemuroid.common.longAnimationDuration

@Composable
fun BaseGameScreen(
    viewModel: BaseGameScreenViewModel,
    gameScreen: @Composable (BaseGameScreenViewModel) -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val fadeDuration = LocalContext.current.longAnimationDuration()
    val achievementNotification by viewModel.achievementNotification.collectAsState()

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Color.Black),
    ) {
        gameScreen(viewModel)

        AnimatedVisibility(
            visible = state.displayOverlay,
            enter = fadeIn(tween(fadeDuration)),
            exit = fadeOut(tween(fadeDuration)),
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { },
                        ),
                contentAlignment = Alignment.Center,
            ) { }
        }

        AnimatedVisibility(
            visible = state.displayLoading,
            modifier = Modifier.align(Alignment.Center),
            enter = fadeIn(tween(fadeDuration)),
            exit = fadeOut(tween(fadeDuration)),
        ) {
            CircularProgressIndicator(color = Color.White)
        }

        AnimatedContent(
            targetState = achievementNotification,
            modifier =
                Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing),
            transitionSpec = { fadeIn(tween(fadeDuration)) togetherWith fadeOut(tween(fadeDuration)) },
            contentAlignment = Alignment.TopCenter,
            label = "achievementNotification",
        ) { message ->
            if (message != null) {
                AchievementBanner(message)
            }
        }
    }
}

// A plain Box, unlike Surface, lets touches go through to the game.
@Composable
private fun AchievementBanner(message: String) {
    Box(
        modifier =
            Modifier
                .padding(16.dp)
                .widthIn(max = 420.dp)
                .background(Color.Black.copy(alpha = 0.85f), RoundedCornerShape(12.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(
            text = message,
            color = Color.White,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
