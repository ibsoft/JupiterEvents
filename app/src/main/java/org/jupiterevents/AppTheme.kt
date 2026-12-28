package org.jupiterevents

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Same system sans-serif family and 15 px / 1.45 rhythm as the bundled first page.
private fun pageText(size:Float,weight:FontWeight=FontWeight.Normal)=TextStyle(
 fontFamily=FontFamily.SansSerif,fontWeight=weight,fontSize=size.sp,
 lineHeight=(size*1.45f).sp,letterSpacing=0.sp
)
internal val JupiterTypography=Typography(
 headlineLarge=pageText(24f,FontWeight.Bold),headlineMedium=pageText(20f,FontWeight.Bold),headlineSmall=pageText(17f,FontWeight.Bold),
 titleLarge=pageText(17f,FontWeight.Bold),titleMedium=pageText(16.5f,FontWeight.Bold),titleSmall=pageText(15f,FontWeight.Bold),
 bodyLarge=pageText(15f),bodyMedium=pageText(15f),bodySmall=pageText(12f),
 labelLarge=pageText(13f),labelMedium=pageText(12f),labelSmall=pageText(11f)
)
