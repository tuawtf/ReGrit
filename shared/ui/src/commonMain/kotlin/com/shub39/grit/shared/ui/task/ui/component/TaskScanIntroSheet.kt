package com.shub39.grit.shared.ui.task.ui.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shub39.grit.shared.ui.components.GritBottomSheet
import com.shub39.grit.shared.ui.theme.flexFontEmphasis
import com.shub39.grit.shared.ui.theme.flexFontRounded
import grit.shared.ui.generated.resources.Res
import grit.shared.ui.generated.resources.ai
import grit.shared.ui.generated.resources.camera
import grit.shared.ui.generated.resources.photo_library
import grit.shared.ui.generated.resources.scan_from_gallery
import grit.shared.ui.generated.resources.scan_intro_desc
import grit.shared.ui.generated.resources.scan_intro_title
import grit.shared.ui.generated.resources.scan_take_photo
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun TaskScanIntroSheet(
    onDismissRequest: () -> Unit,
    onGalleryClick: () -> Unit,
    onCameraClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GritBottomSheet(
        onDismissRequest = onDismissRequest,
        padding = 16.dp,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            TaskScanDemoAnimation(
                modifier =
                    Modifier.fillMaxWidth()
                        .height(190.dp)
                        .clip(MaterialTheme.shapes.large)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            )

            Text(
                text = stringResource(Res.string.scan_intro_title),
                style = MaterialTheme.typography.headlineSmall.copy(fontFamily = flexFontEmphasis()),
                textAlign = TextAlign.Center,
            )

            Text(
                text = stringResource(Res.string.scan_intro_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onGalleryClick,
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier =
                        Modifier.weight(1f).height(ButtonDefaults.MediumContainerHeight),
                ) {
                    Icon(
                        imageVector = vectorResource(Res.drawable.photo_library),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(Res.string.scan_from_gallery),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style =
                            ButtonDefaults.textStyleFor(ButtonDefaults.MediumContainerHeight)
                                .copy(fontFamily = flexFontRounded()),
                    )
                }

                Button(
                    onClick = onCameraClick,
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier =
                        Modifier.weight(1f).height(ButtonDefaults.MediumContainerHeight),
                ) {
                    Icon(
                        imageVector = vectorResource(Res.drawable.camera),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(Res.string.scan_take_photo),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style =
                            ButtonDefaults.textStyleFor(ButtonDefaults.MediumContainerHeight)
                                .copy(fontFamily = flexFontRounded()),
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskScanDemoAnimation(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "scanDemo")
    val progress by
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec =
                infiniteRepeatable(
                    animation = tween(durationMillis = 3600, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart,
                ),
            label = "scanProgress",
        )

    val primary = MaterialTheme.colorScheme.primary
    val onSurface = MaterialTheme.colorScheme.onSurface
    val surface = MaterialTheme.colorScheme.surface
    val surfaceContainer = MaterialTheme.colorScheme.surfaceContainerLowest
    val outline = MaterialTheme.colorScheme.outlineVariant

    Row(
        modifier = modifier.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier =
                Modifier.weight(1f)
                    .height(145.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(surfaceContainer),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                val w = size.width
                val h = size.height

                val bracket = w * 0.16f
                val stroke = 3.dp.toPx()
                val bracketColor = primary

                drawLine(bracketColor, Offset(0f, bracket), Offset(0f, 0f), stroke, StrokeCap.Round)
                drawLine(bracketColor, Offset(0f, 0f), Offset(bracket, 0f), stroke, StrokeCap.Round)

                drawLine(bracketColor, Offset(w - bracket, 0f), Offset(w, 0f), stroke, StrokeCap.Round)
                drawLine(bracketColor, Offset(w, 0f), Offset(w, bracket), stroke, StrokeCap.Round)

                drawLine(bracketColor, Offset(0f, h - bracket), Offset(0f, h), stroke, StrokeCap.Round)
                drawLine(bracketColor, Offset(0f, h), Offset(bracket, h), stroke, StrokeCap.Round)

                drawLine(bracketColor, Offset(w - bracket, h), Offset(w, h), stroke, StrokeCap.Round)
                drawLine(bracketColor, Offset(w, h - bracket), Offset(w, h), stroke, StrokeCap.Round)

                val lineYs = listOf(0.28f, 0.50f, 0.72f)
                val lineWidths = listOf(0.62f, 0.50f, 0.58f)
                lineYs.forEachIndexed { idx, yRatio ->
                    val y = h * yRatio
                    drawCircle(
                        color = onSurface.copy(alpha = 0.55f),
                        radius = 3.dp.toPx(),
                        center = Offset(w * 0.16f, y),
                    )
                    drawRoundRect(
                        color = onSurface.copy(alpha = 0.45f),
                        topLeft = Offset(w * 0.25f, y - 3.dp.toPx()),
                        size = Size(w * lineWidths[idx], 6.dp.toPx()),
                        cornerRadius = CornerRadius(3.dp.toPx()),
                    )
                }

                val scanPhase = (progress / 0.55f).coerceIn(0f, 1f)
                if (progress < 0.60f) {
                    val beamY = h * (0.12f + 0.76f * scanPhase)
                    drawRect(
                        brush =
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, primary.copy(alpha = 0.25f), Color.Transparent),
                                startY = beamY - 14.dp.toPx(),
                                endY = beamY + 14.dp.toPx(),
                            ),
                        topLeft = Offset(w * 0.06f, beamY - 14.dp.toPx()),
                        size = Size(w * 0.88f, 28.dp.toPx()),
                    )
                    drawLine(
                        color = primary,
                        start = Offset(w * 0.06f, beamY),
                        end = Offset(w * 0.94f, beamY),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }
        }

        val arrowAlpha = if (progress in 0.35f..0.85f) 1f else 0.35f
        Box(
            modifier =
                Modifier.size(34.dp)
                    .alpha(arrowAlpha)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = vectorResource(Res.drawable.ai),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(18.dp),
            )
        }

        Column(
            modifier =
                Modifier.weight(1f)
                    .height(145.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(surface)
                    .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
        ) {
            val thresholds = listOf(0.40f, 0.55f, 0.70f)
            val widths = listOf(0.75f, 0.60f, 0.70f)
            thresholds.forEachIndexed { idx, threshold ->
                val itemAlpha = ((progress - threshold) / 0.12f).coerceIn(0.15f, 1f)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth().alpha(itemAlpha),
                ) {
                    Canvas(modifier = Modifier.size(14.dp)) {
                        drawCircle(
                            color = if (progress >= threshold) primary else outline,
                            style = Stroke(width = 2.dp.toPx()),
                        )
                    }
                    Box(
                        modifier =
                            Modifier.fillMaxWidth(widths[idx])
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    if (progress >= threshold) primary.copy(alpha = 0.75f)
                                    else outline.copy(alpha = 0.4f)
                                )
                    )
                }
            }
            Spacer(modifier = Modifier.height(0.dp))
        }
    }
}
