package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.ChargeType

@Composable
fun EvChargingTypeIcon(
    type: ChargeType,
    modifier: Modifier = Modifier,
    sizeDp: Dp = 24.dp
) {
    Canvas(modifier = modifier.size(sizeDp)) {
        val w = size.width
        val h = size.height
        val radius = size.minDimension / 2f
        val center = Offset(w / 2f, h / 2f)

        // Perfect matching backgrounds based on user's attachment
        val bgColor = when (type) {
            ChargeType.AC -> Color(0xFF3B82F6) // Electric Blue
            ChargeType.DC -> Color(0xFF0F3987) // Deep Cobalt/Navy Blue
            ChargeType.HPC -> Color(0xFF8232E0) // Bright Violet Purple
        }
        
        // Draw circular background
        drawCircle(color = bgColor, radius = radius, center = center)

        // Helper function to draw a stylized clean lightning bolt
        fun drawSingleLightning(
            xOffset: Float = 0f,
            yOffset: Float = 0f,
            scaleX: Float = 1.0f,
            scaleY: Float = 1.0f
        ) {
            val path = Path().apply {
                // Precise math coordinates for an extremely sharp lightning bolt
                moveTo(center.x + xOffset + (w * 0.08f) * scaleX, center.y + yOffset - (h * 0.32f) * scaleY)
                lineTo(center.x + xOffset - (w * 0.18f) * scaleX, center.y + yOffset + (h * 0.08f) * scaleY)
                lineTo(center.x + xOffset + (w * 0.02f) * scaleX, center.y + yOffset + (h * 0.08f) * scaleY)
                lineTo(center.x + xOffset - (w * 0.08f) * scaleX, center.y + yOffset + (h * 0.36f) * scaleY)
                lineTo(center.x + xOffset + (w * 0.20f) * scaleX, center.y + yOffset - (h * 0.04f) * scaleY)
                lineTo(center.x + xOffset + (w * 0.00f) * scaleX, center.y + yOffset - (h * 0.04f) * scaleY)
                close()
            }
            drawPath(path = path, color = Color.White)
        }

        when (type) {
            ChargeType.AC -> {
                // Single prominent electric bolt centered
                drawSingleLightning(scaleX = 1.0f, scaleY = 1.0f)
            }
            ChargeType.DC -> {
                // Two parallel/overlapping lightning bolts side-by-side
                drawSingleLightning(xOffset = -w * 0.08f, yOffset = h * 0.04f, scaleX = 0.8f, scaleY = 0.8f)
                drawSingleLightning(xOffset = w * 0.08f, yOffset = -h * 0.04f, scaleX = 0.8f, scaleY = 0.8f)
            }
            ChargeType.HPC -> {
                // Triple/fast electric bolt on right with motion action speed lines on left
                drawSingleLightning(xOffset = w * 0.09f, yOffset = 0f, scaleX = 0.82f, scaleY = 0.82f)
                
                // Draw 3 sharp horizontal speed movement indicator streaks on left
                val lineStroke = h * 0.06f
                drawLine(
                    color = Color.White,
                    start = Offset(center.x - w * 0.35f, center.y - h * 0.08f),
                    end = Offset(center.x - w * 0.10f, center.y - h * 0.08f),
                    strokeWidth = lineStroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color.White,
                    start = Offset(center.x - w * 0.30f, center.y + h * 0.04f),
                    end = Offset(center.x - w * 0.05f, center.y + h * 0.04f),
                    strokeWidth = lineStroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color.White,
                    start = Offset(center.x - w * 0.25f, center.y + h * 0.16f),
                    end = Offset(center.x - w * 0.02f, center.y + h * 0.16f),
                    strokeWidth = lineStroke,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}
