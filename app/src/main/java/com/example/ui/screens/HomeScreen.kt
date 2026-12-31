package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.TomaUiState
import com.example.ui.components.TomaCharacter
import com.example.ui.theme.TomaDesignTokens
import com.example.ui.theme.TomaSuccess
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    state: TomaUiState,
    onToggleReceive: () -> Unit,
    onSimulateCall: () -> Unit,
    onDirectCall: () -> Unit,
    modifier: Modifier = Modifier
) {
    val titleProgress = remember { Animatable(0f) }
    val heroProgress = remember { Animatable(0f) }
    val subtitleProgress = remember { Animatable(0f) }
    val callBtnProgress = remember { Animatable(0f) }
    val ctaProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        val easeOutExpo = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
        launch {
            titleProgress.animateTo(1f, tween(durationMillis = 720, easing = easeOutExpo))
        }
        launch {
            delay(130)
            heroProgress.animateTo(1f, tween(durationMillis = 820, easing = easeOutExpo))
        }
        launch {
            delay(220)
            subtitleProgress.animateTo(1f, tween(durationMillis = 640, easing = easeOutExpo))
        }
        launch {
            delay(320)
            callBtnProgress.animateTo(
                1f,
                spring(dampingRatio = 0.72f, stiffness = 185f)
            )
        }
        launch {
            delay(440)
            ctaProgress.animateTo(
                1f,
                spring(dampingRatio = 0.80f, stiffness = 180f)
            )
        }
    }

    val dotPulse = rememberInfiniteTransition(label = "status_pulse")
    val pulseAlpha by dotPulse.animateFloat(
        initialValue = 1f,
        targetValue = if (state.armed) 0.45f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot_alpha"
    )
    val dotColor by animateColorAsState(
        targetValue = if (state.serviceError.isNotEmpty()) TomaDesignTokens.AccentOrange else TomaSuccess,
        label = "dot_color"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TomaDesignTokens.Surface)
    ) {
        // Background layer: full-bleed 1:1 high-res white-bg character video
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
        ) {
            // مقاس الشخصية: نفس ارتفاع جسمها في شاشة المكالمة، وأصغر شوية.
            // الفيديو الأصلي 480x480 بكسل — عمره ما بيتعرض أكبر من كده (بدون أبسكيل).
            val density = LocalDensity.current
            val nativeSide = with(density) { TomaDesignTokens.CharIdleFramePx.toDp() }
            val wantedSide = with(density) {
                (TomaDesignTokens.CharHomeHeightPx / TomaDesignTokens.CharIdleFill).toDp()
            }
            val videoSize = minOf(wantedSide, nativeSide, maxWidth, maxHeight * 0.92f)

            Box(
                modifier = Modifier
                    .requiredSize(videoSize)
                    .align(Alignment.Center)
                    .graphicsLayer {
                        val p = heroProgress.value
                        alpha = p.coerceIn(0f, 1f)
                        translationY = (1f - p) * 22.dp.toPx()
                        val s = 0.93f + 0.07f * p
                        scaleX = s
                        scaleY = s
                    }
            ) {
                TomaCharacter(
                    talking = false,
                    showSoftDisc = false,
                    bobbing = false,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Foreground UI layer matching home.jpg + index.html + style.css
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        top = TomaDesignTokens.HeadTopPadding,
                        start = 6.dp,
                        end = 6.dp
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = TomaDesignTokens.HeadHorizontalPadding),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = state.activeCall.title,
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
                            val p = titleProgress.value
                            alpha = p.coerceIn(0f, 1f)
                            translationY = (1f - p) * (-24.dp.toPx())
                            val s = 0.94f + 0.06f * p
                            scaleX = s
                            scaleY = s
                        }
                    )

                    Spacer(modifier = Modifier.height(TomaDesignTokens.TaglineTopMargin))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.graphicsLayer {
                            val p = subtitleProgress.value
                            alpha = p.coerceIn(0f, 1f)
                            translationY = (1f - p) * (-12.dp.toPx())
                        }
                    ) {
                        Text(
                            text = state.serviceStatusText,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = TomaDesignTokens.TaglineFontSize,
                                lineHeight = TomaDesignTokens.TaglineLineHeight,
                                fontWeight = FontWeight.Medium
                            ),
                            color = TomaDesignTokens.SecondaryText,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                        if (state.armed || state.serviceError.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .alpha(pulseAlpha)
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                        }
                    }
                }

                // Subtle corner simulate-call action on TopStart (top-right in RTL) preserving real callback & testTag
                IconButton(
                    onClick = onSimulateCall,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .graphicsLayer {
                            alpha = subtitleProgress.value.coerceIn(0f, 1f)
                        }
                        .testTag("simulate_call_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.NotificationsActive,
                        contentDescription = stringResource(R.string.action_simulate_call),
                        tint = TomaDesignTokens.TimerText.copy(alpha = 0.65f),
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Orange circular Call Tom button dropping smoothly from top-left (Alignment.TopEnd in RTL)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 6.dp)
                        .minimumInteractiveComponentSize()
                        .graphicsLayer {
                            val p = callBtnProgress.value
                            alpha = p.coerceIn(0f, 1f)
                            translationY = (1f - p) * (-54.dp.toPx())
                            val s = (0.70f + 0.30f * p).coerceAtLeast(0.70f)
                            scaleX = s
                            scaleY = s
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        onClick = onDirectCall,
                        modifier = Modifier
                            .size(48.dp)
                            .shadow(
                                elevation = 10.dp,
                                shape = CircleShape,
                                ambientColor = TomaDesignTokens.CtaShadow,
                                spotColor = TomaDesignTokens.CtaShadow
                            )
                            .testTag("direct_call_button"),
                        shape = CircleShape,
                        color = TomaDesignTokens.AccentOrange,
                        contentColor = TomaDesignTokens.Surface
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Call,
                                contentDescription = stringResource(R.string.action_direct_call),
                                tint = TomaDesignTokens.Surface,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            Spacer(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = TomaDesignTokens.MinSpacerHeight)
            )

            // Single primary orange CTA pill (.toma-cta) matching home.jpg
            val btnContainer by animateColorAsState(
                targetValue = if (state.armed) TomaDesignTokens.Surface else TomaDesignTokens.AccentOrange,
                animationSpec = tween(240),
                label = "cta_container"
            )
            val btnContent by animateColorAsState(
                targetValue = if (state.armed) TomaDesignTokens.PrimaryText else TomaDesignTokens.Surface,
                animationSpec = tween(240),
                label = "cta_content"
            )
            val btnBorder = if (state.armed) BorderStroke(2.dp, TomaDesignTokens.AccentOrange) else null

            Button(
                onClick = onToggleReceive,
                modifier = Modifier
                    .fillMaxWidth(TomaDesignTokens.CtaWidthFraction)
                    .widthIn(
                        min = TomaDesignTokens.CtaMinWidth,
                        max = TomaDesignTokens.CtaMaxWidth
                    )
                    .height(TomaDesignTokens.CtaHeight)
                    .graphicsLayer {
                        val p = ctaProgress.value
                        alpha = p.coerceIn(0f, 1f)
                        translationY = (1f - p) * 42.dp.toPx()
                        val s = 0.92f + 0.08f * p
                        scaleX = s
                        scaleY = s
                    }
                    .then(
                        if (!state.armed) {
                            Modifier.shadow(
                                elevation = 14.dp,
                                shape = RoundedCornerShape(999.dp),
                                ambientColor = TomaDesignTokens.CtaShadow,
                                spotColor = TomaDesignTokens.CtaShadow
                            )
                        } else {
                            Modifier
                        }
                    )
                    .testTag("toggle_receive_button"),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = btnContainer,
                    contentColor = btnContent,
                    disabledContainerColor = TomaDesignTokens.HairlineBorder,
                    disabledContentColor = TomaDesignTokens.PrimaryText
                ),
                border = btnBorder,
                contentPadding = PaddingValues(horizontal = 16.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(TomaDesignTokens.CtaIconGap)
                ) {
                    CtaCirclePhoneIcon(
                        color = btnContent,
                        modifier = Modifier.size(TomaDesignTokens.CtaIconSize)
                    )
                    Text(
                        text = if (state.armed) stringResource(R.string.action_disable_receive)
                        else stringResource(R.string.action_enable_receive),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = TomaDesignTokens.CtaFontSize,
                            lineHeight = TomaDesignTokens.CtaFontSize,
                            fontWeight = FontWeight.ExtraBold,
                            color = btnContent
                        ),
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun CtaCirclePhoneIcon(
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 1.6.dp.toPx()
            drawCircle(
                color = color,
                radius = (size.minDimension - strokePx) / 2f,
                style = Stroke(width = strokePx)
            )
        }
        Icon(
            imageVector = Icons.Outlined.Call,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(12.dp)
        )
    }
}
