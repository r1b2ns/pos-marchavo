package com.possatstack.app.ui.onboarding

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.possatstack.app.ui.theme.BitcoinOrange
import com.possatstack.app.ui.theme.BrandGreen
import com.possatstack.app.ui.theme.LightPrimaryContainer
import com.possatstack.app.ui.theme.PosInfoContainer
import com.possatstack.app.ui.theme.PosInk
import com.possatstack.app.ui.theme.PosLine
import com.possatstack.app.ui.theme.PosMuted
import com.possatstack.app.ui.theme.PosNeutralContainer
import com.possatstack.app.ui.theme.PosSuccess
import com.possatstack.app.ui.theme.PosWarning
import kotlin.math.PI
import kotlin.math.sin

private const val AWNING_STRIPES = 8
private const val WAVE_POINTS = 60
private const val WAVES = 2.5

@Composable
internal fun StorefrontArt(name: String) {
    Box(modifier = Modifier.size(width = 220.dp, height = 136.dp)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sign = 34.dp.toPx()
            val awning = 26.dp.toPx()
            val inset = 10.dp.toPx()
            drawRect(PosNeutralContainer, Offset(inset, sign), Size(size.width - inset * 2, size.height - sign))
            drawRoundRect(BrandGreen, size = Size(size.width, sign), cornerRadius = CornerRadius(8.dp.toPx()))
            val stripe = size.width / AWNING_STRIPES
            repeat(AWNING_STRIPES) { index ->
                val color = if (index % 2 == 0) BitcoinOrange else LightPrimaryContainer
                val left = index * stripe
                drawRect(color, Offset(left, sign), Size(stripe, awning - stripe / 2))
                drawArc(
                    color = color,
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(left, sign + awning - stripe),
                    size = Size(stripe, stripe),
                )
            }
            val shopTop = sign + awning + 12.dp.toPx()
            drawRoundRect(
                color = PosInfoContainer,
                topLeft = Offset(28.dp.toPx(), shopTop),
                size = Size(92.dp.toPx(), 42.dp.toPx()),
                cornerRadius = CornerRadius(4.dp.toPx()),
            )
            drawRoundRect(
                color = BrandGreen,
                topLeft = Offset(144.dp.toPx(), shopTop),
                size = Size(42.dp.toPx(), size.height - shopTop),
                cornerRadius = CornerRadius(4.dp.toPx()),
            )
            drawCircle(Color.White, 2.5.dp.toPx(), Offset(152.dp.toPx(), shopTop + 34.dp.toPx()))
            drawLine(PosLine, Offset(0f, size.height), Offset(size.width, size.height), 3.dp.toPx())
        }
        Box(modifier = Modifier.fillMaxWidth().height(34.dp), contentAlignment = Alignment.Center) {
            Text(
                text = name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 12.dp),
            )
        }
    }
}

@Composable
internal fun SteadyValueGraph(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(width = 64.dp, height = 36.dp)) {
        drawBaseline()
        val y = size.height / 2
        drawLine(PosSuccess, Offset(0f, y), Offset(size.width, y), 3.dp.toPx(), StrokeCap.Round)
    }
}

@Composable
internal fun MovingValueGraph(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(width = 64.dp, height = 36.dp)) {
        drawBaseline()
        val path = Path()
        for (point in 0..WAVE_POINTS) {
            val fraction = point.toFloat() / WAVE_POINTS
            val height = sin(fraction * WAVES * 2 * PI).toFloat() * size.height * 0.36f
            val y = size.height / 2 - height
            if (point == 0) path.moveTo(0f, y) else path.lineTo(fraction * size.width, y)
        }
        drawPath(path, BitcoinOrange, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
    }
}

private fun DrawScope.drawBaseline() =
    drawLine(PosLine, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx())

@Composable
internal fun RecoveryArt() {
    Row(
        modifier = Modifier.height(104.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Canvas(modifier = Modifier.size(width = 52.dp, height = 92.dp)) {
            drawDevice(PosMuted)
            val crack =
                Path().apply {
                    moveTo(size.width * 0.72f, 0f)
                    lineTo(size.width * 0.42f, size.height * 0.34f)
                    lineTo(size.width * 0.66f, size.height * 0.5f)
                    lineTo(size.width * 0.28f, size.height)
                }
            drawPath(crack, PosWarning, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
        }
        Arrow()
        Canvas(modifier = Modifier.size(width = 60.dp, height = 76.dp)) {
            drawRoundRect(PosNeutralContainer, cornerRadius = CornerRadius(6.dp.toPx()))
            drawRoundRect(
                PosLine,
                cornerRadius = CornerRadius(6.dp.toPx()),
                style = Stroke(2.dp.toPx()),
            )
            val line = 14.dp.toPx()
            for (row in 1..4) {
                val y = row * line + 4.dp.toPx()
                listOf(0.16f to 0.44f, 0.56f to 0.84f).forEach { (start, end) ->
                    drawLine(
                        color = PosInk,
                        start = Offset(size.width * start, y),
                        end = Offset(size.width * end, y),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
        Arrow()
        Box(contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(width = 52.dp, height = 92.dp)) { drawDevice(BrandGreen) }
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = PosSuccess,
                modifier = Modifier.size(28.dp),
            )
        }
    }
}

@Composable
private fun Arrow() =
    Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
        contentDescription = null,
        tint = PosMuted,
        modifier = Modifier.size(20.dp),
    )

private fun DrawScope.drawDevice(color: Color) {
    val stroke = 3.dp.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(stroke / 2, stroke / 2),
        size = Size(size.width - stroke, size.height - stroke),
        cornerRadius = CornerRadius(10.dp.toPx()),
        style = Stroke(stroke),
    )
    drawLine(
        color = color,
        start = Offset(size.width * 0.4f, size.height - 9.dp.toPx()),
        end = Offset(size.width * 0.6f, size.height - 9.dp.toPx()),
        strokeWidth = stroke,
        cap = StrokeCap.Round,
    )
}
