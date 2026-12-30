package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.TomaUiState
import com.example.ui.components.TomaCharacter
import com.example.ui.theme.TomaSpecBackground
import com.example.ui.theme.TomaSpecHangUpRed
import com.example.ui.theme.TomaSpecOrange
import com.example.ui.theme.TomaSpecOrangeShadow
import com.example.ui.theme.TomaSpecTaglineGrey
import com.example.ui.theme.TomaSpecTitleInk

@Composable
fun HomeScreen(
    state: TomaUiState,
    onToggleReceive: () -> Unit,
    onSimulateCall: () -> Unit,
    onDirectCall: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    val btnContainer = if (state.armed) TomaSpecBackground else TomaSpecOrange
    val btnContent = if (state.armed) TomaSpecTitleInk else Color.White
    val btnBorder = if (state.armed) BorderStroke(2.dp, TomaSpecOrange) else null
    val taglineColor = if (state.serviceError.isNotEmpty()) TomaSpecHangUpRed else TomaSpecTaglineGrey

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(TomaSpecBackground)
    ) {
        val viewportWidth = maxWidth
        val viewportHeight = maxHeight
        val heroSide = viewportWidth * 1.5596f
        val heroTop = 96.6.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .background(TomaSpecBackground)
        ) {
            // Primary full-viewport Home design matching image-430f0737.jpg
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(viewportHeight)
                    .background(TomaSpecBackground)
                    .clipToBounds()
            ) {
                // Hero video layer (back): square, 1.5596 x screen width, top at 11.45% of screen height
                TomaCharacter(
                    talking = false,
                    showSoftDisc = false,
                    bobbing = true,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = heroTop)
                        .requiredSize(heroSide)
                )

                // Title & tagline layer (front, top)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(top = 7.dp, start = 20.dp, end = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.home_title),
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
                        text = state.serviceStatusText,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 18.7.sp,
                            lineHeight = 26.2.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = taglineColor,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }

                // Primary CTA button layer (front, bottom)
                Button(
                    onClick = onToggleReceive,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 2.5.dp)
                        .width(227.8.dp)
                        .height(57.2.dp)
                        .then(
                            if (!state.armed) {
                                Modifier.shadow(
                                    elevation = 16.dp,
                                    shape = RoundedCornerShape(28.6.dp),
                                    ambientColor = TomaSpecOrangeShadow,
                                    spotColor = TomaSpecOrangeShadow
                                )
                            } else {
                                Modifier
                            }
                        )
                        .testTag("toggle_receive_button"),
                    shape = RoundedCornerShape(28.6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = btnContainer,
                        contentColor = btnContent,
                        disabledContainerColor = TomaSpecTaglineGrey,
                        disabledContentColor = Color.White
                    ),
                    border = btnBorder,
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 0.dp
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    // RTL Row: first child sits on the visual RIGHT (icon), second on the visual LEFT (label)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(23.9.dp)
                                .border(
                                    width = 1.6.dp,
                                    color = btnContent,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Phone,
                                contentDescription = null,
                                tint = btnContent,
                                modifier = Modifier.size(14.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(9.5.dp))

                        Text(
                            text = if (state.armed) {
                                stringResource(R.string.action_disable_receive)
                            } else {
                                stringResource(R.string.action_enable_receive)
                            },
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 24.2.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = btnContent
                            ),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            // Secondary quick actions placed below the initial viewport fold so the Home screen
            // matches image-430f0737.jpg while keeping both controls real, accessible, and tagged.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TomaSpecBackground)
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.action_simulate_call),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    ),
                    color = TomaSpecTaglineGrey,
                    modifier = Modifier
                        .clip(RoundedCornerShape(28.6.dp))
                        .clickable { onSimulateCall() }
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                        .testTag("simulate_call_button")
                )

                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(TomaSpecTaglineGrey.copy(alpha = 0.35f))
                )

                OutlinedButton(
                    onClick = onDirectCall,
                    modifier = Modifier
                        .height(44.dp)
                        .testTag("direct_call_button"),
                    shape = RoundedCornerShape(28.6.dp),
                    border = BorderStroke(1.5.dp, TomaSpecOrange),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TomaSpecOrange)
                ) {
                    Text(
                        text = stringResource(R.string.action_direct_call),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    )
                }
            }
        }
    }
}
