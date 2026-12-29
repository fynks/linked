package com.fynks.linked.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** A small set of line icons avoids shipping the extended icon library. */
enum class AppIconKind {
    SEARCH,
    CLOSE,
    ADD,
    LIST,
    TOOLS,
    DELETE,
    EXPORT,
    OPEN,
    CHECK,
    LINK
}

@Composable
fun AppIcon(
    kind: AppIconKind,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    contentDescription: String? = null
) {
    val described = if (contentDescription != null) {
        modifier.semantics { this.contentDescription = contentDescription }
    } else {
        modifier
    }
    Canvas(modifier = described.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = (this.size.minDimension * 0.082f).coerceAtLeast(1.4f)
        val p: (Float, Float) -> Offset = { x, y -> Offset(x * w, y * h) }
        val line: (Offset, Offset) -> Unit = { a, b ->
            drawLine(tint, a, b, strokeWidth = stroke, cap = StrokeCap.Round)
        }
        val pathStroke: (List<Offset>) -> Unit = { points ->
            val path = Path().apply {
                moveTo(points.first().x, points.first().y)
                points.drop(1).forEach { lineTo(it.x, it.y) }
            }
            drawPath(
                path,
                tint,
                style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
        val ring: (Offset, Float) -> Unit = { center, radius ->
            drawCircle(tint, radius, center, style = Stroke(width = stroke))
        }
        val dot: (Offset, Float) -> Unit = { center, radius ->
            drawCircle(tint, radius, center)
        }

        when (kind) {
            AppIconKind.SEARCH -> {
                ring(p(0.42f, 0.42f), w * 0.27f)
                line(p(0.61f, 0.61f), p(0.82f, 0.82f))
            }
            AppIconKind.CLOSE -> {
                line(p(0.26f, 0.26f), p(0.74f, 0.74f))
                line(p(0.74f, 0.26f), p(0.26f, 0.74f))
            }
            AppIconKind.ADD -> {
                line(p(0.5f, 0.22f), p(0.5f, 0.78f))
                line(p(0.22f, 0.5f), p(0.78f, 0.5f))
            }
            AppIconKind.LIST -> {
                listOf(0.28f, 0.5f, 0.72f).forEach { y ->
                    dot(p(0.22f, y), w * 0.07f)
                    line(p(0.38f, y), p(0.84f, y))
                }
            }
            AppIconKind.TOOLS -> {
                listOf(0.3f, 0.5f, 0.7f).forEach { y ->
                    line(p(0.16f, y), p(0.84f, y))
                }
                dot(p(0.64f, 0.3f), w * 0.1f)
                dot(p(0.36f, 0.5f), w * 0.1f)
                dot(p(0.56f, 0.7f), w * 0.1f)
            }
            AppIconKind.DELETE -> {
                pathStroke(listOf(p(0.28f, 0.34f), p(0.34f, 0.82f), p(0.66f, 0.82f), p(0.72f, 0.34f)))
                line(p(0.22f, 0.34f), p(0.78f, 0.34f))
                line(p(0.4f, 0.22f), p(0.6f, 0.22f))
                line(p(0.44f, 0.48f), p(0.46f, 0.68f))
                line(p(0.56f, 0.48f), p(0.54f, 0.68f))
            }
            AppIconKind.EXPORT -> {
                line(p(0.5f, 0.18f), p(0.5f, 0.62f))
                pathStroke(listOf(p(0.32f, 0.46f), p(0.5f, 0.64f), p(0.68f, 0.46f)))
                pathStroke(listOf(p(0.22f, 0.68f), p(0.22f, 0.84f), p(0.78f, 0.84f), p(0.78f, 0.68f)))
            }
            AppIconKind.OPEN -> {
                pathStroke(listOf(p(0.3f, 0.72f), p(0.72f, 0.3f)))
                pathStroke(listOf(p(0.42f, 0.26f), p(0.76f, 0.26f), p(0.76f, 0.6f)))
                pathStroke(listOf(p(0.24f, 0.42f), p(0.24f, 0.76f), p(0.58f, 0.76f)))
            }
            AppIconKind.CHECK -> pathStroke(listOf(p(0.2f, 0.54f), p(0.42f, 0.76f), p(0.8f, 0.28f)))
            AppIconKind.LINK -> {
                pathStroke(listOf(p(0.18f, 0.62f), p(0.3f, 0.5f), p(0.42f, 0.62f)))
                pathStroke(listOf(p(0.42f, 0.62f), p(0.58f, 0.46f), p(0.7f, 0.58f)))
                pathStroke(listOf(p(0.7f, 0.58f), p(0.82f, 0.46f)))
                line(p(0.36f, 0.64f), p(0.64f, 0.36f))
            }
        }
    }
}

@Composable
fun LinkedMark(
    background: Color,
    foreground: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(32.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(background),
        contentAlignment = Alignment.Center
    ) {
        AppIcon(AppIconKind.LINK, tint = foreground, size = 21.dp)
    }
}
