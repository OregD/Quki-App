package com.prototype001.app.ui.core

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.prototype001.app.R

val fontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs,
)

val FrauncesFont = GoogleFont("Fraunces")
val NunitoFont = GoogleFont("Nunito")

val PrimaryFontFamily = FontFamily(
    Font(resId = R.font.fraunces, weight = FontWeight.Normal),
    Font(resId = R.font.fraunces, weight = FontWeight.Medium),
    Font(resId = R.font.fraunces, weight = FontWeight.SemiBold),
    Font(resId = R.font.fraunces, weight = FontWeight.Bold),
    Font(googleFont = FrauncesFont, fontProvider = fontProvider, weight = FontWeight.Normal),
    Font(googleFont = FrauncesFont, fontProvider = fontProvider, weight = FontWeight.Medium),
    Font(googleFont = FrauncesFont, fontProvider = fontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = FrauncesFont, fontProvider = fontProvider, weight = FontWeight.Bold),
)

val SecondaryFontFamily = FontFamily(
    Font(resId = R.font.nunito, weight = FontWeight.Normal),
    Font(resId = R.font.nunito, weight = FontWeight.Medium),
    Font(resId = R.font.nunito, weight = FontWeight.SemiBold),
    Font(resId = R.font.nunito, weight = FontWeight.Bold),
    Font(googleFont = NunitoFont, fontProvider = fontProvider, weight = FontWeight.Normal),
    Font(googleFont = NunitoFont, fontProvider = fontProvider, weight = FontWeight.Medium),
    Font(googleFont = NunitoFont, fontProvider = fontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = NunitoFont, fontProvider = fontProvider, weight = FontWeight.Bold),
)

val GradeOneTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = PrimaryFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 40.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = PrimaryFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = PrimaryFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 28.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = PrimaryFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = PrimaryFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 18.sp,
        lineHeight = 24.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = SecondaryFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 24.sp,
        lineHeight = 32.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = SecondaryFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = SecondaryFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = SecondaryFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 20.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = SecondaryFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = SecondaryFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
    ),
)