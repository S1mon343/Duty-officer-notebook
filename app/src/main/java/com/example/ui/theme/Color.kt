package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Shared Brand / Operational Accents
val SignalCrimson = Color(0xFFDC2626)
val SignalCrimsonLight = Color(0xFFEF4444)
val SignalCrimsonDeep = Color(0xFF991B1B)
val AmberBadge = Color(0xFFF59E0B)

// Light Editorial Theme Tokens
val LightBgBody = Color(0xFFF1F5F9)
val LightBgCard = Color(0xFFFFFFFF)
val LightBgSubtle = Color(0xFFF8FAFC)
val LightBgInset = Color(0xFFE2E8F0)
val LightTextMain = Color(0xFF0F172A)
val LightTextMuted = Color(0xFF52627A)
val LightBorder = Color(0xFFCBD5E1)
val LightBorderSubtle = Color(0xFFE2E8F0)
val LightHeaderBg = Color(0xFF0F172A)
val LightHeaderText = Color(0xFFFFFFFF)

val LightAlertBg = Color(0xFFFEE2E2)
val LightAlertBorder = Color(0xFFDC2626)
val LightAlertText = Color(0xFF991B1B)

val LightWarningBg = Color(0xFFFEF3C7)
val LightWarningBorder = Color(0xFFD97706)
val LightWarningText = Color(0xFF92400E)

val LightInfoBg = Color(0xFFDBEAFE)
val LightInfoBorder = Color(0xFF2563EB)
val LightInfoText = Color(0xFF1E40AF)

val LightSuccessBg = Color(0xFFDCFCE7)
val LightSuccessBorder = Color(0xFF16A34A)
val LightSuccessText = Color(0xFF166534)

// Sepia Book Theme Tokens
val SepiaBgBody = Color(0xFFF4ECE1)
val SepiaBgCard = Color(0xFFFDFBF7)
val SepiaBgSubtle = Color(0xFFF5EEDF)
val SepiaBgInset = Color(0xFFEBDCC9)
val SepiaTextMain = Color(0xFF2D261E)
val SepiaTextMuted = Color(0xFF6B6055)
val SepiaBorder = Color(0xFFDFCFBC)
val SepiaBorderSubtle = Color(0xFFEADFCE)
val SepiaHeaderBg = Color(0xFF2D2218)
val SepiaHeaderText = Color(0xFFFDFBF7)

val SepiaAlertBg = Color(0xFFF8DEDB)
val SepiaAlertBorder = Color(0xFFC23829)
val SepiaAlertText = Color(0xFF7F1D1D)

// Dark Ops Theme Tokens
val DarkBgBody = Color(0xFF0B0F17)
val DarkBgCard = Color(0xFF172033)
val DarkBgSubtle = Color(0xFF111827)
val DarkBgInset = Color(0xFF1E293B)
val DarkTextMain = Color(0xFFF1F5F9)
val DarkTextMuted = Color(0xFF94A3B8)
val DarkBorder = Color(0xFF334155)
val DarkBorderSubtle = Color(0xFF1E293B)
val DarkHeaderBg = Color(0xFF030712)
val DarkHeaderText = Color(0xFFF8FAFC)

val DarkAlertBg = Color(0xFF451010)
val DarkAlertBorder = Color(0xFFEF4444)
val DarkAlertText = Color(0xFFFCA5A5)

val DarkWarningBg = Color(0xFF452408)
val DarkWarningBorder = Color(0xFFF59E0B)
val DarkWarningText = Color(0xFFFCD34D)

val DarkInfoBg = Color(0xFF172554)
val DarkInfoBorder = Color(0xFF3B82F6)
val DarkInfoText = Color(0xFF93C5FD)

val DarkSuccessBg = Color(0xFF052E16)
val DarkSuccessBorder = Color(0xFF22C55E)
val DarkSuccessText = Color(0xFF86EFAC)

// Tactical Template Terminal Surface (consistent dark code card across themes)
val TemplateBg = Color(0xFF0F172A)
val TemplateBarBg = Color(0xFF1E293B)
val TemplateBorder = Color(0xFF334155)
val TemplateText = Color(0xFFE2E8F0)
val TemplateButtonBg = Color(0xFF334155)

@Immutable
data class HandbookColors(
    val bodyBg: Color,
    val cardBg: Color,
    val subtleBg: Color,
    val insetBg: Color,
    val textMain: Color,
    val textMuted: Color,
    val border: Color,
    val borderSubtle: Color,
    val headerBg: Color,
    val headerText: Color,
    val headerActionBg: Color,
    val headerActionBorder: Color,
    val accentRed: Color,
    val accentAmber: Color,
    val accentBlue: Color,
    val accentGreen: Color,
    val alertBg: Color,
    val alertBorder: Color,
    val alertText: Color,
    val warningBg: Color,
    val warningBorder: Color,
    val warningText: Color,
    val infoBg: Color,
    val infoBorder: Color,
    val infoText: Color,
    val successBg: Color,
    val successBorder: Color,
    val successText: Color,
    val templateBg: Color,
    val templateBarBg: Color,
    val templateBorder: Color,
    val templateText: Color,
    val templateButtonBg: Color,
    val isDark: Boolean,
)

val LightHandbookColors = HandbookColors(
    bodyBg = LightBgBody,
    cardBg = LightBgCard,
    subtleBg = LightBgSubtle,
    insetBg = LightBgInset,
    textMain = LightTextMain,
    textMuted = LightTextMuted,
    border = LightBorder,
    borderSubtle = LightBorderSubtle,
    headerBg = LightHeaderBg,
    headerText = LightHeaderText,
    headerActionBg = Color(0x1AFFFFFF),
    headerActionBorder = Color(0x2EFFFFFF),
    accentRed = SignalCrimson,
    accentAmber = LightWarningBorder,
    accentBlue = LightInfoBorder,
    accentGreen = LightSuccessBorder,
    alertBg = LightAlertBg,
    alertBorder = LightAlertBorder,
    alertText = LightAlertText,
    warningBg = LightWarningBg,
    warningBorder = LightWarningBorder,
    warningText = LightWarningText,
    infoBg = LightInfoBg,
    infoBorder = LightInfoBorder,
    infoText = LightInfoText,
    successBg = LightSuccessBg,
    successBorder = LightSuccessBorder,
    successText = LightSuccessText,
    templateBg = TemplateBg,
    templateBarBg = TemplateBarBg,
    templateBorder = TemplateBorder,
    templateText = TemplateText,
    templateButtonBg = TemplateButtonBg,
    isDark = false,
)

val SepiaHandbookColors = HandbookColors(
    bodyBg = SepiaBgBody,
    cardBg = SepiaBgCard,
    subtleBg = SepiaBgSubtle,
    insetBg = SepiaBgInset,
    textMain = SepiaTextMain,
    textMuted = SepiaTextMuted,
    border = SepiaBorder,
    borderSubtle = SepiaBorderSubtle,
    headerBg = SepiaHeaderBg,
    headerText = SepiaHeaderText,
    headerActionBg = Color(0x1AFFFFFF),
    headerActionBorder = Color(0x2EFFFFFF),
    accentRed = SepiaAlertBorder,
    accentAmber = LightWarningBorder,
    accentBlue = LightInfoBorder,
    accentGreen = LightSuccessBorder,
    alertBg = SepiaAlertBg,
    alertBorder = SepiaAlertBorder,
    alertText = SepiaAlertText,
    warningBg = LightWarningBg,
    warningBorder = LightWarningBorder,
    warningText = LightWarningText,
    infoBg = LightInfoBg,
    infoBorder = LightInfoBorder,
    infoText = LightInfoText,
    successBg = LightSuccessBg,
    successBorder = LightSuccessBorder,
    successText = LightSuccessText,
    templateBg = TemplateBg,
    templateBarBg = TemplateBarBg,
    templateBorder = TemplateBorder,
    templateText = TemplateText,
    templateButtonBg = TemplateButtonBg,
    isDark = false,
)

val DarkHandbookColors = HandbookColors(
    bodyBg = DarkBgBody,
    cardBg = DarkBgCard,
    subtleBg = DarkBgSubtle,
    insetBg = DarkBgInset,
    textMain = DarkTextMain,
    textMuted = DarkTextMuted,
    border = DarkBorder,
    borderSubtle = DarkBorderSubtle,
    headerBg = DarkHeaderBg,
    headerText = DarkHeaderText,
    headerActionBg = Color(0x1FFFFFFF),
    headerActionBorder = Color(0x33FFFFFF),
    accentRed = SignalCrimsonLight,
    accentAmber = DarkWarningBorder,
    accentBlue = DarkInfoBorder,
    accentGreen = DarkSuccessBorder,
    alertBg = DarkAlertBg,
    alertBorder = DarkAlertBorder,
    alertText = DarkAlertText,
    warningBg = DarkWarningBg,
    warningBorder = DarkWarningBorder,
    warningText = DarkWarningText,
    infoBg = DarkInfoBg,
    infoBorder = DarkInfoBorder,
    infoText = DarkInfoText,
    successBg = DarkSuccessBg,
    successBorder = DarkSuccessBorder,
    successText = DarkSuccessText,
    templateBg = Color(0xFF0A101D),
    templateBarBg = Color(0xFF162033),
    templateBorder = DarkBorder,
    templateText = TemplateText,
    templateButtonBg = Color(0xFF28354D),
    isDark = true,
)
