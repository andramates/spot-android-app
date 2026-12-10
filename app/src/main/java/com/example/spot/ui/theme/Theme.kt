package com.example.spot.ui.theme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
@Composable fun SpotTheme(content:@Composable ()->Unit){
    MaterialTheme(colorScheme=lightColorScheme(primary=SpotPrimary,onPrimary=Color.White,background=SpotBackground,onBackground=SpotText,surface=Color.White,onSurface=SpotText,surfaceVariant=Color(0xFFF0EEFF),onSurfaceVariant=Color(0xFF777B8B)),typography=Typography,content=content)
}