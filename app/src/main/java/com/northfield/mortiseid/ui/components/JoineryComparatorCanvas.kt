package com.northfield.mortiseid.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Flip
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.northfield.mortiseid.R
import com.northfield.mortiseid.domain.model.DovetailType
import com.northfield.mortiseid.domain.model.EraDatingVerdict
import kotlin.math.roundToInt

enum class ComparatorMode {
    HAND_CUT,
    KNAPP_SCALLOP,
    MACHINE_ROUTER,
}

fun DovetailType.toComparatorMode(): ComparatorMode = when (this) {
    DovetailType.HAND_CUT_IRREGULAR, DovetailType.HAND_CUT_FINE -> ComparatorMode.HAND_CUT
    DovetailType.KNAPP_SCALLOP -> ComparatorMode.KNAPP_SCALLOP
    DovetailType.MACHINE_HALF_BLIND, DovetailType.DOWEL_OR_RABBET -> ComparatorMode.MACHINE_ROUTER
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JoineryComparatorCanvas(
    mode: ComparatorMode,
    caliperRatio: Float,
    kerfMm: Float,
    onModeSelected: (ComparatorMode) -> Unit,
    onCaliperChange: (Float) -> Unit,
    onKerfChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    var lastDetent by remember { mutableIntStateOf((caliperRatio * 2f).roundToInt()) }

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val surfaceVariant = MaterialTheme.colorScheme.surfaceContainerHigh
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface

    val woodTailColor = Color(0xFFB3794C)
    val woodPinColor = Color(0xFF7B4A27)
    val scribeColor = secondaryColor

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.canvas_comparator_title),
                style = MaterialTheme.typography.titleMedium,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilterChip(
                    selected = mode == ComparatorMode.HAND_CUT,
                    onClick = { onModeSelected(ComparatorMode.HAND_CUT) },
                    label = { Text(stringResource(R.string.joint_mode_hand)) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_joint_hand"),
                )
                FilterChip(
                    selected = mode == ComparatorMode.KNAPP_SCALLOP,
                    onClick = { onModeSelected(ComparatorMode.KNAPP_SCALLOP) },
                    label = { Text(stringResource(R.string.joint_mode_knapp)) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_joint_knapp"),
                )
                FilterChip(
                    selected = mode == ComparatorMode.MACHINE_ROUTER,
                    onClick = { onModeSelected(ComparatorMode.MACHINE_ROUTER) },
                    label = { Text(stringResource(R.string.joint_mode_machine)) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_joint_machine"),
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(surfaceVariant)
                    .testTag("canvas_joinery_comparator")
                    .pointerInput(caliperRatio) {
                        detectHorizontalDragGestures { change, dragAmount ->
                            change.consume()
                            val next = (caliperRatio + dragAmount * 0.015f).coerceIn(4.0f, 9.0f)
                            val detent = (next * 2f).roundToInt()
                            if (detent != lastDetent) {
                                lastDetent = detent
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onCaliperChange(next)
                        }
                    },
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(185.dp)
                        .padding(14.dp),
                ) {
                    val w = size.width
                    val h = size.height
                    val boardTop = h * 0.14f
                    val boardBottom = h * 0.86f
                    val boardHeight = boardBottom - boardTop

                    // Drawer side base board
                    drawRoundRect(
                        color = woodPinColor.copy(alpha = 0.35f),
                        topLeft = Offset(0f, boardTop),
                        size = Size(w, boardHeight),
                        cornerRadius = CornerRadius(14f, 14f),
                    )

                    // Subtle wood grain lines
                    for (i in 1..4) {
                        val gy = boardTop + (boardHeight / 5f) * i
                        drawLine(
                            color = onSurfaceColor.copy(alpha = 0.09f),
                            start = Offset(10f, gy),
                            end = Offset(w - 10f, gy),
                            strokeWidth = 2f,
                        )
                    }

                    when (mode) {
                        ComparatorMode.HAND_CUT -> {
                            val neckNarrowing = ((caliperRatio - 3f) * 3.2f).coerceIn(6f, 22f)
                            val jointCount = 3
                            val step = w / jointCount
                            for (i in 0 until jointCount) {
                                val cx = step * i + step * 0.5f
                                val halfTop = step * 0.28f
                                val halfBot = (halfTop - neckNarrowing).coerceAtLeast(8f)
                                val tailPath = Path().apply {
                                    moveTo(cx - halfTop, boardTop)
                                    lineTo(cx + halfTop, boardTop)
                                    lineTo(cx + halfBot, boardBottom)
                                    lineTo(cx - halfBot, boardBottom)
                                    close()
                                }
                                drawPath(tailPath, color = woodTailColor)
                                drawPath(
                                    tailPath,
                                    color = onSurfaceColor.copy(alpha = 0.65f),
                                    style = Stroke(width = (kerfMm * 1.8f).coerceIn(1.2f, 4.5f)),
                                )
                            }
                            // Hand-scribed gauge line
                            drawLine(
                                color = scribeColor,
                                start = Offset(0f, boardBottom - 6f),
                                end = Offset(w, boardBottom - 6f),
                                strokeWidth = 2.5f,
                            )
                        }

                        ComparatorMode.KNAPP_SCALLOP -> {
                            val count = 4
                            val step = w / count
                            val radius = (step * 0.26f).coerceIn(14f, 34f)
                            for (i in 0 until count) {
                                val cx = step * i + step * 0.5f
                                val cy = h * 0.5f
                                // Crescent scallop pocket
                                drawCircle(
                                    color = woodTailColor,
                                    radius = radius,
                                    center = Offset(cx, cy),
                                )
                                drawCircle(
                                    color = onSurfaceColor.copy(alpha = 0.6f),
                                    radius = radius,
                                    center = Offset(cx, cy),
                                    style = Stroke(width = 2.5f),
                                )
                                // Signature cylindrical pin dowel
                                drawCircle(
                                    color = woodPinColor,
                                    radius = radius * 0.44f,
                                    center = Offset(cx - radius * 0.58f, cy),
                                )
                                drawCircle(
                                    color = onSurfaceColor.copy(alpha = 0.7f),
                                    radius = radius * 0.44f,
                                    center = Offset(cx - radius * 0.58f, cy),
                                    style = Stroke(width = 2f),
                                )
                            }
                        }

                        ComparatorMode.MACHINE_ROUTER -> {
                            val count = 4
                            val step = w / count
                            val pinWidth = (step * 0.42f)
                            for (i in 0 until count) {
                                val left = step * i + (step - pinWidth) * 0.5f
                                drawRoundRect(
                                    color = woodTailColor,
                                    topLeft = Offset(left, boardTop + 8f),
                                    size = Size(pinWidth, boardHeight - 16f),
                                    cornerRadius = CornerRadius(pinWidth * 0.45f, pinWidth * 0.45f),
                                )
                                drawRoundRect(
                                    color = onSurfaceColor.copy(alpha = 0.6f),
                                    topLeft = Offset(left, boardTop + 8f),
                                    size = Size(pinWidth, boardHeight - 16f),
                                    cornerRadius = CornerRadius(pinWidth * 0.45f, pinWidth * 0.45f),
                                    style = Stroke(width = (kerfMm * 1.6f).coerceIn(1.5f, 4f)),
                                )
                            }
                        }
                    }

                    // Live Brass Caliper Overlay
                    val jawSpread = (w * 0.16f) * (6.5f / caliperRatio).coerceIn(0.6f, 1.35f)
                    val caliperX = w * 0.5f
                    drawLine(
                        color = tertiaryColor,
                        start = Offset(caliperX - jawSpread, 0f),
                        end = Offset(caliperX - jawSpread, h * 0.52f),
                        strokeWidth = 4f,
                    )
                    drawLine(
                        color = tertiaryColor,
                        start = Offset(caliperX + jawSpread, 0f),
                        end = Offset(caliperX + jawSpread, h * 0.52f),
                        strokeWidth = 4f,
                    )
                    drawLine(
                        color = primaryColor,
                        start = Offset(caliperX - jawSpread, h * 0.2f),
                        end = Offset(caliperX + jawSpread, h * 0.2f),
                        strokeWidth = 3f,
                    )
                    drawCircle(
                        color = tertiaryColor,
                        radius = 6f,
                        center = Offset(caliperX - jawSpread, h * 0.52f),
                    )
                    drawCircle(
                        color = tertiaryColor,
                        radius = 6f,
                        center = Offset(caliperX + jawSpread, h * 0.52f),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.caliper_pitch_label, caliperRatio),
                    style = MaterialTheme.typography.labelMedium.merge(
                        TextStyle(fontFeatureSettings = "tnum"),
                    ),
                )
                Slider(
                    value = caliperRatio,
                    onValueChange = {
                        val detent = (it * 2f).roundToInt()
                        if (detent != lastDetent) {
                            lastDetent = detent
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onCaliperChange(it)
                    },
                    valueRange = 4.0f..9.0f,
                    modifier = Modifier.testTag("slider_caliper_pitch"),
                )
                Text(
                    text = stringResource(R.string.caliper_kerf_label, kerfMm),
                    style = MaterialTheme.typography.labelMedium.merge(
                        TextStyle(fontFeatureSettings = "tnum"),
                    ),
                )
                Slider(
                    value = kerfMm,
                    onValueChange = onKerfChange,
                    valueRange = 0.4f..2.4f,
                    modifier = Modifier.testTag("slider_kerf_mm"),
                )
            }
        }
    }
}

@Composable
fun EraTimelineFlipCard(
    verdict: EraDatingVerdict,
    isFlipped: Boolean,
    onToggleFlip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 360),
        label = "eraFlipRotation",
    )
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh

    Card(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clickable(onClick = onToggleFlip)
            .testTag("card_era_flip"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = MaterialTheme.shapes.large,
    ) {
        if (rotation <= 90f) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(
                            R.string.era_window_label,
                            verdict.eraStartYear,
                            verdict.eraEndYear,
                        ),
                        style = MaterialTheme.typography.headlineSmall.merge(
                            TextStyle(fontFeatureSettings = "tnum"),
                        ),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.era_confidence_label, verdict.confidencePercent),
                            style = MaterialTheme.typography.labelLarge.merge(
                                TextStyle(fontFeatureSettings = "tnum"),
                            ),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
                Text(
                    text = verdict.eraLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text = verdict.dealerNotes,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                if (verdict.redFlags.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = stringResource(R.string.era_red_flags_header),
                            tint = MaterialTheme.colorScheme.error,
                        )
                        Text(
                            text = verdict.redFlags.first(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clickable(onClick = onToggleFlip)
                        .testTag("btn_flip_era_card"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Flip,
                        contentDescription = stringResource(R.string.era_flip_hint),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = stringResource(R.string.era_flip_hint),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .graphicsLayer { rotationY = 180f },
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(R.string.era_multiplier_label, verdict.valueMultiplier),
                    style = MaterialTheme.typography.titleLarge.merge(
                        TextStyle(fontFeatureSettings = "tnum"),
                    ),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                // Historical 1750-1985 Era Timeline Bar
                val fraction = ((verdict.midYear - 1750f) / 235f).coerceIn(0f, 1f)
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(32.dp),
                ) {
                    val cy = size.height * 0.5f
                    drawLine(
                        color = trackColor,
                        start = Offset(0f, cy),
                        end = Offset(size.width, cy),
                        strokeWidth = 10f,
                    )
                    val startFrac = ((verdict.eraStartYear - 1750f) / 235f).coerceIn(0f, 1f)
                    val endFrac = ((verdict.eraEndYear - 1750f) / 235f).coerceIn(startFrac, 1f)
                    drawLine(
                        color = secondaryColor,
                        start = Offset(size.width * startFrac, cy),
                        end = Offset(size.width * endFrac, cy),
                        strokeWidth = 12f,
                    )
                    drawCircle(
                        color = primaryColor,
                        radius = 11f,
                        center = Offset(size.width * fraction, cy),
                    )
                }
                verdict.primaryTells.take(3).forEach { tell ->
                    Text(
                        text = "• $tell",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clickable(onClick = onToggleFlip)
                        .testTag("btn_flip_era_card"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Flip,
                        contentDescription = stringResource(R.string.era_flip_hint),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = stringResource(R.string.era_flip_hint),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}
