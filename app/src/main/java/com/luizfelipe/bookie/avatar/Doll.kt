package com.luizfelipe.bookie.avatar

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

private val Ink = Color(0xFF451C28)

/** Sombra avermelhada, que escurece até as cores já escuras. */
fun Color.shade(amount: Float) = lerp(this, Color(red * 0.5f, green * 0.3f, blue * 0.4f, alpha), amount)

/** Mais viva e luminosa, sem acinzentar como aconteceria misturando branco. */
fun Color.bright(amount: Float): Color {
    val gain = 1f + amount * 2.2f
    val lift = amount * 0.1f
    return Color(
        (red * gain + lift).coerceAtMost(1f), (green * gain + lift * 0.7f).coerceAtMost(1f),
        (blue * gain + lift * 0.7f).coerceAtMost(1f), alpha,
    )
}
fun Color.light(amount: Float) = lerp(this, Color.White, amount)

/** Contorno colorido: a cor da peça puxada para um marrom avermelhado. */
fun Color.outline() = lerp(this, Ink, 0.74f)

/**
 * Pincel da bonequinha. O desenho usa uma folha de 400 x 630, com y de -80 a 550 e o
 * eixo do corpo em x = 200.
 */
class Doll(val scope: DrawScope) {
    /** Estampa aplicada por [cloth] nas peças de roupa. */
    var print: String = "liso"

    fun path(d: String) = PathCache.whole(d)

    /** Metade esquerda, de cima para baixo e começando e terminando em x = 200, espelhada. */
    fun sym(d: String) = PathCache.symmetric(d)

    fun shape(path: Path, color: Color, width: Float = 2.4f, brush: Brush? = null, inside: Doll.() -> Unit = {}) {
        if (brush != null) scope.drawPath(path, brush) else scope.drawPath(path, color)
        scope.clipPath(path) { inside() }
        scope.drawPath(path, color.outline(), style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }

    fun cloth(path: Path, color: Color, inside: Doll.() -> Unit = {}) = shape(path, color) {
        drawPrint(print, color)
        inside()
    }

    fun fill(path: Path, color: Color) = scope.drawPath(path, color)

    fun line(d: String, color: Color, width: Float = 1.8f) =
        scope.drawPath(path(d), color, style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round))

    fun dot(x: Float, y: Float, r: Float, color: Color) = scope.drawCircle(color, r, Offset(x, y))

    fun ball(x: Float, y: Float, r: Float, color: Color, width: Float = 2f) {
        dot(x, y, r, color)
        dot(x - r * 0.3f, y - r * 0.35f, r * 0.28f, color.light(0.7f))
        scope.drawCircle(color.outline(), r, Offset(x, y), style = Stroke(width))
    }

    fun oval(x: Float, y: Float, rx: Float, ry: Float, color: Color) =
        scope.drawOval(color, Offset(x - rx, y - ry), Size(rx * 2, ry * 2))

    fun ovalLine(x: Float, y: Float, rx: Float, ry: Float, color: Color, width: Float = 2f) =
        scope.drawOval(color, Offset(x - rx, y - ry), Size(rx * 2, ry * 2), style = Stroke(width))

    fun ellipse(x: Float, y: Float, rx: Float, ry: Float): Path =
        Path().apply { addOval(Rect(x - rx, y - ry, x + rx, y + ry)) }

    /** Desenha do lado esquerdo e repete espelhado do direito. */
    fun both(block: Doll.() -> Unit) {
        block()
        scope.scale(-1f, 1f, Offset(200f, 0f)) { block() }
    }

    /** Várias bolas unidas em um contorno só, para cabelos crespos e pompons. */
    fun blob(circles: List<Triple<Int, Int, Int>>, color: Color, width: Float = 2.4f) {
        circles.forEach { (x, y, r) ->
            scope.drawCircle(color.outline(), r + width, Offset(x.toFloat(), y.toFloat()))
        }
        circles.forEach { (x, y, r) -> dot(x.toFloat(), y.toFloat(), r.toFloat(), color) }
    }

    fun heart(x: Float, y: Float, s: Float, color: Color, outlined: Boolean = false) {
        val p = Path().apply {
            moveTo(x, y + s)
            cubicTo(x - s * 1.5f, y, x - s * 0.9f, y - s * 1.1f, x, y - s * 0.3f)
            cubicTo(x + s * 0.9f, y - s * 1.1f, x + s * 1.5f, y, x, y + s)
            close()
        }
        scope.drawPath(p, color)
        if (outlined) scope.drawPath(p, color.outline(), style = Stroke(1.8f, join = StrokeJoin.Round))
    }

    fun star(x: Float, y: Float, s: Float, color: Color, outlined: Boolean = false) {
        val p = Path()
        for (i in 0 until 10) {
            val angle = Math.PI / 5 * i - Math.PI / 2
            val r = if (i % 2 == 0) s else s * 0.48f
            val px = x + (kotlin.math.cos(angle) * r).toFloat()
            val py = y + (kotlin.math.sin(angle) * r).toFloat()
            if (i == 0) p.moveTo(px, py) else p.lineTo(px, py)
        }
        p.close()
        scope.drawPath(p, color)
        if (outlined) scope.drawPath(p, color.outline(), style = Stroke(1.8f, join = StrokeJoin.Round))
    }

    fun flower(x: Float, y: Float, s: Float, petal: Color, center: Color = Color(0xFFFFD773), outlined: Boolean = false) {
        val spots = (0 until 5).map {
            val angle = Math.PI * 2 / 5 * it - Math.PI / 2
            Offset(x + (kotlin.math.cos(angle) * s * 0.62).toFloat(), y + (kotlin.math.sin(angle) * s * 0.62).toFloat())
        }
        if (outlined) spots.forEach { scope.drawCircle(petal.outline(), s * 0.48f + 1.6f, it) }
        spots.forEach { scope.drawCircle(petal, s * 0.48f, it) }
        dot(x, y, s * 0.32f, center)
    }

    /** Laço com nó no centro. */
    fun bow(x: Float, y: Float, s: Float, color: Color) {
        val loop = Path().apply {
            moveTo(x, y)
            cubicTo(x - s * 0.5f, y - s * 0.9f, x - s * 1.3f, y - s * 0.8f, x - s * 1.2f, y)
            cubicTo(x - s * 1.3f, y + s * 0.7f, x - s * 0.5f, y + s * 0.8f, x, y)
            close()
        }
        val other = Path().apply {
            moveTo(x, y)
            cubicTo(x + s * 0.5f, y - s * 0.9f, x + s * 1.3f, y - s * 0.8f, x + s * 1.2f, y)
            cubicTo(x + s * 1.3f, y + s * 0.7f, x + s * 0.5f, y + s * 0.8f, x, y)
            close()
        }
        val w = (s * 0.12f).coerceIn(1.2f, 2.4f)
        for (p in listOf(loop, other)) shape(p, color, w)
        val fold = color.shade(0.3f)
        scope.drawLine(fold, Offset(x - s * 0.2f, y), Offset(x - s * 0.7f, y - s * 0.12f), w, StrokeCap.Round)
        scope.drawLine(fold, Offset(x + s * 0.2f, y), Offset(x + s * 0.7f, y - s * 0.12f), w, StrokeCap.Round)
        shape(ellipse(x, y, s * 0.24f, s * 0.28f), color, w)
    }

    private fun drawPrint(id: String, base: Color) {
        val ink = if (base.luminance() < 0.62f) base.light(0.72f) else base.shade(0.42f).copy(alpha = 0.8f)
        when (id) {
            "bolinhas" -> grid(17f) { x, y -> dot(x, y, 2.9f, ink) }
            "listras" -> for (y in 222..520 step 13) scope.drawRect(ink, Offset(40f, y.toFloat()), Size(320f, 4.6f))
            "risca" -> for (x in 44..360 step 12) scope.drawRect(ink, Offset(x.toFloat(), 200f), Size(2.2f, 330f))
            "xadrez" -> {
                val soft = ink.copy(alpha = 0.38f)
                for (y in 212..520 step 18) scope.drawRect(soft, Offset(40f, y.toFloat()), Size(320f, 9f))
                for (x in 47..360 step 18) scope.drawRect(soft, Offset(x.toFloat(), 200f), Size(9f, 330f))
            }
            "coracoes" -> grid(22f) { x, y -> heart(x, y, 4.6f, ink) }
            "florzinhas" -> grid(24f) { x, y -> flower(x, y, 6.6f, ink) }
            "estrelas" -> grid(23f) { x, y -> star(x, y, 5.6f, ink) }
        }
    }

    private fun grid(step: Float, draw: (Float, Float) -> Unit) {
        var row = 0
        var y = 222f
        while (y < 520f) {
            var x = 200f - step * 8 + if (row % 2 == 0) 0f else step / 2
            while (x < 200f + step * 8.5f) {
                draw(x, y)
                x += step
            }
            y += step * 0.8f
            row++
        }
    }
}

/** Os traços são textos no formato SVG, só com M, L, C, Q e Z absolutos. */
private object PathCache {
    private val wholes = HashMap<String, Path>()
    private val symmetrics = HashMap<String, Path>()
    private val token = Regex("[MLCQZ]|-?\\d+(?:\\.\\d+)?")

    private class Segment(val type: Char, val points: List<Offset>)

    fun whole(d: String) = wholes.getOrPut(d) {
        Path().apply {
            read(d).forEach { add(it) }
        }
    }

    fun symmetric(d: String) = symmetrics.getOrPut(d) {
        val half = read(d)
        Path().apply {
            half.forEach { add(it) }
            fun Offset.flip() = Offset(400f - x, y)
            for (i in half.indices.reversed()) {
                val segment = half[i]
                if (segment.type == 'M') continue
                val start = half[i - 1].points.last()
                add(Segment(segment.type, segment.points.dropLast(1).reversed().map { it.flip() } + start.flip()))
            }
            close()
        }
    }

    private fun Path.add(s: Segment) {
        val p = s.points
        when (s.type) {
            'M' -> moveTo(p[0].x, p[0].y)
            'L' -> lineTo(p[0].x, p[0].y)
            'Q' -> quadraticTo(p[0].x, p[0].y, p[1].x, p[1].y)
            'C' -> cubicTo(p[0].x, p[0].y, p[1].x, p[1].y, p[2].x, p[2].y)
            'Z' -> close()
        }
    }

    private fun read(d: String): List<Segment> {
        val tokens = token.findAll(d).map { it.value }.toList()
        val result = mutableListOf<Segment>()
        var i = 0
        var type = 'M'
        while (i < tokens.size) {
            if (tokens[i][0].isLetter()) type = tokens[i++][0]
            if (type == 'Z') {
                result += Segment('Z', emptyList())
                continue
            }
            val count = when (type) { 'C' -> 3; 'Q' -> 2; else -> 1 }
            result += Segment(type, List(count) { k -> Offset(tokens[i + k * 2].toFloat(), tokens[i + k * 2 + 1].toFloat()) })
            i += count * 2
        }
        return result
    }
}
