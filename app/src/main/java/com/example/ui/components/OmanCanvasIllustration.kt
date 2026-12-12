package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun OmanCanvasIllustration(
    type: String, // "DESERT", "FORT", "DHOW", "WADI", "MOUNTAIN"
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            when (type.uppercase()) {
                "DESERT" -> {
                    // Sunset gradient sky
                    val skyBrush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFE65100), Color(0xFFFFB74D), Color(0xFFFFE0B2))
                    )
                    drawRect(brush = skyBrush)

                    // Desert Sun
                    drawCircle(
                        color = Color(0xFFFFF3E0),
                        radius = h * 0.22f,
                        center = Offset(w * 0.75f, h * 0.35f)
                    )

                    // Rear Dune
                    val rearDunePath = Path().apply {
                        moveTo(0f, h * 0.55f)
                        quadraticTo(w * 0.45f, h * 0.40f, w, h * 0.65f)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(rearDunePath, color = Color(0xFFD38122))

                    // Front Dune
                    val frontDunePath = Path().apply {
                        moveTo(0f, h * 0.72f)
                        quadraticTo(w * 0.55f, h * 0.58f, w, h * 0.85f)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(frontDunePath, color = Color(0xFFBF6815))

                    // Camel Silhouette small
                    val camelColor = Color(0xFF421E06)
                    drawCircle(camelColor, radius = h * 0.04f, center = Offset(w * 0.32f, h * 0.62f))
                    drawCircle(camelColor, radius = h * 0.05f, center = Offset(w * 0.35f, h * 0.64f))
                }

                "FORT" -> {
                    // Sky gradient with warm sandstone feel
                    val fortSky = Brush.verticalGradient(
                        colors = listOf(Color(0xFF1E3A34), Color(0xFF3B6E5F), Color(0xFFDFBA85))
                    )
                    drawRect(brush = fortSky)

                    // Distant Omani mountains silhouette
                    val mountainPath = Path().apply {
                        moveTo(0f, h * 0.65f)
                        lineTo(w * 0.25f, h * 0.48f)
                        lineTo(w * 0.55f, h * 0.62f)
                        lineTo(w * 0.85f, h * 0.45f)
                        lineTo(w, h * 0.68f)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(mountainPath, color = Color(0xFF6F5E4B))

                    // Omani Fort Tower
                    val fortColor = Color(0xFFC7A26B)
                    val fortShadow = Color(0xFFA8824C)
                    val towerLeft = w * 0.32f
                    val towerWidth = w * 0.36f
                    val towerTop = h * 0.38f

                    // Main fort wall
                    drawRect(
                        color = fortColor,
                        topLeft = Offset(towerLeft, towerTop),
                        size = Size(towerWidth, h - towerTop)
                    )
                    // Shadow side of tower
                    drawRect(
                        color = fortShadow,
                        topLeft = Offset(towerLeft + towerWidth * 0.6f, towerTop),
                        size = Size(towerWidth * 0.4f, h - towerTop)
                    )

                    // Fort Crenellations (الشرفات الحربية التراثية)
                    val toothCount = 5
                    val toothW = towerWidth / (toothCount * 2 - 1)
                    val toothH = h * 0.06f
                    for (i in 0 until toothCount) {
                        drawRect(
                            color = fortColor,
                            topLeft = Offset(towerLeft + i * (toothW * 2), towerTop - toothH),
                            size = Size(toothW, toothH)
                        )
                    }

                    // Arch gate / window
                    val windowW = w * 0.08f
                    val windowH = h * 0.12f
                    drawRect(
                        color = Color(0xFF332014),
                        topLeft = Offset(towerLeft + towerWidth * 0.3f, towerTop + h * 0.15f),
                        size = Size(windowW, windowH)
                    )
                }

                "DHOW" -> {
                    // Marine Blue / Emerald Gulf Waters
                    val marineSky = Brush.verticalGradient(
                        colors = listOf(Color(0xFF007791), Color(0xFF26A69A), Color(0xFF80CBC4))
                    )
                    drawRect(brush = marineSky)

                    // Sea water
                    val seaBrush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF004D40), Color(0xFF00332C))
                    )
                    drawRect(
                        brush = seaBrush,
                        topLeft = Offset(0f, h * 0.65f),
                        size = Size(w, h * 0.35f)
                    )

                    // Traditional Omani Dhow (الداو / سفينة الغنجة)
                    val hullColor = Color(0xFF5D4037)
                    val sailColor = Color(0xFFFFF8E1)

                    // Dhow Hull
                    val hullPath = Path().apply {
                        moveTo(w * 0.20f, h * 0.68f)
                        lineTo(w * 0.82f, h * 0.65f)
                        lineTo(w * 0.72f, h * 0.78f)
                        lineTo(w * 0.28f, h * 0.78f)
                        close()
                    }
                    drawPath(hullPath, color = hullColor)

                    // Triangular Lateen Sail (الشراع التراثي المثلث)
                    val sailPath = Path().apply {
                        moveTo(w * 0.35f, h * 0.64f)
                        lineTo(w * 0.68f, h * 0.22f)
                        lineTo(w * 0.58f, h * 0.64f)
                        close()
                    }
                    drawPath(sailPath, color = sailColor)

                    // Mast
                    drawLine(
                        color = Color(0xFF3E2723),
                        start = Offset(w * 0.52f, h * 0.20f),
                        end = Offset(w * 0.50f, h * 0.68f),
                        strokeWidth = 4f
                    )
                }

                "WADI" -> {
                    // Salalah Khareef & Emerald Wadi
                    val wadiSky = Brush.verticalGradient(
                        colors = listOf(Color(0xFFB0BEC5), Color(0xFF80CBC4), Color(0xFFA5D6A7))
                    )
                    drawRect(brush = wadiSky)

                    // Lush Green mountain slopes
                    val leftSlope = Path().apply {
                        moveTo(0f, h * 0.30f)
                        lineTo(w * 0.52f, h * 0.70f)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(leftSlope, color = Color(0xFF2E7D32))

                    val rightSlope = Path().apply {
                        moveTo(w, h * 0.25f)
                        lineTo(w * 0.45f, h * 0.72f)
                        lineTo(w, h)
                        close()
                    }
                    drawPath(rightSlope, color = Color(0xFF1B5E20))

                    // Emerald Pool Water
                    val poolPath = Path().apply {
                        moveTo(0f, h * 0.78f)
                        quadraticTo(w * 0.5f, h * 0.70f, w, h * 0.80f)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(poolPath, color = Color(0xFF00897B))

                    // Waterfall Stream
                    drawLine(
                        color = Color(0xFFE0F2F1),
                        start = Offset(w * 0.48f, h * 0.45f),
                        end = Offset(w * 0.50f, h * 0.72f),
                        strokeWidth = 7f
                    )
                }

                else -> { // "MOUNTAIN" (Jebel Shams & Grand Canyon)
                    val skyGrad = Brush.verticalGradient(
                        colors = listOf(Color(0xFF1565C0), Color(0xFF64B5F6), Color(0xFFFFCC80))
                    )
                    drawRect(brush = skyGrad)

                    // Jagged high canyon peaks
                    val canyonBack = Path().apply {
                        moveTo(0f, h * 0.60f)
                        lineTo(w * 0.30f, h * 0.28f)
                        lineTo(w * 0.65f, h * 0.50f)
                        lineTo(w * 0.85f, h * 0.32f)
                        lineTo(w, h * 0.55f)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(canyonBack, color = Color(0xFF5D4037))

                    val canyonFront = Path().apply {
                        moveTo(0f, h * 0.75f)
                        lineTo(w * 0.45f, h * 0.48f)
                        lineTo(w, h * 0.80f)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(canyonFront, color = Color(0xFF3E2723))
                }
            }
        }
    }
}
