package com.cogqisi0.camnik.presentation.tutorial

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cogqisi0.camnik.R
import com.cogqisi0.camnik.core.di.AppViewModelFactory
import com.cogqisi0.camnik.core.theme.CraneAmber
import com.cogqisi0.camnik.core.theme.Graphite600
import com.cogqisi0.camnik.core.theme.Graphite900
import com.cogqisi0.camnik.core.theme.MenuHaze
import com.cogqisi0.camnik.core.theme.TextPrimary
import com.cogqisi0.camnik.core.theme.TextSecondary
import com.cogqisi0.camnik.core.theme.TextTertiary
import com.cogqisi0.camnik.core.theme.Violet600
import com.cogqisi0.camnik.core.ui.AppTopBar
import com.cogqisi0.camnik.core.ui.GlassPanel
import com.cogqisi0.camnik.core.ui.PrimaryButton
import com.cogqisi0.camnik.core.ui.ScreenBackdrop
import com.cogqisi0.camnik.core.ui.SecondaryButton
import com.cogqisi0.camnik.core.ui.SectionSprite

@Composable
fun TutorialPanel(onMenu: () -> Unit, onBuild: () -> Unit) {
    val tutorialViewModel: TutorialViewModel = viewModel(factory = AppViewModelFactory)
    val state by tutorialViewModel.state.collectAsStateWithLifecycle()

    TutorialContent(
        state = state,
        onMenu = onMenu,
        onNext = { tutorialViewModel.next() },
        onBack = { tutorialViewModel.previous() },
        onBuild = {
            tutorialViewModel.complete()
            onBuild()
        }
    )
}

@Composable
private fun TutorialContent(
    state: TutorialUiState,
    onMenu: () -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
    onBuild: () -> Unit
) {
    ScreenBackdrop(
        imageAlpha = 0.45f,
        gradient = listOf(
            Graphite900.copy(alpha = 0.94f),
            MenuHaze.copy(alpha = 0.80f),
            Graphite900
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AppTopBar(title = stringResource(R.string.tutorial_title), onMenu = onMenu)

            Text(
                text = stringResource(R.string.tutorial_step, state.step + 1),
                style = MaterialTheme.typography.labelSmall,
                color = TextTertiary
            )

            AnimatedContent(
                targetState = state.step,
                transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(180)) },
                label = "tutorialStep",
                modifier = Modifier.fillMaxWidth()
            ) { step ->
                GlassPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(330.dp),
                    radius = 22.dp,
                    accent = Violet600
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        SectionSprite(
                            blueprintId = step + 1,
                            description = null,
                            modifier = Modifier.size(86.dp)
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = stringResource(stepTitle(step)),
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(stepBody(step)),
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                for (index in 0 until state.stepCount) {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(if (index == state.step) 10.dp else 7.dp)
                            .background(
                                if (index == state.step) CraneAmber else Graphite600,
                                CircleShape
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            if (state.step > 0) {
                SecondaryButton(
                    text = stringResource(R.string.tutorial_back),
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (state.step < state.stepCount - 1) {
                PrimaryButton(
                    text = stringResource(R.string.tutorial_next),
                    onClick = onNext,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                PrimaryButton(
                    text = stringResource(R.string.tutorial_build),
                    onClick = onBuild,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

private fun stepTitle(step: Int): Int = when (step) {
    1 -> R.string.tutorial_2_title
    2 -> R.string.tutorial_3_title
    3 -> R.string.tutorial_4_title
    else -> R.string.tutorial_1_title
}

private fun stepBody(step: Int): Int = when (step) {
    1 -> R.string.tutorial_2_body
    2 -> R.string.tutorial_3_body
    3 -> R.string.tutorial_4_body
    else -> R.string.tutorial_1_body
}
