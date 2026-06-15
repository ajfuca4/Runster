package ca.runster.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Runster theme colors - Light mode
val RunsterOrange = Color(0xFFFF6B1A)
val RunsterOrangeLight = Color(0xFFFF8C3D)
val RunsterOrangeDark = Color(0xFFE05510)
val RunsterCream = Color(0xFFFFF8EC)
val RunsterBeige = Color(0xFFF5E6D3)
val RunsterBrown = Color(0xFF8B4513)
val RunsterGray = Color(0xFF9E9E9E)
val RunsterBackground = Color(0xFFE8945F)

// Dark mode kekw
val RunsterOrangeDarkMode = Color(0xFFCC5500) 
val RunsterDarkBackground = Color(0xFF1A1A1A) 
val RunsterDarkSurface = Color(0xFF2D2D2D) 
val RunsterDarkGray = Color(0xFF4A4A4A) 

@Composable
fun RunsterBackgroundColor(): Color {
    return MaterialTheme.colorScheme.background
}

@Composable
fun RunsterCreamColor(): Color {
    return MaterialTheme.colorScheme.surface
}

@Composable
fun RunsterBeigeColor(): Color {
    return MaterialTheme.colorScheme.surface
}
