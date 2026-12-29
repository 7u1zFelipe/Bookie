package com.luizfelipe.bookie.avatar

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath

const val LEG = "M168,318 C166,360 171,400 174,430 C176,455 177,472 177,490 C172,498 169,508 175,512 C183,516 194,515 197,510 C199,503 196,496 196,488 C197,465 199,440 199,400 L201,332 Z"
const val ARM = "M173,238 C160,237 154,250 149,268 C144,288 137,304 130,320 C123,328 119,337 124,341 C128,345 131,341 133,338 C132,343 137,343 139,338 C143,332 144,328 146,322 C154,306 162,290 168,274 C173,260 176,248 173,238 Z"
private const val TORSO = "M200,212 L189,214 L189,228 C184,235 172,235 165,241 C168,258 176,274 177,292 C175,304 168,314 167,332 C178,340 190,342 200,342"
private const val FACE = "M200,56 C154,56 126,86 126,134 C125,172 138,200 170,214 C182,220 192,222 200,222"

fun Doll.legsAndTorso(skin: Color) {
    both { shape(path(LEG), skin) { fill(path("M188,330 L204,330 L203,420 L194,510 L190,470 C194,430 193,380 188,330 Z"), skin.shade(0.14f)) } }
    shape(sym(TORSO), skin) {
        // Sombra do queixo no pescoço.
        fill(sym("M200,210 L186,212 L187,226 C192,234 198,235 200,235"), skin.shade(0.24f))
    }
    line("M187,243 C182,241 178,242 174,244", skin.outline().copy(alpha = 0.45f), 1.5f)
    line("M213,243 C218,241 222,242 226,244", skin.outline().copy(alpha = 0.45f), 1.5f)
    both { oval(186f, 412f, 5.5f, 3.2f, Color(0xFFF58D93).copy(alpha = 0.32f)) }
}

fun Doll.arms(skin: Color) = both {
    shape(path(ARM), skin) { fill(path("M176,240 C172,266 160,292 146,322 L140,344 L160,330 L182,270 Z"), skin.shade(0.14f)) }
}

fun Doll.head(skin: Color) {
    both {
        shape(ellipse(125f, 160f, 10f, 14f), skin) { oval(126f, 162f, 5f, 8f, skin.shade(0.28f)) }
    }
    shape(sym(FACE), skin) {
        // Sombra macia da franja e do contorno do rosto.
        fill(sym("M200,50 L110,50 L118,150 C126,128 160,126 200,130"), skin.shade(0.09f))
        fill(path("M262,120 C268,170 246,206 200,222 C246,222 284,190 280,120 Z"), skin.shade(0.1f))
    }
}

/** Olho esquerdo; o direito é o espelho, com o brilho sempre do mesmo lado. */
fun Doll.eyes(style: String, color: Color, skin: Color) {
    val lash = Color(0xFF3A1722)
    fun iris(cx: Float, top: Float, ry: Float) {
        val eye = ellipse(cx, 160f, 16.5f, ry)
        scope.drawPath(ellipse(cx, 160f, 19f, ry + 1f), Color.White)
        scope.clipPath(ellipse(cx, 160f, 19f, ry + 1f)) {
            scope.drawPath(
                eye,
                Brush.verticalGradient(listOf(color.shade(0.8f), color, color.bright(0.45f)), 160f - ry, 160f + ry),
            )
            oval(cx, 158f, 8f, ry * 0.5f, color.shade(0.86f))
            oval(cx, 160f + ry * 0.72f, 9f, ry * 0.26f, color.bright(0.9f).copy(alpha = 0.7f))
            scope.drawRect(lash.copy(alpha = 0.28f), Offset(cx - 22f, top), Size(44f, ry * 0.34f))
        }
        oval(cx - 6f, 160f - ry * 0.42f, 5.6f, 6.8f, Color.White)
        dot(cx + 7f, 160f + ry * 0.36f, 2.7f, Color.White)
    }
    when (style) {
        "felizes" -> both { line("M149,166 C154,150 178,150 184,166", lash, 4.4f); line("M149,164 L143,160", lash, 2.6f) }
        "dormindo" -> both {
            line("M149,160 C156,173 176,173 184,160", lash, 4f)
            line("M153,166 L147,171 M161,170 L158,177 M171,171 L172,178", lash, 2.3f)
        }
        "piscadinha" -> {
            iris(167f, 139f, 21f)
            line("M147,152 C151,136 178,133 187,150", lash, 4.8f)
            line("M148,151 L141,147", lash, 2.8f)
            line("M216,164 C222,150 244,150 251,164", lash, 4.4f)
            line("M250,162 L257,158", lash, 2.6f)
        }
        else -> {
            val ry = when (style) { "redondos" -> 23f; "meigos" -> 18f; else -> 21f }
            iris(167f, 160f - ry, ry)
            iris(233f, 160f - ry, ry)
            both {
                when (style) {
                    "gatinho" -> {
                        line("M148,156 C151,137 177,134 187,149", lash, 5f)
                        fill(path("M150,150 C144,150 138,146 134,140 C136,152 142,158 150,158 Z"), lash)
                    }
                    "cilios" -> {
                        line("M147,152 C151,136 178,133 187,150", lash, 5f)
                        line("M148,150 L139,146 M151,144 L143,137 M157,140 L152,131", lash, 2.8f)
                    }
                    "meigos" -> {
                        line("M147,153 C153,140 178,138 187,154", lash, 4.6f)
                        line("M148,152 L141,154", lash, 2.6f)
                    }
                    "redondos" -> line("M147,150 C151,133 179,131 188,149", lash, 4.4f)
                    else -> {
                        line("M147,152 C151,136 178,133 187,150", lash, 4.8f)
                        line("M148,151 L141,147 M151,145 L145,140", lash, 2.6f)
                    }
                }
                line("M157,${160 + ry.toInt() + 1} C163,${160 + ry.toInt() + 3} 171,${160 + ry.toInt() + 3} 176,${160 + ry.toInt()}", skin.outline(), 1.6f)
            }
        }
    }
}

fun Doll.brows(style: String, hair: Color) {
    val c = hair.shade(0.55f)
    both {
        when (style) {
            "retas" -> line("M152,126 L180,125", c, 3f)
            "bravinhas" -> line("M151,119 C160,120 172,124 181,130", c, 3f)
            "tristinhas" -> line("M150,130 C158,124 168,120 180,120", c, 3f)
            "grossas" -> line("M151,126 C159,119 171,118 181,123", c, 5.4f)
            else -> line("M151,126 C159,120 171,119 181,123", c, 2.6f)
        }
    }
}

fun Doll.mouth(style: String, lip: Color) {
    val ink = Color(0xFF7A2A38)
    when (style) {
        "aberto" -> {
            val m = path("M188,190 C194,193 206,193 212,190 C211,204 189,204 188,190 Z")
            shape(m, Color(0xFFB4364C), 2f) { oval(200f, 203f, 8f, 5f, Color(0xFFFF9DA6)) }
        }
        "gatinho" -> line("M189,191 C191,197 198,197 200,191 C202,197 209,197 211,191", ink, 2.4f)
        "biquinho" -> { oval(200f, 195f, 4.6f, 4f, lip); ovalLine(200f, 195f, 4.6f, 4f, ink, 1.6f) }
        "batom" -> shape(path("M188,193 C192,188 197,188 200,190 C203,188 208,188 212,193 C207,201 193,201 188,193 Z"), lip, 1.5f) {
            line("M188,193 C195,195 205,195 212,193", ink, 1.3f)
        }
        "linguinha" -> {
            shape(path("M197,194 L206,194 C207,203 197,203 197,194 Z"), Color(0xFFFF8E9B), 1.5f)
            line("M188,191 C193,197 207,197 212,191", ink, 2.4f)
        }
        "serio" -> line("M193,194 L207,194", ink, 2.4f)
        else -> line("M189,191 C194,198 206,198 211,191", ink, 2.4f)
    }
    line("M199,178 L201,178", Color(0xFFB4505A).copy(alpha = 0.6f), 2f)
}

fun Doll.faceDetail(style: String, skin: Color) {
    val pink = Color(0xFFFF7F92)
    fun blush() = both { scope.clipPath(sym(FACE)) { oval(149f, 189f, 13f, 7f, pink.copy(alpha = 0.36f)) } }
    fun freckles() = both {
        val c = skin.shade(0.5f)
        dot(143f, 184f, 1.7f, c); dot(150f, 188f, 1.7f, c); dot(157f, 184f, 1.7f, c); dot(147f, 194f, 1.5f, c); dot(155f, 192f, 1.5f, c)
    }
    when (style) {
        "corado" -> blush()
        "tracinhos" -> { blush(); both { line("M139,190 L143,183 M145,191 L149,184 M151,191 L155,184", pink.shade(0.2f), 1.6f) } }
        "sardas" -> freckles()
        "sardascorado" -> { blush(); freckles() }
        "coracao" -> { blush(); heart(144f, 189f, 5f, Color(0xFFE0416F)) }
        "estrelinha" -> { blush(); star(144f, 188f, 6f, Color(0xFFFFC94D), outlined = true) }
        "pintinha" -> { blush(); dot(216f, 200f, 1.9f, Color(0xFF5A2A2E)) }
        "curativo" -> {
            blush()
            shape(path("M192,166 L208,166 C211,166 211,175 208,175 L192,175 C189,175 189,166 192,166 Z"), Color(0xFFF7A98C), 1.5f) { dot(197f, 169f, 0.9f, Color.White); dot(203f, 169f, 0.9f, Color.White); dot(197f, 173f, 0.9f, Color.White); dot(203f, 173f, 0.9f, Color.White) }
        }
    }
}

fun Doll.socks(style: String, color: Color, skin: Color) {
    val top = when (style) {
        "soquete" -> 474f
        "canomedio", "renda" -> 446f
        "tresquartos", "listradas" -> 396f
        "meiacalca", "arrastao" -> 300f
        else -> return
    }
    both {
        val leg = path(LEG)
        scope.clipPath(leg) {
            if (style == "arrastao") {
                for (i in -20..60) {
                    line("M${100 + i * 10},300 L${200 + i * 10},520", color.outline(), 1f)
                    line("M${200 + i * 10},300 L${100 + i * 10},520", color.outline(), 1f)
                }
            } else {
                scope.drawRect(if (style == "meiacalca") color.copy(alpha = 0.86f) else color, Offset(150f, top), Size(60f, 230f))
                fill(path("M191,300 L210,300 L210,520 L191,520 C195,450 195,380 191,300 Z"), color.shade(0.16f))
            }
            if (style == "listradas") for (y in 402..510 step 14) {
                scope.drawRect(if (color.red + color.green + color.blue > 2.4f) Color(0xFFF06A9B) else Color.White, Offset(150f, y.toFloat()), Size(60f, 6f))
            }
        }
        scope.drawPath(leg, (if (style == "arrastao") skin else color).outline(), style = Stroke(2.4f))
        when (style) {
            "meiacalca", "arrastao" -> Unit
            "renda" -> blob((0..4).map { Triple(176 + it * 5, 446, 4) }, color.light(0.4f), 1.5f)
            else -> line("M${if (top < 420) 171 else if (top < 460) 174 else 176},$top L198,$top", color.outline(), 2.2f)
        }
    }
}
