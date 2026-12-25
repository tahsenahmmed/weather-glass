package com.tahsen.weatherglass.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * Lightweight Liquid Glass surface.
 *
 * Uses layered translucent fills and specular edge highlights rather than
 * a full-screen backdrop blur, keeping scrolling and composition responsive
 * on mid-range devices.
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable () -> Unit
) {
    val edge = Color.White.copy(alpha = 0.66f)
    Box(
        modifier = modifier
            .shadow(
                elevation = 20.dp,
                shape = shape,
                ambientColor = Color(0xFF101827).copy(alpha = 0.16f),
                spotColor = Color(0xFF101827).copy(alpha = 0.20f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.30f),
                        Color.White.copy(alpha = 0.17f),
                        Color(0xFFEAF4FF).copy(alpha = 0.105f),
                        Color(0xFF17283D).copy(alpha = 0.13f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        edge,
                        Color.White.copy(alpha = 0.27f),
                        Color.White.copy(alpha = 0.10f),
                        Color.White.copy(alpha = 0.38f)
                    )
                ),
                shape = shape
            )
            .padding(1.dp)
    ) {
        Box {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(shape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.12f),
                                Color.Transparent,
                                Color(0xFF07182B).copy(alpha = 0.045f)
                            )
                        )
                    )
            )
            Box(modifier = Modifier.padding(contentPadding)) {
                content()
            }
        }
    }
}
