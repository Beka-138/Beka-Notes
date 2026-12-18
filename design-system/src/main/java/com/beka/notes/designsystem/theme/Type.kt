package com.beka.notes.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.beka.notes.designsystem.R
import com.beka.notes.domain.AppFont

private val manrope = FontFamily(
    Font(R.font.manrope_regular, FontWeight.Normal),
    Font(R.font.manrope_medium, FontWeight.Medium),
    Font(R.font.manrope_semibold, FontWeight.SemiBold),
)

private val notoSerif = FontFamily(
    Font(R.font.noto_serif_regular),
    Font(R.font.noto_serif_bold, FontWeight.Bold),
    Font(R.font.noto_serif_italic, style = FontStyle.Italic),
    Font(R.font.noto_serif_bolditalic, FontWeight.Bold, FontStyle.Italic),
)

private val robotoMono = FontFamily(Font(R.font.roboto_mono_regular))

fun fontFamily(font: AppFont): FontFamily = when (font) {
    AppFont.System -> FontFamily.Default
    AppFont.Manrope -> manrope
    AppFont.NotoSerif -> notoSerif
    AppFont.RobotoMono -> robotoMono
}

private fun FontFamily.type(size: Int, line: Int, weight: FontWeight, tracking: Double = 0.0) =
    TextStyle(
        fontFamily = this,
        fontSize = size.sp,
        lineHeight = line.sp,
        fontWeight = weight,
        letterSpacing = tracking.sp,
    )

internal fun FontFamily.notesTypography() = Typography(
    displaySmall = type(36, 43, FontWeight.Bold, -1.1),
    headlineLarge = type(30, 37, FontWeight.Bold, -0.75),
    headlineSmall = type(23, 29, FontWeight.Bold, -0.45),
    titleLarge = type(21, 26, FontWeight.Bold, -0.4),
    titleMedium = type(17, 22, FontWeight.SemiBold, -0.20),
    bodyLarge = type(17, 24, FontWeight.Normal, -0.13),
    bodyMedium = type(15, 20, FontWeight.Normal, -0.1),
    bodySmall = type(13, 18, FontWeight.Normal),
    labelLarge = type(15, 20, FontWeight.SemiBold),
    labelMedium = type(13, 18, FontWeight.Medium),
)
