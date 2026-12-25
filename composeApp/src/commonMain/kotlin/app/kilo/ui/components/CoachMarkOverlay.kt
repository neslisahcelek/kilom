package app.kilo.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kilo.ui.theme.KiloTheme
import kilo.composeapp.generated.resources.Res
import kilo.composeapp.generated.resources.coach_done
import kilo.composeapp.generated.resources.coach_next
import kilo.composeapp.generated.resources.coach_skip
import kilo.composeapp.generated.resources.coach_step_camera_body
import kilo.composeapp.generated.resources.coach_step_camera_title
import kilo.composeapp.generated.resources.coach_step_insights_body
import kilo.composeapp.generated.resources.coach_step_insights_title
import kilo.composeapp.generated.resources.coach_step_settings_body
import kilo.composeapp.generated.resources.coach_step_settings_title
import org.jetbrains.compose.resources.stringResource
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Lightweight, one-time onboarding spotlight & balloon overlay.
 * Guides new users to the 3 core controls (Camera shutter, Insights strip, Settings)
 * using live measured target bounds so cutouts and pointers stay pixel-accurate
 * across screen sizes, insets, and scroll positions.
 */
@Composable
fun CoachMarkOverlay(
    visible: Boolean,
    cameraTargetBounds: Rect?,
    insightsTargetBounds: Rect?,
    settingsTargetBounds: Rect?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    onStepChanged: ((Int) -> Unit)? = null,
) {
    val colors = KiloTheme.colors
    val density = LocalDensity.current
    var step by remember { mutableIntStateOf(0) }
    val totalSteps = 3

    var overlayOrigin by remember { mutableStateOf(Offset.Zero) }
    var overlaySize by remember { mutableStateOf(IntSize.Zero) }
    var balloonSize by remember { mutableStateOf(IntSize.Zero) }

    LaunchedEffect(visible) {
        if (visible) {
            step = 0
            onStepChanged?.invoke(0)
        }
    }

    LaunchedEffect(step, visible) {
        if (visible) {
            onStepChanged?.invoke(step)
        }
    }

    val statusBarTopPx = with(density) { WindowInsets.statusBars.asPaddingValues().calculateTopPadding().toPx() }
    val navBarBottomPx = with(density) { WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding().toPx() }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(220)),
        exit = fadeOut(tween(180)),
        modifier = modifier,
    ) {
        val rawTarget = when (step) {
            0 -> cameraTargetBounds
            1 -> insightsTargetBounds
            else -> settingsTargetBounds
        }

        val targetRect = rawTarget?.translate(-overlayOrigin.x, -overlayOrigin.y)
        val isCircularTarget = step == 0 || step == 2
        val preferAbove = step == 0 || step == 1

        val padX = with(density) { (if (isCircularTarget) 6.dp else 8.dp).toPx() }
        val padY = with(density) { (if (isCircularTarget) 6.dp else 8.dp).toPx() }
        val cornerRadiusPx = with(density) { (if (isCircularTarget) 999.dp else 20.dp).toPx() }
        val ringStrokePx = with(density) { 2.dp.toPx() }
        val scrimColor = colors.scrim.copy(alpha = if (colors.isDark) 0.62f else 0.48f)
        val ringColor = if (colors.isDark) colors.accent.copy(alpha = 0.90f) else Color.White.copy(alpha = 0.95f)

        val cutoutRect = targetRect?.let { r ->
            if (isCircularTarget) {
                val radius = max(r.width, r.height) / 2f + max(padX, padY)
                Rect(
                    left = r.center.x - radius,
                    top = r.center.y - radius,
                    right = r.center.x + radius,
                    bottom = r.center.y + radius,
                )
            } else {
                Rect(
                    left = max(0f, r.left - padX),
                    top = max(0f, r.top - padY),
                    right = min(overlaySize.width.toFloat().coerceAtLeast(r.right + padX), r.right + padX),
                    bottom = r.bottom + padY,
                )
            }
        }

        val stepTitle = when (step) {
            0 -> stringResource(Res.string.coach_step_camera_title)
            1 -> stringResource(Res.string.coach_step_insights_title)
            else -> stringResource(Res.string.coach_step_settings_title)
        }
        val stepBody = when (step) {
            0 -> stringResource(Res.string.coach_step_camera_body)
            1 -> stringResource(Res.string.coach_step_insights_body)
            else -> stringResource(Res.string.coach_step_settings_body)
        }

        val horizontalMarginPx = with(density) { 20.dp.toPx() }
        val gapPx = with(density) { 10.dp.toPx() }
        val pointerWidthPx = with(density) { 18.dp.toPx() }
        val pointerInsetMinPx = with(density) { 24.dp.toPx() }
        val screenPadY = with(density) { 12.dp.toPx() }

        val maxBalloonWidth = (overlaySize.width - horizontalMarginPx * 2f).coerceAtLeast(0f)
        val balloonWidthPx = if (balloonSize.width > 0) balloonSize.width.toFloat() else maxBalloonWidth
        val balloonHeightPx = balloonSize.height.toFloat()

        // Decide whether the balloon sits above or below the highlighted cutout
        val placeAbove = if (cutoutRect == null || overlaySize.height <= 0) {
            preferAbove
        } else {
            val spaceAbove = cutoutRect.top - (statusBarTopPx + screenPadY + gapPx)
            val spaceBelow = (overlaySize.height - navBarBottomPx - screenPadY - gapPx) - cutoutRect.bottom
            if (preferAbove) {
                spaceAbove >= balloonHeightPx || spaceAbove >= spaceBelow
            } else {
                spaceBelow < balloonHeightPx && spaceAbove > spaceBelow
            }
        }

        val balloonLeftPx = horizontalMarginPx
        val balloonTopPx = if (cutoutRect == null || overlaySize.height <= 0) {
            ((overlaySize.height - balloonHeightPx) / 2f).coerceAtLeast(statusBarTopPx + screenPadY)
        } else if (placeAbove) {
            (cutoutRect.top - gapPx - balloonHeightPx)
                .coerceAtLeast(statusBarTopPx + screenPadY)
        } else {
            (cutoutRect.bottom + gapPx)
                .coerceAtMost((overlaySize.height - navBarBottomPx - screenPadY - balloonHeightPx).coerceAtLeast(statusBarTopPx + screenPadY))
        }

        // Exact pointer horizontal offset inside the balloon coordinate space
        val pointerOffsetXPx = if (cutoutRect != null && balloonWidthPx > pointerInsetMinPx * 2f) {
            (cutoutRect.center.x - balloonLeftPx - pointerWidthPx / 2f)
                .coerceIn(pointerInsetMinPx, balloonWidthPx - pointerInsetMinPx - pointerWidthPx)
        } else {
            ((balloonWidthPx - pointerWidthPx) / 2f).coerceAtLeast(0f)
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { coords ->
                    overlayOrigin = coords.positionInRoot()
                    overlaySize = coords.size
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {
                        if (step < totalSteps - 1) step++ else onDismiss()
                    },
                ),
        ) {
            // Dimmed scrim with real spotlight cutout + subtle highlight ring
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        compositingStrategy = CompositingStrategy.Offscreen
                    },
            ) {
                drawRect(color = scrimColor)

                if (cutoutRect != null) {
                    val topLeft = Offset(cutoutRect.left, cutoutRect.top)
                    val rectSize = Size(cutoutRect.width, cutoutRect.height)
                    val radius = if (isCircularTarget) {
                        min(cutoutRect.width, cutoutRect.height) / 2f
                    } else {
                        cornerRadiusPx
                    }

                    // Punch out spotlight window
                    drawRoundRect(
                        color = Color.Transparent,
                        topLeft = topLeft,
                        size = rectSize,
                        cornerRadius = CornerRadius(radius, radius),
                        blendMode = BlendMode.Clear,
                    )

                    // Crisp halo ring around the target
                    drawRoundRect(
                        color = ringColor,
                        topLeft = topLeft,
                        size = rectSize,
                        cornerRadius = CornerRadius(radius, radius),
                        style = Stroke(width = ringStrokePx),
                    )
                }
            }

            // Positioned tooltip balloon anchored cleanly above/below the spotlight
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .offset {
                        IntOffset(
                            x = 0,
                            y = balloonTopPx.roundToInt(),
                        )
                    }
                    .onSizeChanged { balloonSize = it }
                    .graphicsLayer {
                        alpha = if (balloonSize.height > 0 && overlaySize.height > 0) 1f else 0f
                    },
            ) {
                CoachBalloon(
                    title = stepTitle,
                    body = stepBody,
                    step = step,
                    totalSteps = totalSteps,
                    showPointer = cutoutRect != null,
                    pointerAtTop = !placeAbove,
                    pointerOffsetX = with(density) { pointerOffsetXPx.toDp() },
                    onSkip = onDismiss,
                    onNext = {
                        if (step < totalSteps - 1) step++ else onDismiss()
                    },
                )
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
    showPointer: Boolean,
    pointerAtTop: Boolean,
    pointerOffsetX: androidx.compose.ui.unit.Dp,
    onSkip: () -> Unit,
    onNext: () -> Unit,
) {
    val colors = KiloTheme.colors
    val typography = KiloTheme.type
    // Solid opaque surface so high-contrast numbers/text underneath never bleed through
    val bubbleBg = colors.sheet.copy(alpha = 1f)
    val isLast = step == totalSteps - 1

    Column(
        modifier = Modifier.fillMaxWidth(),
    ) {
        if (showPointer && pointerAtTop) {
            Box(
                modifier = Modifier
                    .padding(start = pointerOffsetX)
                    .offset(y = 1.dp),
            ) {
                BalloonPointer(color = bubbleBg, pointsUp = true)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 18.dp,
                    shape = RoundedCornerShape(22.dp),
                    ambientColor = Color.Black.copy(alpha = if (colors.isDark) 0.45f else 0.16f),
                    spotColor = Color.Black.copy(alpha = if (colors.isDark) 0.45f else 0.16f),
                )
                .clip(RoundedCornerShape(22.dp))
                .background(bubbleBg)
                .border(1.dp, colors.accent.copy(alpha = 0.22f), RoundedCornerShape(22.dp))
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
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

        if (showPointer && !pointerAtTop) {
            Box(
                modifier = Modifier
                    .padding(start = pointerOffsetX)
                    .offset(y = (-1).dp),
            ) {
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
