package com.deltafiles.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.deltafiles.app.R

private val PixelOperator = FontFamily(
    Font(R.font.pixel_operator, FontWeight.Normal),
    Font(R.font.pixel_operator_bold, FontWeight.Bold)
)

private val PixelOperatorMono = FontFamily(
    Font(R.font.pixel_operator_mono, FontWeight.Normal),
    Font(R.font.pixel_operator_mono_bold, FontWeight.Bold)
)

val TennaTypography = Typography(
    bodyLarge = TextStyle(fontFamily = PixelOperator, fontSize = 16.sp, lineHeight = 20.sp),
    bodyMedium = TextStyle(fontFamily = PixelOperator, fontSize = 14.sp, lineHeight = 18.sp),
    bodySmall = TextStyle(fontFamily = PixelOperator, fontSize = 12.sp, lineHeight = 16.sp),
    titleLarge = TextStyle(fontFamily = PixelOperator, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontFamily = PixelOperator, fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 22.sp),
    titleSmall = TextStyle(fontFamily = PixelOperator, fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontFamily = PixelOperatorMono, fontWeight = FontWeight.Bold, fontSize = 13.sp),
    labelMedium = TextStyle(fontFamily = PixelOperatorMono, fontSize = 11.sp),
    labelSmall = TextStyle(fontFamily = PixelOperatorMono, fontSize = 10.sp)
)
