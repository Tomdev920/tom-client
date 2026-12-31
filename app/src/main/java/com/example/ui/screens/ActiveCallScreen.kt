package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.ActiveCallUi
import com.example.ui.TomaViewModel
import com.example.ui.components.TomaCharacter
import com.example.ui.theme.TomaDesignTokens
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun ActiveCallScreen(
    call: ActiveCallUi,
    onToggleSpeaker: () -> Unit,
    onToggleMute: () -> Unit,
    onEndCall: () -> Unit,
    modifier: Modifier = Modifier
) {
    val headProgress = remember { Animatable(0f) }
    val subProgress = remember { Animatable(0f) }
    val heroProgress = remember { Animatable(0f) }
    val waveProgress = remember { Animatable(0f) }
    val btn1Progress = remember { Animatable(0f) }
    val btn2Progress = remember { Animatable(0f) }
    val btn3Progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        val easeOutExpo = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
        launch { headProgress.animateTo(1f, tween(650, easing = easeOutExpo)) }
        launch {
            delay(120)
            heroProgress.animateTo(1f, tween(760, easing = easeOutExpo))
        }
        launch {
            delay(200)
            subProgress.animateTo(1f, tween(600, easing = easeOutExpo))
        }
        launch {
            delay(300)
            waveProgress.animateTo(1f, tween(580, easing = easeOutExpo))
        }
        launch {
            delay(360)
            btn1Progress.animateTo(1f, spring(dampingRatio = 0.74f, stiffness = 210f))
        }
        launch {
            delay(450)
            btn2Progress.animateTo(1f, spring(dampingRatio = 0.74f, stiffness = 210f))
        }
        launch {
            delay(540)
            btn3Progress.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = 210f))
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TomaDesignTokens.Surface)
    ) {
        // Background layer: full-bleed 1:1 high-res character video scaled without cropping/distortion
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
        ) {
            // المساحة بين العنوان والأزرار — الفيديو يتمركز فيها بنسبته الطبيعية (448x768)
            val density = LocalDensity.current
            val headerHeight = with(density) {
                TomaDesignTokens.HeadTopPadding +
                    TomaDesignTokens.CallNameLineHeight.toDp() +
                    TomaDesignTokens.SpeakingTopMargin +
                    TomaDesignTokens.SpeakingLineHeight.toDp() +
                    TomaDesignTokens.TimerTopMargin +
                    TomaDesignTokens.TimerLineHeight.toDp()
            }
            val footerHeight = TomaDesignTokens.ActionsBottomPadding +
                TomaDesignTokens.ActionCircleSize +
                TomaDesignTokens.ActionLabelGap +
                with(density) { TomaDesignTokens.ActionLabelLineHeight.toDp() } +
                24.dp
            val bandHeight = (maxHeight - headerHeight - footerHeight).coerceAtLeast(120.dp)
            // نفس ارتفاع جسم الشخصية اللي في الرئيسية بالظبط، وبحد أقصى المقاس الأصلي 448x768.
            val nativeHeight = with(density) { TomaDesignTokens.CharTalkFrameHeightPx.toDp() }
            val wantedHeight = with(density) {
                (TomaDesignTokens.CharTargetHeightPx / TomaDesignTokens.CharTalkFill).toDp()
            }
            val videoHeight = minOf(
                wantedHeight,
                nativeHeight,
                bandHeight,
                maxWidth * (TomaDesignTokens.CharTalkFrameHeightPx / TomaDesignTokens.CharTalkFrameWidthPx)
            )
            val videoWidth = videoHeight * (TomaDesignTokens.CharTalkFrameWidthPx / TomaDesignTokens.CharTalkFrameHeightPx)

            Box(
                modifier = Modifier
                    .requiredSize(width = videoWidth, height = videoHeight)
                    .align(Alignment.Center)
                    .offset(y = (headerHeight - footerHeight) / 2)
                    .graphicsLayer {
                        val p = heroProgress.value
                        alpha = p.coerceIn(0f, 1f)
                        val s = 0.94f + 0.06f * p
                        scaleX = s
                        scaleY = s
                    }
            ) {
                TomaCharacter(
                    talking = true,
                    showSoftDisc = false,
                    bobbing = false,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Foreground UI layer matching index.html + style.css (.toma-ui)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.navigationBars),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        top = TomaDesignTokens.HeadTopPadding,
                        start = TomaDesignTokens.HeadHorizontalPadding,
                        end = TomaDesignTokens.HeadHorizontalPadding
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = call.title,
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = TomaDesignTokens.CallNameFontSize,
                        lineHeight = TomaDesignTokens.CallNameLineHeight,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.sp
                    ),
                    color = TomaDesignTokens.PrimaryText,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.graphicsLayer {
                        val p = headProgress.value
                        alpha = p.coerceIn(0f, 1f)
                        translationY = (1f - p) * (-22.dp.toPx())
                    }
                )

                Spacer(modifier = Modifier.height(TomaDesignTokens.SpeakingTopMargin))

                Text(
                    text = call.subtitle,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = TomaDesignTokens.SpeakingFontSize,
                        lineHeight = TomaDesignTokens.SpeakingLineHeight,
                        fontWeight = FontWeight.Bold
                    ),
                    color = TomaDesignTokens.AccentOrange,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.graphicsLayer {
                        val p = subProgress.value
                        alpha = p.coerceIn(0f, 1f)
                        translationY = (1f - p) * (-12.dp.toPx())
                    }
                )

                Spacer(modifier = Modifier.height(TomaDesignTokens.TimerTopMargin))

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = TomaViewModel.formatDuration(call.elapsedSeconds),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = TomaDesignTokens.TimerFontSize,
                            lineHeight = TomaDesignTokens.TimerLineHeight,
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = TomaDesignTokens.TimerText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.graphicsLayer {
                            val p = subProgress.value
                            alpha = p.coerceIn(0f, 1f)
                            translationY = (1f - p) * (-8.dp.toPx())
                        }
                    )
                }
            }

            Spacer(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = TomaDesignTokens.MinSpacerHeight)
            )

            // 22-bar orange waveform above bottom action row (.toma-wave)
            CallWaveform22(
                level = call.audioLevel,
                muted = call.muted,
                modifier = Modifier
                    .width(97.dp)
                    .height(TomaDesignTokens.WaveHeight)
                    .graphicsLayer {
                        val p = waveProgress.value
                        alpha = p.coerceIn(0f, 1f)
                        translationY = (1f - p) * 16.dp.toPx()
                    }
            )

            Spacer(modifier = Modifier.height(TomaDesignTokens.WaveBottomMargin))

            // Bottom 3 circular buttons matching index.html (RTL: Speaker right, Mute center, End left)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = TomaDesignTokens.ActionsHorizontalPadding,
                        end = TomaDesignTokens.ActionsHorizontalPadding,
                        bottom = TomaDesignTokens.ActionsBottomPadding
                    ),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier.graphicsLayer {
                        val p = btn1Progress.value
                        alpha = p.coerceIn(0f, 1f)
                        translationY = (1f - p) * 34.dp.toPx()
                        val s = (0.82f + 0.18f * p).coerceAtLeast(0.82f)
                        scaleX = s
                        scaleY = s
                    }
                ) {
                    CallControlCircle(
                        icon = if (call.speakerOn) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                        label = stringResource(R.string.call_speaker),
                        contentDescription = stringResource(R.string.cd_toggle_speaker),
                        containerColor = TomaDesignTokens.Surface,
                        iconTint = if (call.speakerOn) TomaDesignTokens.AccentOrange else TomaDesignTokens.SecondaryText,
                        border = BorderStroke(1.dp, TomaDesignTokens.HairlineBorder),
                        shadowColor = TomaDesignTokens.ActionButtonShadow,
                        onClick = onToggleSpeaker,
                        testTag = "speaker_call_button"
                    )
                }

                Box(
                    modifier = Modifier.graphicsLayer {
                        val p = btn2Progress.value
                        alpha = p.coerceIn(0f, 1f)
                        translationY = (1f - p) * 34.dp.toPx()
                        val s = (0.82f + 0.18f * p).coerceAtLeast(0.82f)
                        scaleX = s
                        scaleY = s
                    }
                ) {
                    CallControlCircle(
                        icon = if (call.muted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                        label = stringResource(R.string.call_mute),
                        contentDescription = stringResource(R.string.cd_toggle_mute),
                        containerColor = if (call.muted) TomaDesignTokens.ArmedSoftSurface else TomaDesignTokens.Surface,
                        iconTint = TomaDesignTokens.AccentOrange,
                        border = if (call.muted) {
                            BorderStroke(1.5.dp, TomaDesignTokens.AccentOrange)
                        } else {
                            BorderStroke(1.dp, TomaDesignTokens.HairlineBorder)
                        },
                        shadowColor = TomaDesignTokens.ActionButtonShadow,
                        onClick = onToggleMute,
                        testTag = "mute_call_button"
                    )
                }

                Box(
                    modifier = Modifier.graphicsLayer {
                        val p = btn3Progress.value
                        alpha = p.coerceIn(0f, 1f)
                        translationY = (1f - p) * 34.dp.toPx()
                        val s = (0.82f + 0.18f * p).coerceAtLeast(0.82f)
                        scaleX = s
                        scaleY = s
                    }
                ) {
                    CallControlCircle(
                        icon = Icons.Rounded.CallEnd,
                        label = stringResource(R.string.call_end),
                        contentDescription = stringResource(R.string.cd_end_call),
                        containerColor = TomaDesignTokens.EndCallRed,
                        iconTint = TomaDesignTokens.Surface,
                        border = BorderStroke(1.dp, TomaDesignTokens.EndCallRed),
                        shadowColor = TomaDesignTokens.EndButtonShadow,
                        onClick = onEndCall,
                        testTag = "end_call_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun CallControlCircle(
    icon: ImageVector,
    label: String,
    contentDescription: String,
    containerColor: Color,
    iconTint: Color,
    border: BorderStroke,
    shadowColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        modifier = Modifier.widthIn(min = TomaDesignTokens.ActionColumnMinWidth),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(TomaDesignTokens.ActionLabelGap)
    ) {
        Surface(
            modifier = Modifier
                .size(TomaDesignTokens.ActionCircleSize)
                .shadow(
                    elevation = 10.dp,
                    shape = CircleShape,
                    ambientColor = shadowColor,
                    spotColor = shadowColor
                )
                .clip(CircleShape)
                .clickable { onClick() }
                .testTag(testTag),
            shape = CircleShape,
            color = containerColor,
            border = border
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = iconTint,
                    modifier = Modifier.size(TomaDesignTokens.ActionIconSize)
                )
            }
        }

        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = TomaDesignTokens.ActionLabelFontSize,
                lineHeight = TomaDesignTokens.ActionLabelLineHeight,
                fontWeight = FontWeight.SemiBold
            ),
            color = TomaDesignTokens.ActionLabelText,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

@Composable
private fun CallWaveform22(
    level: Float,
    muted: Boolean,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "call_wave_22")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "call_wave_phase"
    )
    // Exact 22 bar heights from index.html .toma-wave
    val baseRatios = remember {
        floatArrayOf(
            0.20f, 0.34f, 0.52f, 0.70f, 0.46f, 0.62f, 0.88f, 0.64f,
            0.48f, 0.76f, 1.00f, 0.68f, 0.50f, 0.80f, 0.58f, 0.42f,
            0.66f, 0.84f, 0.54f, 0.36f, 0.24f, 0.12f
        )
    }

    Canvas(modifier = modifier) {
        val count = baseRatios.size
        val barWidth = TomaDesignTokens.WaveBarWidth.toPx()
        val gap = TomaDesignTokens.WaveBarGap.toPx()
        val totalWidth = count * barWidth + (count - 1) * gap
        val startX = (size.width - totalWidth) / 2f
        val maxBarHeight = size.height
        val minBarHeight = barWidth
        val color = if (muted) {
            TomaDesignTokens.AccentOrange.copy(alpha = 0.28f)
        } else {
            TomaDesignTokens.AccentOrange
        }

        for (i in 0 until count) {
            val dynamic = if (muted) {
                0.12f
            } else {
                val wave = 0.58f + 0.42f * abs(sin(phase + i * 0.45f))
                (baseRatios[i] * wave * level.coerceIn(0.25f, 1f)).coerceIn(0.10f, 1f)
            }
            val barH = maxOf(minBarHeight, maxBarHeight * dynamic)
            val x = startX + i * (barWidth + gap)
            val y = (size.height - barH) / 2f
            drawRoundRect(
                color = color,
                topLeft = Offset(x, y),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}
