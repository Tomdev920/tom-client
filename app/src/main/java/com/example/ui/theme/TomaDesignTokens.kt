package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Exact design tokens extracted from index.html & style.css (390x844 reference frame, --u = 16dp).
 */
object TomaDesignTokens {
    // Core colors
    val AccentOrange = Color(0xFFFA6400)
    val PrimaryText = Color(0xFF16181C)
    val SecondaryText = Color(0xFF6B7280)
    val EndCallRed = Color(0xFFFE3525)
    val Surface = Color(0xFFFFFFFF)

    // Supporting UI colors from style.css
    val ActionLabelText = Color(0xFF2F3336)
    val TimerText = Color(0xFFB9BDC2)
    val HairlineBorder = Color(0xFFEFEFF1)
    val NavInactive = Color(0xFF9AA0A6)
    val ArmedSoftSurface = Color(0xFFFFF4EC)

    // Shadows from style.css
    val CtaShadow = Color(0x99FA6400)
    val ActionButtonShadow = Color(0x6614141A)
    val EndButtonShadow = Color(0xBFFE3525)

    // Spacing & dimensions (--u = 16dp on 390x844 reference frame)
    val HeadTopPadding = 6.dp
    val HeadHorizontalPadding = 19.dp
    val TaglineTopMargin = 11.dp
    val SpeakingTopMargin = 13.dp
    val TimerTopMargin = 1.dp
    val MinSpacerHeight = 19.dp

    // Home CTA (.toma-cta)
    val CtaWidthFraction = 0.585f
    val CtaMinWidth = 216.dp
    val CtaMaxWidth = 300.dp
    val CtaHeight = 55.dp
    val CtaIconGap = 9.dp
    val CtaIconSize = 22.dp
    val CtaBottomMargin = 2.dp

    // Active Call Waveform (.toma-wave)
    val WaveHeight = 40.dp
    val WaveBarWidth = 2.5.dp
    val WaveBarGap = 2.dp
    val WaveBottomMargin = 10.dp

    // Active Call Action Buttons (.toma-actions / .toma-action-btn)
    val ActionsHorizontalPadding = 6.dp
    val ActionsBottomPadding = 16.dp
    val ActionColumnMinWidth = 67.dp
    val ActionLabelGap = 6.dp
    val ActionCircleSize = 58.dp
    val ActionIconSize = 25.dp

    // Character videos: native frame size in physical px, and how much of the
    // frame the body actually fills (measured from real frames of each mp4).
    const val CharIdleFramePx = 480f
    const val CharIdleFill = 0.8875f
    const val CharTalkFrameWidthPx = 448f
    const val CharTalkFrameHeightPx = 768f
    const val CharTalkFill = 0.7995f

    // زوم صندوق الفيديو: أكبر من عرض الشاشة شوية وبيتقص من الجناب/الراس/الرجل
    // من غير ما يقطع جسم الشخصية (القياس من الفريمات: الجسم 58% من العرض في idle و65% في talk).
    const val CharZoom = 1.2f

    // Shared target body height in physical px: the largest size both videos can
    // reach without upscaling = min(0.8875 * 480, 0.7995 * 768) = 426 px.
    const val CharTargetHeightPx = 426f
    // Home character is slightly smaller than the call one (426 * 0.95).
    const val CharHomeHeightPx = 405f

    // Typography sizes from style.css
    val NameFontSize = 54.sp
    val NameLineHeight = 60.sp
    val CallNameFontSize = 62.sp
    val CallNameLineHeight = 68.sp
    val TaglineFontSize = 18.sp
    val TaglineLineHeight = 25.sp
    val CtaFontSize = 21.sp
    val SpeakingFontSize = 21.sp
    val SpeakingLineHeight = 28.sp
    val TimerFontSize = 17.sp
    val TimerLineHeight = 23.sp
    val ActionLabelFontSize = 14.sp
    val ActionLabelLineHeight = 17.sp
}
