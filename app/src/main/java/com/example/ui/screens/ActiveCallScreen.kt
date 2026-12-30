package com.example.ui.screens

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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.ActiveCallUi
import com.example.ui.TomaViewModel
import com.example.ui.components.TomaCharacter
import com.example.ui.theme.TomaSpecActionLabelGrey
import com.example.ui.theme.TomaSpecBackground
import com.example.ui.theme.TomaSpecCircleShadow
import com.example.ui.theme.TomaSpecHangUpRed
import com.example.ui.theme.TomaSpecHangUpShadow
import com.example.ui.theme.TomaSpecOrange
import com.example.ui.theme.TomaSpecTimerGrey
import com.example.ui.theme.TomaSpecTitleInk

@Composable
fun ActiveCallScreen(
    call: ActiveCallUi,
    onToggleSpeaker: () -> Unit,
    onToggleMute: () -> Unit,
    onEndCall: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(TomaSpecBackground)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .clipToBounds()
    ) {
        val videoWidth = maxWidth * 1.0245f
        val videoHeight = 685.8.dp

        // Hero video layer (back): width = 1.0245 x screen width, height = 685.8dp, top 70.4dp
        TomaCharacter(
            talking = call.talking && !call.muted,
            showSoftDisc = false,
            bobbing = true,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 70.4.dp)
                .requiredSize(width = videoWidth, height = videoHeight)
        )

        // Header block layer (front, top)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(top = 7.dp, start = 20.dp, end = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = call.title,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 52.sp,
                    lineHeight = 56.sp,
                    fontWeight = FontWeight.Black
                ),
                color = TomaSpecTitleInk,
                textAlign = TextAlign.Center,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(11.7.dp))

            Text(
                text = call.subtitle,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 21.7.sp,
                    lineHeight = 29.3.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = TomaSpecOrange,
                textAlign = TextAlign.Center,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(2.3.dp))

            Text(
                text = TomaViewModel.formatDuration(call.elapsedSeconds),
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 17.5.sp,
                    lineHeight = 23.7.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum"
                ),
                color = TomaSpecTimerGrey,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }

        // Bottom controls layer (front, bottom): waveform + 3 circular action items
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ActiveCallWaveform(
                level = call.audioLevel,
                muted = call.muted,
                modifier = Modifier
                    .width(82.3.dp)
                    .height(41.7.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Action row height = 101.4dp including 16.7dp bottom padding.
            // RTL order (matching the design): first child = visual RIGHT (سماعة), centre = كتم,
            // last child = visual LEFT (إنهاء, red).
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(101.4.dp)
                    .padding(bottom = 16.7.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Visual RIGHT: سماعة
                CallControlItem(
                    icon = if (call.speakerOn) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                    label = stringResource(R.string.call_speaker),
                    contentDescription = stringResource(R.string.cd_toggle_speaker),
                    highlighted = call.speakerOn,
                    onClick = onToggleSpeaker,
                    testTag = "speaker_call_button",
                    modifier = Modifier.weight(1f)
                )

                // Visual CENTRE: كتم
                CallControlItem(
                    icon = if (call.muted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                    label = stringResource(R.string.call_mute),
                    contentDescription = stringResource(R.string.cd_toggle_mute),
                    highlighted = call.muted,
                    onClick = onToggleMute,
                    testTag = "mute_call_button",
                    modifier = Modifier.weight(1f)
                )

                // Visual LEFT: إنهاء (red)
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.8.dp)
                            .shadow(
                                elevation = 10.dp,
                                shape = CircleShape,
                                ambientColor = TomaSpecHangUpShadow,
                                spotColor = TomaSpecHangUpShadow
                            )
                            .clip(CircleShape)
                            .background(TomaSpecHangUpRed)
                            .clickable { onEndCall() }
                            .testTag("end_call_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CallEnd,
                            contentDescription = stringResource(R.string.cd_end_call),
                            tint = Color.White,
                            modifier = Modifier.size(37.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.4.dp))

                    Text(
                        text = stringResource(R.string.call_end),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.6.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = TomaSpecActionLabelGrey,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun CallControlItem(
    icon: ImageVector,
    label: String,
    contentDescription: String,
    highlighted: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier
                .size(60.8.dp)
                .shadow(
                    elevation = 12.dp,
                    shape = CircleShape,
                    ambientColor = TomaSpecCircleShadow,
                    spotColor = TomaSpecCircleShadow
                )
                .clip(CircleShape)
                .clickable { onClick() }
                .testTag(testTag),
            shape = CircleShape,
            color = TomaSpecBackground,
            border = if (highlighted) BorderStroke(1.5.dp, TomaSpecOrange) else null
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = TomaSpecOrange,
                    modifier = Modifier.size(26.2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.4.dp))

        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.6.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = TomaSpecActionLabelGrey,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

/**
 * 22-bar rounded orange waveform matching image-d7151991.jpg and spec measurements.
 * Bar heights (dp, right to left):
 * 8.3, 14.3, 21.5, 28.6, 19.1, 26.2, 37.0, 26.2, 20.3, 32.2, 41.7,
 * 28.6, 20.3, 33.4, 23.9, 17.9, 27.4, 34.6, 22.7, 15.5, 9.5, 4.8
 */
@Composable
private fun ActiveCallWaveform(
    level: Float,
    muted: Boolean,
    modifier: Modifier = Modifier
) {
    // Static waveform drawn exactly like the design reference (heights in dp, right to left).
    // `level` stays in the signature for the existing call logic; the design shows a still wave.
    val barHeightsDp = remember {
        floatArrayOf(
            8.3f, 14.3f, 21.5f, 28.6f, 19.1f, 26.2f, 37.0f, 26.2f, 20.3f, 32.2f, 41.7f,
            28.6f, 20.3f, 33.4f, 23.9f, 17.9f, 27.4f, 34.6f, 22.7f, 15.5f, 9.5f, 4.8f
        ).reversedArray()
    }

    Canvas(modifier = modifier) {
        val count = barHeightsDp.size
        val barWidth = 2.4.dp.toPx()
        val gap = 1.2.dp.toPx()
        val totalWidth = count * barWidth + (count - 1) * gap
        val startX = (size.width - totalWidth) / 2f
        val color = if (muted) TomaSpecOrange.copy(alpha = 0.28f) else TomaSpecOrange
        val corner = CornerRadius(barWidth / 2f, barWidth / 2f)

        for (i in 0 until count) {
            val barH = barHeightsDp[i].dp.toPx().coerceAtMost(size.height)
            val x = startX + i * (barWidth + gap)
            val y = (size.height - barH) / 2f
            drawRoundRect(
                color = color,
                topLeft = Offset(x, y),
                size = Size(barWidth, barH),
                cornerRadius = corner
            )
        }
    }
}
