package app.kilo.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kilo.ui.theme.KiloTheme
import kilo.composeapp.generated.resources.Res
import kilo.composeapp.generated.resources.coach_done
import kilo.composeapp.generated.resources.coach_next
import kilo.composeapp.generated.resources.coach_skip
import kilo.composeapp.generated.resources.coach_step_camera_body
import kilo.composeapp.generated.resources.coach_step_camera_title
import kilo.composeapp.generated.resources.coach_step_settings_body
import kilo.composeapp.generated.resources.coach_step_settings_title
import kilo.composeapp.generated.resources.coach_step_insights_body
import kilo.composeapp.generated.resources.coach_step_insights_title
import org.jetbrains.compose.resources.stringResource

/**
 * Lightweight, one-time onboarding balloon highlight overlay.
 * Guides new users to the 3 core controls (Camera shutter, kg/lb switch, Settings)
 * without cluttering the dashboard.
 */
@Composable
fun CoachMarkOverlay(
    visible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = KiloTheme.colors
    var step by remember { mutableIntStateOf(0) }
    val totalSteps = 3

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.scrim.copy(alpha = 0.36f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {
                        if (step < totalSteps - 1) step++ else onDismiss()
                    },
                ),
        ) {
            AnimatedContent(
                targetState = step,
                transitionSpec = { (fadeIn() + scaleIn(initialScale = 0.94f)) togetherWith (fadeOut() + scaleOut(targetScale = 0.94f)) },
                label = "coach_step_anim",
                modifier = Modifier.fillMaxSize(),
            ) { currentStep ->
                when (currentStep) {
                    0 -> {
                        // Balloon pointing down to centered Camera button
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .navigationBarsPadding()
                                .padding(horizontal = 24.dp)
                                .padding(bottom = 94.dp),
                            contentAlignment = Alignment.BottomCenter,
                        ) {
                            CoachBalloon(
                                title = stringResource(Res.string.coach_step_camera_title),
                                body = stringResource(Res.string.coach_step_camera_body),
                                step = currentStep,
                                totalSteps = totalSteps,
                                pointerAtTop = false,
                                pointerAlignment = Alignment.CenterHorizontally,
                                onSkip = onDismiss,
                                onNext = { step++ },
                            )
                        }
                    }

                    1 -> {
                        // Balloon highlighting the Insights strip
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                                .padding(horizontal = 24.dp)
                                .padding(top = 420.dp),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            CoachBalloon(
                                title = stringResource(Res.string.coach_step_insights_title),
                                body = stringResource(Res.string.coach_step_insights_body),
                                step = currentStep,
                                totalSteps = totalSteps,
                                pointerAtTop = false,
                                pointerAlignment = Alignment.CenterHorizontally,
                                onSkip = onDismiss,
                                onNext = { step++ },
                            )
                        }
                    }

                    else -> {
                        // Balloon pointing up to top-right Settings gear button
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                                .padding(horizontal = 20.dp)
                                .padding(top = 66.dp),
                            contentAlignment = Alignment.TopEnd,
                        ) {
                            CoachBalloon(
                                title = stringResource(Res.string.coach_step_settings_title),
                                body = stringResource(Res.string.coach_step_settings_body),
                                step = currentStep,
                                totalSteps = totalSteps,
                                pointerAtTop = true,
                                pointerAlignment = Alignment.End,
                                pointerEndPadding = 16.dp,
                                onSkip = onDismiss,
                                onNext = onDismiss,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CoachBalloon(
    title: String,
    body: String,
    step: Int,
    totalSteps: Int,
    pointerAtTop: Boolean,
    pointerAlignment: Alignment.Horizontal,
    onSkip: () -> Unit,
    onNext: () -> Unit,
    pointerEndPadding: androidx.compose.ui.unit.Dp = 0.dp,
) {
    val colors = KiloTheme.colors
    val typography = KiloTheme.type
    val bubbleBg = colors.sheet
    val isLast = step == totalSteps - 1

    Column(
        modifier = Modifier.fillMaxWidth(0.92f),
        horizontalAlignment = pointerAlignment,
    ) {
        if (pointerAtTop) {
            Box(modifier = Modifier.padding(end = pointerEndPadding)) {
                BalloonPointer(color = bubbleBg, pointsUp = true)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(elevation = 16.dp, shape = RoundedCornerShape(22.dp))
                .clip(RoundedCornerShape(22.dp))
                .background(bubbleBg)
                .border(1.dp, colors.accent.copy(alpha = 0.25f), RoundedCornerShape(22.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = title,
                style = typography.headline.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary,
            )
            Text(
                text = body,
                style = typography.subhead.copy(lineHeight = 20.sp),
                color = colors.textSecondary,
            )

            Spacer(Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                // Step indicator dots
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                    repeat(totalSteps) { idx ->
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (idx == step) 18.dp else 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (idx == step) colors.accentDeep else colors.textSecondary.copy(alpha = 0.28f),
                                ),
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (!isLast) {
                        Text(
                            text = stringResource(Res.string.coach_skip),
                            style = typography.caption.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.textSecondary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(role = Role.Button, onClick = onSkip)
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.accentDeep)
                            .clickable(role = Role.Button, onClick = onNext)
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(if (isLast) Res.string.coach_done else Res.string.coach_next),
                            style = typography.caption.copy(fontWeight = FontWeight.Bold),
                            color = colors.onAccent,
                        )
                    }
                }
            }
        }

        if (!pointerAtTop) {
            Box(modifier = Modifier.padding(end = pointerEndPadding)) {
                BalloonPointer(color = bubbleBg, pointsUp = false)
            }
        }
    }
}

@Composable
private fun BalloonPointer(
    color: Color,
    pointsUp: Boolean,
) {
    Canvas(modifier = Modifier.size(width = 18.dp, height = 10.dp)) {
        val path = Path().apply {
            if (pointsUp) {
                moveTo(0f, size.height)
                lineTo(size.width / 2f, 0f)
                lineTo(size.width, size.height)
                close()
            } else {
                moveTo(0f, 0f)
                lineTo(size.width / 2f, size.height)
                lineTo(size.width, 0f)
                close()
            }
        }
        drawPath(path = path, color = color)
    }
}
