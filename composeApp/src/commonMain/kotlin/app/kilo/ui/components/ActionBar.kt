package app.kilo.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kilo.domain.WeightUnit
import app.kilo.platform.rememberHaptics
import app.kilo.ui.theme.KiloTheme
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import kilo.composeapp.generated.resources.Res
import kilo.composeapp.generated.resources.action_camera
import kilo.composeapp.generated.resources.action_gallery
import kilo.composeapp.generated.resources.action_manual
import org.jetbrains.compose.resources.stringResource

@Composable
fun ActionBar(
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onManualClick: () -> Unit,
    hazeState: HazeState?,
    modifier: Modifier = Modifier,
    selectedUnit: WeightUnit = WeightUnit.KG,
    onUnitChange: ((WeightUnit) -> Unit)? = null,
    onCameraBoundsChanged: ((Rect) -> Unit)? = null,
) {
    val colors = KiloTheme.colors
    val haptics = rememberHaptics()
    val capsuleShape = CircleShape

    val glassTintColor = if (colors.isDark) {
        Color.White.copy(alpha = 0.12f)
    } else {
        Color.White.copy(alpha = 0.56f)
    }

    val specularRimBrush = remember(colors.isDark) {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to Color.White.copy(alpha = if (colors.isDark) 0.42f else 0.88f),
                0.32f to Color.White.copy(alpha = if (colors.isDark) 0.14f else 0.34f),
                0.68f to Color.White.copy(alpha = if (colors.isDark) 0.08f else 0.22f),
                1.0f to Color.White.copy(alpha = if (colors.isDark) 0.24f else 0.58f),
            ),
        )
    }

    val innerSheenBrush = remember(colors.isDark) {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to Color.White.copy(alpha = if (colors.isDark) 0.18f else 0.50f),
                0.42f to Color.Transparent,
                0.78f to Color.Transparent,
                1.0f to Color.White.copy(alpha = if (colors.isDark) 0.07f else 0.20f),
            ),
        )
    }

    val shadowColor = if (colors.isDark) {
        Color.Black.copy(alpha = 0.55f)
    } else {
        Color(0xFF1A2438).copy(alpha = 0.16f)
    }

    val barContentDesc = stringResource(Res.string.action_camera)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(74.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        // Frosted liquid glass capsule holding Gallery (left) and Manual (right)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .shadow(
                    elevation = if (colors.isDark) 20.dp else 16.dp,
                    shape = capsuleShape,
                    ambientColor = shadowColor,
                    spotColor = shadowColor,
                )
                .clip(capsuleShape)
                .then(
                    if (hazeState != null) {
                        Modifier.hazeEffect(state = hazeState) {
                            blurRadius = 22.dp
                            backgroundColor = if (colors.isDark) Color(0xFF10131C) else Color(0xFFF3F6FF)
                            tints = listOf(HazeTint(glassTintColor))
                        }
                    } else {
                        Modifier.background(glassTintColor)
                    },
                )
                .background(innerSheenBrush)
                .border(
                    width = 1.dp,
                    brush = specularRimBrush,
                    shape = capsuleShape,
                ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Gallery (left)
                ActionButton(
                    icon = { tint -> GalleryIcon(tint = tint) },
                    label = stringResource(Res.string.action_gallery),
                    onClick = {
                        haptics.light()
                        onGalleryClick()
                    },
                    modifier = Modifier.weight(1f),
                )

                // Center gap reserved for raised circular Camera button
                Spacer(Modifier.width(78.dp))

                // Manual Entry (right)
                ActionButton(
                    icon = { tint -> ManualIcon(tint = tint) },
                    label = stringResource(Res.string.action_manual),
                    onClick = {
                        haptics.light()
                        onManualClick()
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Raised centered circular Camera shutter button (deep accent blue)
        CenterCameraButton(
            contentDesc = barContentDesc,
            onClick = {
                haptics.light()
                onCameraClick()
            },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .onGloballyPositioned { coords ->
                    onCameraBoundsChanged?.invoke(coords.boundsInRoot())
                },
        )
    }
}

@Composable
private fun CenterCameraButton(
    contentDesc: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = KiloTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "center_camera_scale",
    )

    val bgColor by animateColorAsState(
        targetValue = if (isPressed) colors.accentDeep.copy(alpha = 0.88f) else colors.accentDeep,
        label = "center_camera_bg",
    )

    Box(
        modifier = modifier
            .size(66.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (colors.isDark) 18.dp else 14.dp,
                shape = CircleShape,
                ambientColor = colors.accentDeep.copy(alpha = 0.45f),
                spotColor = colors.accentDeep.copy(alpha = 0.55f),
            )
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        bgColor.copy(alpha = 1f),
                        colors.accentDeep,
                    ),
                ),
            )
            .border(
                width = 2.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.72f),
                        Color.White.copy(alpha = 0.18f),
                    ),
                ),
                shape = CircleShape,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClickLabel = contentDesc,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(modifier = Modifier.size(26.dp), contentAlignment = Alignment.Center) {
            CameraIcon(tint = colors.onAccent, iconSize = 26.dp)
        }
    }
}

@Composable
private fun ActionButton(
    icon: @Composable (Color) -> Unit,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPrimary: Boolean = false,
) {
    val colors = KiloTheme.colors
    val typography = KiloTheme.type
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "action_btn_scale",
    )

    val pillColor by animateColorAsState(
        targetValue = when {
            isPrimary && isPressed -> colors.accent.copy(alpha = 0.85f)
            isPrimary -> colors.accent
            isPressed -> if (colors.isDark) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.58f)
            else -> Color.Transparent
        },
        label = "action_btn_pill",
    )

    val contentTint by animateColorAsState(
        targetValue = when {
            isPrimary -> colors.onAccent
            isPressed -> colors.accent
            else -> colors.textPrimary
        },
        label = "action_btn_tint",
    )

    val iconTint = when {
        isPrimary -> colors.onAccent
        isPressed -> colors.accent
        else -> colors.accent.copy(alpha = if (colors.isDark) 0.95f else 0.90f)
    }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(pillColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier.size(20.dp),
            contentAlignment = Alignment.Center,
        ) {
            icon(iconTint)
        }

        Spacer(Modifier.height(3.dp))

        Text(
            text = label,
            style = typography.caption.copy(
                fontWeight = if (isPrimary) FontWeight.Bold else FontWeight.SemiBold,
                fontSize = 11.sp,
                letterSpacing = (-0.1).sp,
            ),
            color = contentTint,
            maxLines = 1,
        )
    }
}

@Composable
private fun UnitButton(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = KiloTheme.colors
    val typography = KiloTheme.type

    val bgColor by animateColorAsState(
        targetValue = if (selected) colors.accent else colors.glassTint,
        label = "unit_button_bg",
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) colors.onAccent else colors.textSecondary,
        label = "unit_button_text",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) colors.accent else colors.glassBorder,
        label = "unit_button_border",
    )

    Box(
        modifier = Modifier
            .width(84.dp)
            .height(38.dp)
            .clip(RoundedCornerShape(19.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(19.dp))
            .clickable(role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = title,
            style = typography.callout.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = textColor,
        )
    }
}

@Composable
private fun CameraIcon(
    tint: Color,
    iconSize: androidx.compose.ui.unit.Dp = 20.dp,
) {
    // Crisp, filled SF-Symbols-style camera glyph for instant legibility
    val colors = KiloTheme.colors
    val cutout = if (iconSize >= 24.dp) colors.accentDeep else Color.Transparent
    Canvas(Modifier.size(iconSize)) {
        val w = size.width
        val h = size.height

        // Integrated top viewfinder hump (trapezoid)
        val humpPath = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.28f, h * 0.27f)
            lineTo(w * 0.36f, h * 0.12f)
            lineTo(w * 0.64f, h * 0.12f)
            lineTo(w * 0.72f, h * 0.27f)
            close()
        }
        drawPath(path = humpPath, color = tint)

        // Main solid rounded camera body
        val bodyTop = h * 0.24f
        val bodyHeight = h * 0.66f
        val bodyRadius = CornerRadius(w * 0.18f, w * 0.18f)
        drawRoundRect(
            color = tint,
            topLeft = Offset(0f, bodyTop),
            size = Size(w, bodyHeight),
            cornerRadius = bodyRadius,
        )

        // Lens outer ring carved cleanly out of the body
        val lensCenter = Offset(w * 0.50f, bodyTop + bodyHeight * 0.52f)
        drawCircle(
            color = if (cutout != Color.Transparent) cutout else colors.backgroundTop,
            radius = w * 0.22f,
            center = lensCenter,
        )
        // Inner lens glass dot
        drawCircle(
            color = tint,
            radius = w * 0.12f,
            center = lensCenter,
        )

        // Subtle flash dot (top-right corner)
        drawCircle(
            color = if (cutout != Color.Transparent) cutout else colors.backgroundTop,
            radius = w * 0.055f,
            center = Offset(w * 0.80f, bodyTop + bodyHeight * 0.22f),
        )
    }
}

@Composable
private fun GalleryIcon(tint: Color) {
    Canvas(Modifier.size(20.dp)) {
        val w = size.width
        val h = size.height

        // Outer image frame
        drawRoundRect(
            color = tint,
            topLeft = Offset(0f, 0f),
            size = Size(w, h),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            style = Stroke(width = 1.8.dp.toPx()),
        )
        // Sun / Moon circle
        drawCircle(
            color = tint,
            radius = w * 0.12f,
            center = Offset(w * 0.32f, h * 0.32f),
        )
        // Mountain line
        drawLine(
            color = tint,
            start = Offset(w * 0.1f, h * 0.82f),
            end = Offset(w * 0.45f, h * 0.50f),
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.45f, h * 0.50f),
            end = Offset(w * 0.65f, h * 0.68f),
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.65f, h * 0.68f),
            end = Offset(w * 0.90f, h * 0.44f),
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun ManualIcon(tint: Color) {
    Canvas(Modifier.size(20.dp)) {
        val w = size.width
        val h = size.height

        // Pencil tip & shaft
        drawLine(
            color = tint,
            start = Offset(w * 0.15f, h * 0.85f),
            end = Offset(w * 0.80f, h * 0.20f),
            strokeWidth = 2.2.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.65f, h * 0.05f),
            end = Offset(w * 0.95f, h * 0.35f),
            strokeWidth = 2.0.dp.toPx(),
            cap = StrokeCap.Round,
        )
        // Bottom baseline
        drawLine(
            color = tint,
            start = Offset(w * 0.05f, h * 0.95f),
            end = Offset(w * 0.45f, h * 0.95f),
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}
