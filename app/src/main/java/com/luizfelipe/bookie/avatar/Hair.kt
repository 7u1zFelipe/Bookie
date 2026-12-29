package com.luizfelipe.bookie.avatar

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.luminance

private const val CAP = "M200,14 C134,12 98,60 100,130 C101,162 108,184 122,196 C150,206 180,208 200,208"

/** Brilho do fio: cabelo escuro ganha cor, cabelo claro só clareia. */
private fun Color.gleam(amount: Float) = if (luminance() > 0.22f) light(amount * 1.2f) else bright(amount)

private fun Doll.lock(path: Path, c: Color, from: Float = 10f, to: Float = 400f, inside: Doll.() -> Unit = {}) =
    shape(path, c, 2.6f, Brush.verticalGradient(listOf(c, c, c.gleam(0.12f)), from, to), inside)

private fun Doll.strands(d: String, c: Color) = line(d, c.outline().copy(alpha = 0.55f), 1.8f)

private fun Doll.cap(c: Color) = lock(sym(CAP), c) {
    fill(sym("M200,120 L112,120 C112,170 130,190 200,206"), c.shade(0.32f))
}

private fun Doll.curlMarks(points: List<Pair<Int, Int>>, c: Color) = points.forEach { (x, y) ->
    line("M${x - 7},$y C${x - 6},${y - 9} ${x + 7},${y - 8} ${x + 6},${y + 1} C${x + 5},${y + 7} ${x - 2},${y + 6} ${x - 1},${y + 1}", (if (c.luminance() < 0.12f) c.gleam(0.5f) else c.outline()).copy(alpha = 0.55f), 2f)
}

private fun Doll.scrunchie(x: Float, y: Float, rx: Float = 9f, ry: Float = 7f) = shape(ellipse(x, y, rx, ry), Color(0xFFF58BB0), 2f)

private const val INNER = "M200,120 L118,120 C112,170 128,240 134,300 L200,340"

/** Parte de trás, desenhada antes do corpo. */
fun Doll.hairBack(style: String, c: Color) {
    fun long(d: String, inner: String = INNER, marks: String) = lock(sym(d), c) {
        fill(sym(inner), c.shade(0.3f))
        strands(marks, c)
        both { fill(path("M104,150 C98,200 96,250 90,300 C104,250 110,200 112,150 Z"), c.gleam(0.2f)) }
    }
    when (style) {
        "pontas" -> long(
            "M200,14 C132,10 96,60 97,135 C98,200 92,250 78,298 C66,338 44,358 48,392 C56,384 63,380 71,378 C67,392 69,404 78,412 C83,399 91,391 100,387 C98,401 100,412 109,420 C116,402 130,393 141,385 C144,397 150,404 159,408 C165,393 182,385 200,383",
            marks = "M112,170 C110,240 100,300 74,352 M124,220 C122,290 112,340 102,384 M288,170 C290,240 300,300 326,352 M276,220 C278,290 288,340 298,384 M140,300 C140,340 140,360 142,382 M260,300 C260,340 260,360 258,382",
        )
        "liso" -> long(
            "M200,14 C134,12 97,60 97,135 C97,215 92,295 88,378 C96,382 104,383 112,382 L114,372 L118,383 C132,387 146,387 156,386 L158,376 L163,387 C176,389 190,389 200,389",
            marks = "M108,170 C108,250 104,320 103,378 M122,230 C122,290 120,340 126,380 M292,170 C292,250 296,320 297,378 M278,230 C278,290 280,340 274,380",
        )
        "ondulado" -> long(
            "M200,14 C132,10 96,62 97,130 C98,165 76,182 80,214 C84,240 98,250 88,280 C80,304 64,314 72,346 C78,368 92,374 84,400 C104,400 118,388 119,370 C126,386 128,400 122,414 C144,406 157,390 159,372 C170,384 186,388 200,386",
            marks = "M108,160 C108,190 92,200 96,222 C100,248 112,256 104,284 C96,308 84,320 90,350 M126,230 C122,256 134,270 126,300 C120,322 116,340 120,368 M292,160 C292,190 308,200 304,222 C300,248 288,256 296,284 C304,308 316,320 310,350 M274,230 C278,256 266,270 274,300 C280,322 284,340 280,368",
        )
        "medio" -> long(
            "M200,14 C132,10 96,62 97,132 C98,180 94,220 84,256 C82,270 88,278 96,282 C98,274 102,270 108,268 C108,278 112,286 120,290 C126,280 136,276 146,274 C150,282 170,284 200,284",
            "M200,120 L118,120 C112,170 122,230 130,262 L200,270",
            "M110,170 C110,210 106,240 98,270 M290,170 C290,210 294,240 302,270 M124,216 C124,240 124,254 122,280 M276,216 C276,240 276,254 278,280",
        )
        "chanel" -> long(
            "M200,14 C130,10 92,60 93,134 C92,172 88,200 92,226 C104,236 128,238 146,230 C160,228 180,228 200,228",
            "M200,120 L116,120 C112,170 116,200 124,222 L200,226",
            "M106,160 C102,190 102,208 106,230 M294,160 C298,190 298,208 294,230",
        )
        "pixie" -> cap(c)
        "desfiado" -> long(
            "M200,14 C130,10 94,60 96,134 C96,170 92,190 78,212 C90,214 98,212 104,208 C102,224 96,238 88,248 C102,248 114,240 120,230 C122,242 120,250 116,260 C130,256 142,246 148,234 C164,240 184,240 200,238",
            "M200,120 L116,120 C112,170 116,200 130,224 L200,230",
            "M108,166 C106,190 100,206 92,212 M292,166 C294,190 300,206 308,212",
        )
        "cacheado" -> {
            blob(
                listOf(
                    Triple(200, 90, 86), Triple(112, 120, 26), Triple(98, 160, 27), Triple(92, 204, 28), Triple(84, 248, 28),
                    Triple(80, 292, 28), Triple(88, 334, 27), Triple(118, 356, 25), Triple(128, 300, 34), Triple(130, 240, 34), Triple(152, 362, 22),
                    Triple(288, 120, 26), Triple(302, 160, 27), Triple(308, 204, 28), Triple(316, 248, 28),
                    Triple(320, 292, 28), Triple(312, 334, 27), Triple(282, 356, 25), Triple(272, 300, 34), Triple(270, 240, 34), Triple(248, 362, 22), Triple(200, 290, 70), Triple(150, 326, 42), Triple(250, 326, 42), Triple(152, 200, 44), Triple(248, 200, 44),
                ),
                c,
            )
            curlMarks(listOf(98 to 160, 90 to 206, 82 to 250, 80 to 294, 90 to 334, 118 to 300, 118 to 246, 302 to 160, 310 to 206, 318 to 250, 320 to 294, 310 to 334, 282 to 300, 282 to 246), c)
        }
        "cachinhos" -> {
            blob(
                listOf(
                    Triple(200, 90, 88), Triple(118, 80, 28), Triple(98, 118, 29), Triple(92, 160, 29), Triple(100, 202, 28), Triple(130, 222, 26), Triple(150, 190, 40),
                    Triple(282, 80, 28), Triple(302, 118, 29), Triple(308, 160, 29), Triple(300, 202, 28), Triple(270, 222, 26), Triple(250, 190, 40),
                ),
                c,
            )
            curlMarks(listOf(94 to 118, 88 to 162, 100 to 204, 128 to 222, 306 to 118, 312 to 162, 300 to 204, 272 to 222), c)
        }
        "blackpower" -> {
            val ring = (0 until 20).map {
                val a = Math.PI * 2 / 20 * it
                Triple((200 + kotlin.math.cos(a) * 112).toInt(), (100 + kotlin.math.sin(a) * 104).toInt(), 24)
            }
            blob(ring + Triple(200, 100, 116), c)
            curlMarks(ring.filterIndexed { i, _ -> i % 2 == 0 }.map { it.first to it.second } + listOf(110 to 60, 290 to 60, 104 to 140, 296 to 140), c)
        }
        "puffs" -> {
            for (x in listOf(92, 308)) blob(
                listOf(Triple(x, 34, 40), Triple(x - 26, 14, 20), Triple(x + 24, 10, 20), Triple(x - 34, 46, 20), Triple(x + 34, 40, 18), Triple(x - 8, 68, 20), Triple(x, -4, 20)),
                c,
            )
            curlMarks(listOf(84 to 20, 102 to 44, 72 to 48, 316 to 20, 298 to 44, 328 to 48), c)
            cap(c)
        }
        "rabo" -> {
            lock(path("M196,26 C250,-34 338,-6 344,86 C348,150 330,186 344,232 C352,262 344,292 324,312 C326,296 322,288 316,282 C312,300 300,312 284,318 C292,290 286,262 284,232 C280,170 262,90 196,26 Z"), c) {
                strands("M236,16 C300,40 322,110 312,190 C306,236 318,262 314,284 M220,30 C276,70 296,140 296,210 C296,250 304,272 296,302", c)
                fill(path("M280,24 C320,50 332,100 326,150 C322,100 306,60 270,30 Z"), c.gleam(0.24f))
            }
            cap(c)
        }
        "chiquinhas" -> {
            both {
                lock(path("M114,70 C70,46 30,96 38,170 C44,226 24,270 42,326 C52,318 58,310 62,300 C66,316 72,326 82,334 C86,300 102,278 106,228 C110,176 126,120 114,70 Z"), c) {
                    strands("M92,78 C58,110 62,180 58,230 C54,270 54,290 60,306 M106,90 C82,130 86,190 80,240 C76,276 78,300 80,322", c)
                    fill(path("M62,100 C44,140 54,190 50,230 C62,190 56,140 74,96 Z"), c.gleam(0.24f))
                }
            }
            cap(c)
        }
        "chiquinhasbaixas" -> {
            cap(c)
            both {
                lock(path("M124,196 C96,190 78,216 82,248 C84,270 78,284 84,304 C92,300 98,294 100,288 C104,298 110,304 118,308 C120,284 138,262 138,234 C138,214 134,202 124,196 Z"), c) {
                    strands("M112,206 C98,230 102,260 100,284 M124,208 C116,236 120,262 116,292", c)
                }
            }
        }
        "coque" -> {
            lock(ellipse(200f, 2f, 42f, 36f), c) {
                strands("M166,0 C180,-22 222,-22 234,2 M172,16 C184,-4 216,-4 226,18 M186,28 C192,14 208,14 214,28", c)
                fill(ellipse(184f, -14f, 14f, 6f), c.gleam(0.36f))
            }
            cap(c)
        }
        "doiscoques" -> {
            both {
                lock(ellipse(118f, 24f, 33f, 31f), c) {
                    strands("M92,22 C102,2 136,2 144,24 M100,36 C108,18 130,18 136,38", c)
                    fill(ellipse(106f, 8f, 10f, 5f), c.gleam(0.36f))
                }
            }
            cap(c)
        }
        "meiopreso" -> {
            hairBack("ondulado", c)
            lock(ellipse(200f, 4f, 32f, 28f), c) { strands("M176,2 C186,-14 214,-14 224,4 M184,16 C190,2 210,2 216,18", c) }
        }
        "trancalateral", "duastrancas" -> cap(c)
    }
}

/** O que passa na frente da roupa: tranças e elásticos. */
fun Doll.hairOver(style: String, c: Color) {
    fun Doll.braid() {
        val spots = listOf(200f, 220f, 240f, 260f, 280f, 300f)
        shape(path("M110,318 C104,334 104,346 110,358 C114,352 117,350 119,346 C122,352 126,354 130,356 C134,342 130,328 126,318 Z"), c, 2.2f)
        spots.reversed().forEachIndexed { i, y ->
            val r = 15f - (spots.size - i) * 0.1f
            lock(path("M118,${y - 10} C${118 - r},${y - 12} ${116 - r},${y + 8} 118,${y + 14} C${120 + r},${y + 8} ${118 + r},${y - 12} 118,${y - 10} Z"), c) {
                strands("M118,${y - 8} C112,${y - 2} 110,${y + 2} 106,${y + 6} M118,${y - 8} C124,${y - 2} 126,${y + 2} 130,${y + 6}", c)
            }
        }
        scrunchie(118f, 317f)
    }
    when (style) {
        "duastrancas" -> both { braid() }
        "trancalateral" -> braid()
        "chiquinhasbaixas" -> both { scrunchie(123f, 200f, 10f, 8f) }
        "chiquinhas" -> both { scrunchie(112f, 74f, 10f, 13f) }
        "blackpower", "cachinhos", "cacheado" -> {
            // Cachos sobre o topo, para a franja não parecer um capacete.
            val r = if (style == "blackpower") 25f else 18f
            val spots = (0..12).map {
                val a = Math.PI + Math.PI / 12 * it
                200f + (kotlin.math.cos(a) * 97).toFloat() to 106f + (kotlin.math.sin(a) * 92).toFloat()
            }
            spots.forEach { (x, y) -> dot(x, y, r, c) }
            curlMarks(spots.filterIndexed { i, _ -> i % 2 == 1 }.map { it.first.toInt() to it.second.toInt() }, c)
        }
    }
}

private const val SKULL = "M102,166 C92,80 130,10 200,10 C270,10 308,80 298,166 "

/** Franja e topo da cabeça, na frente do rosto. */
fun Doll.hairFront(style: String, c: Color) {
    fun top(inner: String, marks: String) = lock(path(SKULL + inner + " Z"), c, 10f, 200f) {
        // Faixa de brilho que acompanha a curva da cabeça.
        fill(path("M116,84 C132,52 164,36 200,34 C236,36 268,52 284,84 C272,72 264,68 256,66 L252,74 L240,58 C228,53 214,51 200,51 L190,60 L180,53 C164,56 150,62 140,70 L136,80 L130,76 C124,78 120,81 116,84 Z"), c.gleam(0.34f))
        strands(marks, c)
    }
    when (style) {
        "lateral" -> {
            lock(path("M258,84 C284,104 294,140 290,180 C288,202 292,218 302,232 C284,230 274,208 276,180 C278,146 272,112 256,94 Z"), c) {
                strands("M270,104 C284,130 284,180 288,214", c)
            }
            top(
            "C296,140 284,112 268,92 C256,78 248,66 242,50 C236,86 204,116 160,128 C142,133 128,138 121,148 C117,155 110,162 102,166",
            "M242,50 C226,84 188,108 146,120 M236,44 C214,72 176,90 134,104 M244,48 C256,70 276,92 288,128 M242,50 C240,40 236,30 230,24",
            )
        }
        "reta" -> top(
            "C292,152 284,138 278,120 C264,130 244,134 224,133 L217,122 L210,134 C196,136 182,135 172,132 L164,120 L158,131 C144,129 132,125 122,120 C116,138 110,154 102,166",
            "M164,120 C162,96 166,70 174,50 M217,122 C220,96 218,70 212,48 M190,134 C188,110 190,90 194,74 M246,132 C250,110 246,86 238,66 M140,128 C138,108 142,88 150,72",
        )
        "meio" -> top(
            "C294,144 280,112 252,88 C228,70 206,62 200,44 C194,62 172,70 148,88 C120,112 106,144 102,166",
            "M200,44 L200,14 M196,50 C176,68 140,80 118,120 M204,50 C224,68 260,80 282,120 M198,36 C170,48 132,68 112,106 M202,36 C230,48 268,68 288,106",
        )
        "cortina" -> top(
            "C298,190 290,206 280,214 C284,180 274,142 250,118 C228,98 206,86 200,52 C194,86 172,98 150,118 C126,142 116,180 120,214 C110,206 102,190 102,166",
            "M200,52 L200,14 M196,60 C182,92 138,108 116,160 M204,60 C218,92 262,108 284,160 M198,40 C166,62 126,86 110,140 M202,40 C234,62 274,86 290,140",
        )
        "desfiada" -> top(
            "C292,150 286,134 280,112 C276,124 270,132 262,138 C262,126 260,116 254,106 C250,122 240,132 230,138 C228,124 224,114 216,106 C210,122 200,132 188,138 C188,124 184,114 178,106 C172,122 162,132 150,136 C150,126 148,118 144,110 C138,126 128,134 120,140 C116,152 110,160 102,166",
            "M254,106 C252,86 246,66 236,50 M216,106 C216,86 212,66 206,50 M178,106 C178,86 182,66 188,48 M144,110 C144,90 150,72 160,56",
        )
        "curtinha" -> top(
            "C294,140 280,116 268,104 L258,110 L250,102 L238,108 L228,100 L214,107 L202,100 L190,107 L178,100 L166,108 L154,102 L144,110 L134,104 C120,118 108,142 102,166",
            "M178,100 C178,80 184,62 190,48 M228,100 C228,80 222,62 214,48 M154,102 C152,84 158,70 166,58 M250,102 C252,84 246,70 238,58",
        )
        "caida" -> top(
            "C294,150 286,134 274,124 C262,150 240,172 222,184 C228,150 214,108 166,54 C156,84 134,112 118,132 C112,150 108,160 102,166",
            "M166,54 C214,86 252,110 262,138 M168,46 C216,68 262,96 278,122 M164,56 C200,92 232,130 230,172 M162,50 C148,80 128,104 114,130",
        )
        "coracao" -> top(
            "C296,146 288,122 276,106 C256,84 222,86 200,112 C178,86 144,84 124,106 C112,122 104,146 102,166",
            "M200,112 C200,80 200,50 200,14 M190,96 C172,70 140,70 118,104 M210,96 C228,70 260,70 282,104",
        )
        "mechas" -> {
            both {
                lock(path("M112,120 C100,160 104,210 100,262 C108,258 112,252 114,246 C116,256 120,262 126,266 C128,220 124,180 134,132 Z"), c) {
                    strands("M120,140 C112,180 114,220 112,246", c)
                }
            }
            hairFront("reta", c)
        }
        "cacheada" -> {
            top("C296,130 262,84 200,84 C138,84 104,130 102,166", "M200,14 C196,30 196,40 200,52")
            blob(listOf(Triple(118, 126, 17), Triple(136, 108, 18), Triple(162, 104, 19), Triple(190, 108, 19), Triple(218, 106, 19), Triple(244, 104, 18), Triple(266, 110, 18), Triple(283, 128, 16), Triple(200, 78, 40), Triple(154, 80, 26), Triple(246, 80, 26)), c)
            curlMarks(listOf(136 to 108, 162 to 106, 190 to 110, 218 to 108, 244 to 106, 266 to 112, 176 to 72, 226 to 72, 202 to 50), c)
        }
        else -> top(
            "C296,124 262,76 200,74 C138,76 104,124 102,166",
            "M200,74 C200,54 200,34 200,14 M164,80 C168,58 176,38 186,20 M236,80 C232,58 224,38 214,20 M132,100 C136,72 150,46 166,28 M268,100 C264,72 250,46 234,28",
        )
    }
}
