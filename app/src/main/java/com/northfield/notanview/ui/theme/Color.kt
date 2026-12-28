package com.northfield.notanview.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

val FieldPaperBackground = Color(0xFFF2F0EC)
val FieldPaperContainer = Color(0xFFECE9E2)
val FieldPaperContainerHigh = Color(0xFFE2DDD4)
val FieldPaperVariant = Color(0xFFD9D4C8)
val FieldInk = Color(0xFF151815)
val FieldInkMuted = Color(0xFF434942)
val VerdigrisPrimary = Color(0xFF2D5A4C)
val VerdigrisContainer = Color(0xFFCFE3DB)
val OnVerdigrisContainer = Color(0xFF0F2921)
val BurntOchreSecondary = Color(0xFF8A4F16)
val BurntOchreContainer = Color(0xFFF7DFC4)
val OnBurntOchreContainer = Color(0xFF381D04)
val SunOchreAccent = Color(0xFFD48C46)
val OnSunOchreAccent = Color(0xFF1D1206)
val FieldErrorLight = Color(0xFFA62626)
val FieldOutlineLight = Color(0xFF6F756C)
val FieldOutlineVariantLight = Color(0xFFC9C4BA)

val CharcoalBackground = Color(0xFF121412)
val CharcoalContainer = Color(0xFF1B1E1B)
val CharcoalContainerHigh = Color(0xFF242824)
val CharcoalVariant = Color(0xFF2C312C)
val ChalkInk = Color(0xFFF2F0EC)
val ChalkInkMuted = Color(0xFFC2C7BE)
val CeladonPrimaryDark = Color(0xFF7BC4AC)
val OnCeladonDark = Color(0xFF09241B)
val CeladonContainerDark = Color(0xFF2D5A4C)
val OnCeladonContainerDark = Color(0xFFE3F4EE)
val OchreSecondaryDark = Color(0xFFD48C46)
val OnOchreDark = Color(0xFF231403)
val OchreContainerDark = Color(0xFF4B3014)
val OnOchreContainerDark = Color(0xFFF9DFC2)
val FieldErrorDark = Color(0xFFF28B82)
val OnFieldErrorDark = Color(0xFF3B0907)
val CharcoalOutline = Color(0xFF8B9188)
val CharcoalOutlineVariant = Color(0xFF3B413B)

val NotanLightColorScheme = lightColorScheme(
    primary = VerdigrisPrimary,
    onPrimary = Color.White,
    primaryContainer = VerdigrisContainer,
    onPrimaryContainer = OnVerdigrisContainer,
    secondary = BurntOchreSecondary,
    onSecondary = Color.White,
    secondaryContainer = BurntOchreContainer,
    onSecondaryContainer = OnBurntOchreContainer,
    tertiary = SunOchreAccent,
    onTertiary = OnSunOchreAccent,
    background = FieldPaperBackground,
    onBackground = FieldInk,
    surface = FieldPaperBackground,
    onSurface = FieldInk,
    surfaceVariant = FieldPaperVariant,
    onSurfaceVariant = FieldInkMuted,
    surfaceContainer = FieldPaperContainer,
    surfaceContainerHigh = FieldPaperContainerHigh,
    error = FieldErrorLight,
    onError = Color.White,
    outline = FieldOutlineLight,
    outlineVariant = FieldOutlineVariantLight,
)

val NotanDarkColorScheme = darkColorScheme(
    primary = CeladonPrimaryDark,
    onPrimary = OnCeladonDark,
    primaryContainer = CeladonContainerDark,
    onPrimaryContainer = OnCeladonContainerDark,
    secondary = OchreSecondaryDark,
    onSecondary = OnOchreDark,
    secondaryContainer = OchreContainerDark,
    onSecondaryContainer = OnOchreContainerDark,
    tertiary = OchreSecondaryDark,
    onTertiary = OnOchreDark,
    background = CharcoalBackground,
    onBackground = ChalkInk,
    surface = CharcoalBackground,
    onSurface = ChalkInk,
    surfaceVariant = CharcoalVariant,
    onSurfaceVariant = ChalkInkMuted,
    surfaceContainer = CharcoalContainer,
    surfaceContainerHigh = CharcoalContainerHigh,
    error = FieldErrorDark,
    onError = OnFieldErrorDark,
    outline = CharcoalOutline,
    outlineVariant = CharcoalOutlineVariant,
)
