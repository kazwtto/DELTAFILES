package com.deltafiles.app.ui.theme

import androidx.compose.ui.graphics.Color

val TennaBg = Color(0xFF181724)
val TennaSurface1 = Color(0xFF201F2E)
val TennaSurface2 = Color(0xFF29283A)
val TennaSurface3 = Color(0xFF343247)
val TennaTextPrimary = Color(0xFFF2F0F7)
val TennaTextSecondary = Color(0xFFAAA7B8)
val TennaOutline = Color(0xFF3C3A4E)
val TennaPink = Color(0xFFE72E79)
val TennaYellow = Color(0xFFFFD84D)

val KrisColor = Color(0xFF18A9E8)
val SusieColor = Color(0xFFF076D2)
val RalseiColor = Color(0xFFB5F51A)
val NoelleColor = Color(0xFFFFE66B)

fun accentColor(name: String): Color = when (name) {
    "pink" -> Color(0xFFE72E79)
    "cyan" -> Color(0xFF28C7F7)
    "green" -> Color(0xFF9FEA43)
    "purple" -> Color(0xFFB792FF)
    "orange" -> Color(0xFFFF9A3D)
    else -> TennaYellow
}
