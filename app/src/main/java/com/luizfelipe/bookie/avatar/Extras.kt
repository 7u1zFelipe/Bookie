package com.luizfelipe.bookie.avatar

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale

val Gold = Color(0xFFF2BE5C)
private val Pearl = Color(0xFFFFF6EC)

fun Doll.earrings(style: String, c: Color) = both {
    val x = 122f
    when (style) {
        "bolinha" -> ball(x, 177f, 4f, c, 1.6f)
        "perola" -> { ball(x, 176f, 3f, Gold, 1.4f); ball(x, 185f, 6f, Pearl, 1.6f) }
        "argola" -> { ovalLine(x, 188f, 10f, 12f, c.outline(), 5f); ovalLine(x, 188f, 10f, 12f, c, 2.6f) }
        "argolinha" -> { ovalLine(x, 181f, 5.5f, 6.5f, c.outline(), 4.6f); ovalLine(x, 181f, 5.5f, 6.5f, c, 2.4f) }
        "coracao" -> { dot(x, 175f, 2f, Gold); heart(x, 184f, 8f, c, true) }
        "estrela" -> { dot(x, 175f, 2f, Gold); star(x, 185f, 9f, c, true) }
        "flor" -> flower(x, 180f, 10f, c, outlined = true)
        "gota" -> { dot(x, 175f, 2f, Gold); shape(path("M122,177 C118,186 114,190 115,196 C117,203 127,203 129,196 C130,190 126,186 122,177 Z"), c, 1.8f) { oval(119f, 193f, 2f, 3.4f, c.light(0.7f)) } }
        "cereja" -> { line("M122,175 C120,182 117,186 115,190 M122,175 C124,182 127,186 129,188", Color(0xFF5E8C4A), 2f); ball(115f, 193f, 5f, Color(0xFFE23B52), 1.6f); ball(129f, 191f, 5f, Color(0xFFE23B52), 1.6f) }
        "laco" -> bow(x, 180f, 8f, c)
        "pendente" -> { line("M122,174 L122,206", Gold, 2f); ball(x, 184f, 3.4f, c, 1.4f); ball(x, 194f, 4.2f, c, 1.4f); ball(x, 206f, 5.2f, c, 1.6f) }
        "lua" -> { dot(x, 175f, 2f, Gold); shape(path("M127,178 C116,178 112,192 122,199 C124,200 127,200 129,199 C121,194 120,184 127,178 Z"), c, 1.7f) }
        "borboleta" -> { shape(path("M122,184 C114,172 104,178 110,186 C104,192 114,200 122,188 Z"), c, 1.7f); shape(path("M122,184 C130,172 140,178 134,186 C140,192 130,200 122,188 Z"), c, 1.7f); line("M122,180 L122,192 M122,180 L118,175 M122,180 L126,175", c.outline(), 1.8f) }
    }
}

fun Doll.necklace(style: String, c: Color) {
    val chain = "M187,236 C188,250 194,256 200,257 C206,256 212,250 213,236"
    fun Doll.thin() { line(chain, Gold.outline(), 2.8f); line(chain, Gold, 1.5f) }
    when (style) {
        "perolas" -> for ((x, y) in listOf(186 to 236, 188 to 243, 192 to 249, 200 to 252, 208 to 249, 212 to 243, 214 to 236)) ball(x.toFloat(), y.toFloat(), 4f, Pearl, 1.4f)
        "coracao" -> { thin(); heart(200f, 261f, 7f, c, true) }
        "estrela" -> { thin(); star(200f, 261f, 7.5f, c, true) }
        "pingente" -> { thin(); shape(path("M200,256 L206,263 L200,272 L194,263 Z"), c, 1.7f) { fill(path("M200,256 L200,272 L194,263 Z"), c.light(0.5f)) } }
        "gargantilha" -> { line("M188,226 C194,231 206,231 212,226", c.outline(), 7f); line("M188,226 C194,231 206,231 212,226", c, 4.4f); heart(200f, 233f, 4f, Gold, true) }
        "lacinho" -> { line("M188,226 C194,231 206,231 212,226", c, 4f); bow(200f, 231f, 9f, c) }
        "camadas" -> { thin(); line("M185,238 C184,262 194,274 200,274 C206,274 216,262 215,238", Gold, 1.7f); ball(200f, 257f, 3f, c, 1.3f); heart(200f, 277f, 5.5f, c, true) }
        "contas" -> listOf(185 to 236, 185 to 246, 188 to 255, 193 to 262, 200 to 265, 207 to 262, 212 to 255, 215 to 246, 215 to 236).forEachIndexed { i, (x, y) -> ball(x.toFloat(), y.toFloat(), 4.4f, if (i % 2 == 0) c else c.light(0.5f), 1.4f) }
        "lua" -> { thin(); shape(path("M204,256 C193,256 190,270 199,275 C202,276 205,276 207,274 C200,270 198,262 204,256 Z"), c, 1.6f) }
        "cachecol" -> {
            shape(path("M208,250 L226,252 L230,306 L212,308 Z"), c.shade(0.06f)) { for (y in 262..300 step 14) line("M206,$y L234,$y", c.light(0.5f), 4f) }
            shape(sym("M200,216 C186,216 172,222 170,236 C172,252 188,256 200,256"), c) { line("M176,236 C188,246 212,246 224,236", c.outline().copy(alpha = 0.45f), 1.8f) }
        }
        "lenco" -> { shape(path("M174,234 C188,226 212,226 226,234 C214,246 206,258 200,268 C194,258 186,246 174,234 Z"), c, 2f) { for ((x, y) in listOf(188 to 238, 200 to 236, 212 to 238, 194 to 247, 206 to 247, 200 to 257)) dot(x.toFloat(), y.toFloat(), 1.9f, c.light(0.7f)) } }
        "gravatinha" -> bow(200f, 240f, 13f, c)
    }
}

fun Doll.bracelet(style: String, c: Color) {
    val wrist = "M131,310 C135,315 141,318 147,319"
    fun Doll.beads(a: Color, b: Color) = listOf(130f to 311f, 134.5f to 314f, 139f to 316.5f, 144f to 318.5f).forEachIndexed { i, (x, y) -> ball(x, y, 3.2f, if (i % 2 == 0) a else b, 1.3f) }
    when (style) {
        "fina" -> both { line(wrist, c.outline(), 4.4f); line(wrist, c, 2.4f) }
        "dupla" -> both { for (dy in listOf(0f, -7f)) { val d = "M${131 - dy * 0.4f},${310 + dy} C${135 - dy * 0.4f},${315 + dy} ${141 - dy * 0.4f},${318 + dy} ${147 - dy * 0.4f},${319 + dy}"; line(d, c.outline(), 4.4f); line(d, c, 2.4f) } }
        "contas" -> both { beads(c, c.light(0.55f)) }
        "perolas" -> both { beads(Pearl, Pearl) }
        "pingente" -> both { line(wrist, Gold.outline(), 3.6f); line(wrist, Gold, 1.9f); heart(139f, 323f, 4.4f, c, true) }
        "relogio" -> { line(wrist, c.outline(), 7f); line(wrist, c, 4.6f); ball(139f, 315f, 6f, Color(0xFFFFFAF2), 2f); line("M139,315 L139,311 M139,315 L142,316", Color(0xFF451C28), 1.2f) }
        "laco" -> { line(wrist, c, 3f); bow(139f, 315f, 7f, c) }
        "luvas" -> both { shape(path("M147,300 C142,316 134,322 124,327 C118,338 124,346 131,342 C138,346 146,334 150,324 C153,316 156,310 158,304 Z"), c, 2f) }
    }
}

fun Doll.glasses(style: String, c: Color) {
    val lens = Color.White.copy(alpha = 0.22f)
    when (style) {
        "redondo" -> { both { dot(166f, 161f, 25f, lens); ovalLine(166f, 161f, 25f, 25f, c, 3.4f); line("M141,158 L128,154", c, 3f) }; line("M191,158 C196,154 204,154 209,158", c, 3.2f) }
        "quadrado" -> { both { val p = path("M144,142 L186,142 C190,142 191,146 190,152 L187,176 C186,180 183,182 178,182 L152,182 C147,182 144,180 143,176 L140,150 C139,144 140,142 144,142 Z"); fill(p, lens); scope.drawPath(p, c, style = androidx.compose.ui.graphics.drawscope.Stroke(3.6f)); line("M140,152 L128,152", c, 3f) }; line("M190,154 L210,154", c, 3.4f) }
        "gatinho" -> { both { val p = path("M134,140 C150,142 176,142 188,148 C192,160 186,180 168,182 C148,182 140,166 134,140 Z"); fill(p, lens); scope.drawPath(p, c, style = androidx.compose.ui.graphics.drawscope.Stroke(3.8f)) }; line("M188,154 C196,150 204,150 212,154", c, 3.4f) }
        "coracao" -> { both { heart(166f, 160f, 25f, c.copy(alpha = 0.42f), true); line("M138,152 L128,150", c.outline(), 3f) }; line("M190,154 L210,154", c.outline(), 3f) }
        "sol" -> { both { shape(ellipse(166f, 161f, 26f, 23f), c, 2.6f) { fill(path("M146,150 L160,138 L172,138 L150,162 Z"), c.light(0.35f)) }; line("M141,156 L128,153", c.outline(), 3f) }; line("M191,157 C196,153 204,153 209,157", c.outline(), 3.4f) }
        "naTesta" -> { both { shape(ellipse(166f, 74f, 25f, 19f), c, 2.6f) { fill(path("M148,66 L160,54 L172,54 L152,76 Z"), c.light(0.35f)) } }; line("M191,70 C196,66 204,66 209,70", c.outline(), 3.4f) }
        "meiolua" -> { both { line("M144,164 C146,182 184,184 188,164", c, 3.4f); line("M144,164 L128,154", c, 2.6f) }; line("M188,164 C194,158 206,158 212,164", c, 3f) }
    }
}

/** Orelhas, chapéus e enfeites. Alguns têm uma parte atrás da cabeça. */
fun Doll.headBack(style: String, c: Color) {
    when (style) {
        "chapeupalha" -> shape(ellipse(200f, 78f, 138f, 34f), c.shade(0.2f))
        "lacogrande" -> Unit
        "veu" -> shape(sym("M200,20 C140,16 92,70 90,150 C84,250 76,350 66,430 C96,444 150,444 200,440"), Color(0xFFFFFCFA).copy(alpha = 0.72f), 2f)
    }
}

fun Doll.head(style: String, c: Color, hair: Color) {
    fun Doll.band(w: Float = 9f) { val d = "M106,104 C118,42 160,22 200,22 C240,22 282,42 294,104"; line(d, c.outline(), w + 4f); line(d, c, w) }
    when (style) {
        "rosa" -> {
            for (a in 0 until 6) scope.rotate(a * 60f, Offset(272f, 78f)) { dot(272f, 63f, 12.5f, c.outline()); dot(272f, 63f, 10.8f, c.light(0.12f)) }
            dot(272f, 78f, 15f, c); ovalLine(272f, 78f, 11f, 10f, c.outline(), 1.9f); ovalLine(273f, 79f, 6f, 5.4f, c.outline(), 1.8f); dot(273f, 79f, 2f, c.outline())
            shape(path("M256,94 C246,96 242,104 244,110 C254,110 260,104 262,96 Z"), Color(0xFF8DB37A), 1.8f)
        }
        "margaridas" -> { flower(266f, 70f, 15f, Color.White, outlined = true); flower(284f, 96f, 11f, Color.White, outlined = true); flower(244f, 52f, 10f, c, outlined = true) }
        "coroaflores" -> listOf(118 to 74, 138 to 50, 166 to 34, 200 to 28, 234 to 34, 262 to 50, 282 to 74).forEachIndexed { i, (x, y) -> flower(x.toFloat(), y.toFloat(), if (i % 2 == 0) 15f else 13f, if (i % 2 == 0) c else c.light(0.6f), outlined = true) }
        "laco" -> bow(268f, 60f, 27f, c)
        "lacogrande" -> bow(200f, 18f, 46f, c)
        "presilhas" -> { both { line("M118,112 L142,100", c.outline(), 8f); line("M118,112 L142,100", c, 5f) }; star(276f, 96f, 9f, Color(0xFFFFD773), true) }
        "coracoes" -> { heart(270f, 78f, 11f, c, true); heart(286f, 100f, 8f, c.light(0.35f), true) }
        "tiara" -> band()
        "tiaralaco" -> { band(7f); bow(248f, 36f, 21f, c) }
        "perolas" -> listOf(110 to 92, 119 to 74, 131 to 58, 146 to 45, 163 to 35, 181 to 29, 200 to 27, 219 to 29, 237 to 35, 254 to 45, 269 to 58, 281 to 74, 290 to 92).forEach { (x, y) -> ball(x.toFloat(), y.toFloat(), 7f, Pearl, 1.7f) }
        "coroa" -> {
            shape(path("M154,38 L146,-14 L172,10 L200,-26 L228,10 L254,-14 L246,38 C222,28 178,28 154,38 Z"), c) { fill(path("M214,-20 L260,-20 L250,44 L220,36 Z"), c.shade(0.18f)) }
            ball(146f, -14f, 5f, Color(0xFFFF9DBB), 1.6f); ball(200f, -26f, 6f, Color(0xFFFF9DBB), 1.6f); ball(254f, -14f, 5f, Color(0xFFFF9DBB), 1.6f)
            shape(path("M200,2 L208,13 L200,24 L192,13 Z"), Color(0xFFE0416F), 1.7f); dot(174f, 22f, 4f, Color(0xFF7CC6E8)); dot(226f, 22f, 4f, Color(0xFF7CC6E8))
        }
        "tiaraprincesa" -> {
            line("M122,74 C146,42 254,42 278,74", c.outline(), 7f); line("M122,74 C146,42 254,42 278,74", c, 4f)
            shape(path("M160,52 C164,34 176,34 180,46 C184,18 216,18 220,46 C224,34 236,34 240,52 C216,44 184,44 160,52 Z"), c, 2f); ball(200f, 36f, 6f, Color(0xFFFF9DBB), 1.6f)
        }
        "gatinho" -> both { shape(path("M112,76 C104,40 108,10 114,-8 C134,2 152,18 164,30 C142,40 124,54 112,76 Z"), hair) { fill(path("M122,56 C118,34 120,18 122,10 C134,18 142,26 150,34 C138,40 130,46 122,56 Z"), Color(0xFFFFB3C6)) } }
        "tiaragato" -> { band(6f); both { shape(path("M120,64 C114,36 116,14 120,0 C136,8 148,18 158,30 C142,38 130,48 120,64 Z"), c) { fill(path("M127,48 C124,32 126,20 128,14 C136,18 142,24 148,30 C140,34 132,40 127,48 Z"), Color(0xFFFFD6E2)) } } }
        "coelhinha" -> { band(6f); both { shape(path("M150,36 C126,0 124,-46 142,-48 C164,-48 176,-6 176,28 Z"), c) { fill(path("M154,28 C138,0 136,-32 145,-34 C158,-32 166,-4 167,26 Z"), Color(0xFFFFB3C6)) } } }
        "ursinho" -> { band(6f); both { shape(ellipse(130f, 34f, 23f, 22f), c) { oval(130f, 36f, 13f, 12f, c.light(0.5f)) } } }
        "chifrinhos" -> both { shape(path("M130,56 C118,36 118,14 130,0 C130,20 142,32 154,38 Z"), c) }
        "unicornio" -> { shape(path("M184,40 L204,-44 L222,40 C210,32 196,32 184,40 Z"), c.light(0.3f)) { line("M184,26 L226,14 M188,8 L222,-4 M194,-14 L216,-22", c, 3.4f) }; flower(176f, 40f, 12f, c, outlined = true); flower(232f, 40f, 12f, c.light(0.5f), outlined = true); flower(204f, 36f, 11f, Color.White, outlined = true) }
        "boina" -> { shape(path("M98,72 C84,30 150,-16 222,-8 C290,0 318,38 298,66 C270,44 160,36 98,72 Z"), c) { fill(path("M240,-6 C300,10 316,44 298,70 L262,52 C280,34 270,10 240,-6 Z"), c.shade(0.16f)) }; line("M206,-8 C206,-18 212,-22 218,-22", c.outline(), 5f) }
        "chapeupalha" -> {
            shape(path("M62,84 C90,58 310,58 338,84 C330,104 292,84 200,82 C108,84 70,104 62,84 Z"), c) { folds() }
            shape(path("M124,70 C122,-2 160,-24 200,-24 C240,-24 278,-2 276,70 C240,60 160,60 124,70 Z"), c) { line("M126,40 C160,30 240,30 274,40 M130,16 C160,6 240,6 270,16 M146,-6 C170,-14 230,-14 254,-6", c.outline().copy(alpha = 0.3f), 1.6f) }
            line("M124,62 C160,51 240,51 276,62", Color(0xFFF06A9B), 11f); bow(262f, 56f, 16f, Color(0xFFF06A9B))
        }
        "bucket" -> { shape(path("M130,56 C130,6 156,-14 200,-14 C244,-14 270,6 270,56 Z"), c); shape(path("M130,46 C150,38 250,38 270,46 C288,64 300,82 306,100 C260,74 140,74 94,100 C100,82 112,64 130,46 Z"), c) { fill(path("M270,40 L310,104 L250,80 Z"), c.shade(0.16f)) }; flower(176f, 20f, 10f, Color.White, outlined = true) }
        "touca" -> { blob(listOf(Triple(200, -22, 20), Triple(186, -26, 12), Triple(214, -26, 12), Triple(200, -36, 10)), c.light(0.5f)); shape(path("M104,86 C100,14 150,-10 200,-10 C250,-10 300,14 296,86 Z"), c) { line("M140,-4 C130,30 128,60 128,90 M170,-10 C164,24 164,60 164,90 M230,-10 C236,24 236,60 236,90 M260,-4 C270,30 272,60 272,90", c.outline().copy(alpha = 0.35f), 2f) }; shape(path("M98,72 C150,54 250,54 302,72 L302,98 C250,80 150,80 98,98 Z"), c.light(0.25f)) }
        "bruxa" -> { shape(path("M130,60 C150,20 168,-10 176,-44 C190,-50 226,-40 246,-20 C232,-22 222,-20 220,-14 C236,14 256,36 270,60 Z"), c) { line("M128,50 C160,38 240,38 272,50", Color(0xFFF2BE5C), 12f) }; shape(path("M62,80 C110,48 290,48 338,80 C290,72 110,72 62,80 Z"), c); star(200f, 40f, 11f, Color(0xFFFFE9A8), true) }
        "formatura" -> { shape(path("M130,62 C130,40 150,30 200,30 C250,30 270,40 270,62 C240,52 160,52 130,62 Z"), c.shade(0.1f)); shape(path("M200,-24 L300,14 L200,46 L100,14 Z"), c); line("M200,14 C240,16 272,20 280,30 L280,62", Gold, 3f); shape(path("M276,60 L284,60 L287,80 L273,80 Z"), Gold, 1.8f) }
        "fones" -> { val d = "M108,140 C94,60 140,4 200,4 C260,4 306,60 292,140"; line(d, c.outline(), 12f); line(d, c, 8f); both { shape(path("M112,126 C94,122 88,140 90,160 C90,180 98,192 114,188 Z"), c) { oval(103f, 157f, 5f, 16f, c.light(0.4f)) } } }
        "bandana" -> { shape(path("M106,104 C112,40 154,18 200,18 C246,18 288,40 294,104 C270,66 236,52 200,52 C164,52 130,66 106,104 Z"), c) { for (x in 110..290 step 22) for (y in 24..100 step 18) dot(x + (y / 18 % 2) * 11f, y.toFloat(), 3f, c.light(0.75f)) }; bow(200f, 22f, 20f, c) }
        "veu" -> listOf(150 to 32, 175 to 24, 200 to 21, 225 to 24, 250 to 32).forEach { (x, y) -> flower(x.toFloat(), y.toFloat(), 14f, c.light(0.5f), outlined = true) }
        "halo" -> { ovalLine(200f, -26f, 50f, 13f, c.outline(), 11f); ovalLine(200f, -26f, 50f, 13f, c, 7f) }
        "sapinho" -> { shape(path("M104,88 C100,18 150,-2 200,-2 C250,-2 300,18 296,88 C260,58 140,58 104,88 Z"), Color(0xFF9CCB7E)); both { shape(ellipse(150f, 4f, 20f, 19f), Color(0xFF9CCB7E)); dot(150f, 3f, 11f, Color.White); dot(152f, 4f, 6.5f, Color(0xFF451C28)) }; line("M184,36 C192,43 208,43 216,36", Color(0xFF451C28), 2.4f) }
    }
}

private fun Doll.folds() = line("M80,84 C130,68 270,68 320,84", Color(0x33451C28), 1.6f)

fun Doll.wings(style: String, c: Color) = if (style == "mochila") wing(style, c) else scope.scale(1.22f, 1.22f, Offset(200f, 290f)) { wing(style, c) }

private fun Doll.wing(style: String, c: Color) = when (style) {
    "fada" -> both { shape(path("M184,262 C150,200 76,190 60,226 C52,262 110,292 178,284 Z"), c.copy(alpha = 0.62f)) { fill(path("M170,266 C140,226 96,214 80,232 C84,256 130,272 170,266 Z"), Color.White.copy(alpha = 0.45f)) }; shape(path("M182,284 C130,290 84,320 98,352 C122,372 166,330 186,296 Z"), c.copy(alpha = 0.62f)) }
    "anjo" -> both { shape(path("M184,258 C150,206 90,190 48,206 C56,220 60,226 70,232 C62,236 60,238 58,244 C68,254 76,258 86,260 C80,266 80,270 80,276 C100,290 150,296 184,280 Z"), Color(0xFFFFFCF6)) { line("M70,232 C100,236 130,246 160,264 M86,260 C110,262 136,268 160,276", Color(0x40A07080), 1.8f) } }
    "borboleta" -> both { shape(path("M186,266 C160,180 70,160 52,210 C44,254 110,290 180,284 Z"), c) { oval(94f, 218f, 18f, 13f, c.light(0.65f)); oval(128f, 240f, 11f, 8f, c.light(0.65f)) }; shape(path("M184,284 C130,286 78,326 96,364 C128,386 172,332 188,298 Z"), c.shade(0.12f)) { oval(122f, 332f, 13f, 11f, c.light(0.65f)) } }
    "morcego" -> both { shape(path("M184,262 C150,226 110,206 54,204 C68,222 70,236 66,254 C84,250 94,256 98,272 C114,264 126,270 132,286 C150,276 170,278 184,284 Z"), c) { line("M184,266 C140,240 100,222 62,208 M184,270 C150,262 120,262 98,270", c.outline(), 1.8f) } }
    "mochila" -> { shape(sym("M200,232 L160,236 C148,244 146,300 152,322 C168,330 188,330 200,330"), c); both { line("M180,232 C172,252 170,272 172,296", c.outline(), 9f); line("M180,232 C172,252 170,272 172,296", c, 5.6f) } }
    else -> Unit
}

/** Alças da mochila passam por cima da roupa. */
fun Doll.backStraps(style: String, c: Color) {
    if (style == "mochila") both { line("M178,233 C172,250 171,266 173,284", c.outline(), 8.5f); line("M178,233 C172,250 171,266 173,284", c, 5.4f) }
}

/** Objeto na mão direita de quem olha. */
fun Doll.held(style: String, c: Color) {
    when (style) {
        "livro" -> {
            shape(path("M252,300 L304,292 L312,350 L260,358 Z"), c) { fill(path("M250,298 L260,297 L268,358 L258,360 Z"), c.shade(0.24f)) }
            line("M262,355 L310,348", Color(0xFFFFFAF2), 4f); heart(286f, 322f, 9f, c.light(0.7f))
        }
        "livroaberto" -> {
            shape(path("M280,318 C266,306 250,306 238,310 L240,352 C252,348 268,348 281,358 C294,348 308,346 322,350 L322,308 C308,304 292,306 280,318 Z"), c)
            shape(path("M280,314 C268,303 254,303 243,306 L245,345 C256,342 270,343 281,352 C292,342 306,341 317,344 L317,304 C304,301 290,303 280,314 Z"), Color(0xFFFFFAF2), 1.8f)
            line("M280,314 L281,352 M250,316 C258,314 266,316 273,321 M251,325 C259,323 267,325 274,330 M288,321 C295,316 303,314 311,315 M288,330 C295,325 303,323 311,324", Color(0x88854055), 1.5f)
        }
        "cafe" -> { shape(path("M262,306 L298,306 L293,352 C284,356 276,356 267,352 Z"), Color(0xFFFFFAF2)); shape(path("M263,320 L297,320 L295,338 L265,338 Z"), c, 1.8f); heart(280f, 329f, 5f, Color.White); shape(path("M259,298 L301,298 L300,308 L260,308 Z"), Color(0xFF8A5A44), 2f); line("M274,290 C270,282 278,280 274,272 M286,290 C282,282 290,280 286,272", Color(0x66854055), 2f) }
        "xicara" -> { ovalLine(302f, 330f, 9f, 10f, c.outline(), 5.6f); ovalLine(302f, 330f, 9f, 10f, c, 3f); shape(path("M256,314 L300,314 C300,340 292,350 278,350 C264,350 256,340 256,314 Z"), c); oval(278f, 315f, 20f, 4.4f, Color(0xFF8A5A44)); line("M272,304 C268,296 276,294 272,286 M284,304 C280,296 288,294 284,286", Color(0x66854055), 2f) }
        "buque" -> { shape(path("M262,322 L298,322 L284,372 L276,372 Z"), Color(0xFFFFFAF2)); flower(264f, 312f, 15f, c, outlined = true); flower(296f, 312f, 15f, c.light(0.45f), outlined = true); flower(280f, 298f, 15f, Color.White, outlined = true); flower(280f, 320f, 15f, c.shade(0.12f), outlined = true); bow(280f, 346f, 10f, c) }
        "bolsa" -> { line("M264,334 C262,296 298,296 296,334", c.outline(), 7f); line("M264,334 C262,296 298,296 296,334", c, 4f); shape(path("M254,332 L306,332 L311,372 C294,378 266,378 249,372 Z"), c) { fill(path("M250,330 L310,330 L306,348 C290,354 270,354 254,348 Z"), c.light(0.14f)) }; dot(280f, 350f, 4f, Gold) }
        "gato" -> pet(Color(0xFFFFFAF2).let { if (c == Color.White) it else c }, true)
        "urso" -> pet(c, false)
        "balao" -> { line("M272,338 C300,300 334,240 350,150", Color(0xAA854055), 1.8f); heart(350f, 104f, 34f, c, true); oval(334f, 92f, 6f, 9f, c.light(0.65f)) }
        "varinha" -> { line("M270,344 L302,286", Color(0xFF854055), 6f); line("M270,344 L302,286", Color(0xFFFFFAF2), 3f); star(306f, 276f, 17f, c, true); star(328f, 302f, 5f, Color(0xFFFFE9A8)); star(284f, 262f, 5f, Color(0xFFFFE9A8)) }
        "sorvete" -> { shape(path("M266,318 L292,318 L279,360 Z"), Color(0xFFE9B577)); shape(ellipse(279f, 308f, 17f, 15f), c); shape(ellipse(279f, 290f, 13f, 12f), c.light(0.5f)); ball(279f, 276f, 4.6f, Color(0xFFE23B52), 1.6f) }
        "guardachuva" -> line("M271,346 L286,250", Color(0xFFD9A066), 5f)
    }
}

/** A sombrinha aberta fica atrás da cabeça; só o cabo aparece na frente. */
fun Doll.heldBack(style: String, c: Color) {
    if (style == "guardachuva") scope.scale(1.75f, 1.75f, Offset(292f, 336f)) {
        line("M280,300 L288,196", Color(0xFFD9A066), 2.8f)
        shape(path("M222,214 C226,160 266,138 296,142 C334,148 358,182 354,228 C344,216 332,216 322,226 C312,212 298,210 288,220 C278,208 264,206 254,214 C244,204 232,206 222,214 Z"), c) { line("M294,142 C270,164 256,188 254,214 M294,142 C290,170 288,196 288,220 M294,142 C312,168 322,196 322,226", c.outline().copy(alpha = 0.6f), 1.4f) }
    }
}

private fun Doll.pet(c: Color, cat: Boolean) {
    shape(ellipse(281f, 346f, 20f, 23f), c)
    if (cat) { shape(path("M262,312 L260,288 L276,300 Z"), c, 2f); shape(path("M300,312 L302,288 L286,300 Z"), c, 2f); line("M299,358 C318,356 320,338 312,328", c.outline(), 8f); line("M299,358 C318,356 320,338 312,328", c, 5f) }
    else { shape(ellipse(263f, 298f, 8f, 8f), c, 2f); shape(ellipse(299f, 298f, 8f, 8f), c, 2f) }
    shape(ellipse(281f, 313f, 23f, 19f), c) { if (!cat) oval(281f, 320f, 10f, 7f, c.light(0.55f)) }
    dot(273f, 312f, 2.6f, Color(0xFF451C28)); dot(289f, 312f, 2.6f, Color(0xFF451C28)); oval(281f, 317f, 2.6f, 1.9f, if (cat) Color(0xFFF06A9B) else Color(0xFF451C28))
    line("M281,319 C279,323 276,323 275,321 M281,319 C283,323 286,323 287,321", Color(0xFF451C28), 1.4f); oval(267f, 319f, 3.4f, 2f, Color(0x55FF7F92)); oval(295f, 319f, 3.4f, 2f, Color(0x55FF7F92))
    if (!cat) bow(281f, 334f, 9f, Color(0xFFF06A9B))
}

fun Doll.background(style: String, c: Color) {
    val all = Size(400f, 630f)
    val origin = Offset(0f, -80f)
    fun flat(color: Color) = scope.drawRect(color, origin, all)
    fun sky(colors: List<Color>) = scope.drawRect(Brush.verticalGradient(colors, -80f, 550f), origin, all)
    fun rect(x: Int, y: Int, w: Int, h: Int, color: Color) = scope.drawRect(color, Offset(x.toFloat(), y.toFloat()), Size(w.toFloat(), h.toFloat()))
    fun cloud(x: Int, y: Int, s: Float, color: Color = Color.White) { for ((dx, dy, r) in listOf(Triple(-26, 4, 16), Triple(-6, -8, 22), Triple(18, -2, 18), Triple(34, 8, 12))) dot(x + dx * s, y + dy * s, r * s, color); scope.drawRect(color, Offset(x - 36 * s, y + 4 * s), Size(76 * s, 16 * s)) }
    fun scatter(draw: (Float, Float, Int) -> Unit) { var i = 0; for (row in 0..9) for (col in 0..5) { draw(col * 78f + (if (row % 2 == 0) 4f else 42f), -60f + row * 68f, i++) } }
    val soft = c.light(0.55f)
    when (style) {
        "liso" -> flat(soft)
        "degrade" -> sky(listOf(c.light(0.75f), c.light(0.2f)))
        "xadrez" -> { flat(c.light(0.78f)); for (i in 0..10 step 1) { rect(i * 40, -80, 20, 630, c.copy(alpha = 0.3f)) }; for (i in 0..15) rect(0, -80 + i * 40, 400, 20, c.copy(alpha = 0.3f)) }
        "bolinhas" -> { flat(soft); scatter { x, y, i -> dot(x, y, if (i % 2 == 0) 11f else 7f, Color.White.copy(alpha = 0.75f)) } }
        "coracoes" -> { flat(soft); scatter { x, y, i -> heart(x, y, if (i % 2 == 0) 14f else 9f, if (i % 3 == 0) Color.White else c.light(0.2f)) } }
        "estrelas" -> { flat(soft); scatter { x, y, i -> star(x, y, if (i % 2 == 0) 14f else 8f, if (i % 3 == 0) Color.White else c.light(0.2f)) } }
        "flores" -> { flat(soft); scatter { x, y, i -> flower(x, y, if (i % 2 == 0) 18f else 12f, if (i % 3 == 0) Color.White else c.light(0.2f)) } }
        "raios" -> { flat(soft); for (i in 0 until 12) { val a = Math.PI * 2 / 12 * i; val b = a + Math.PI / 12; val p = Path().apply { moveTo(200f, 230f); lineTo(200f + (Math.cos(a) * 700).toFloat(), 230f + (Math.sin(a) * 700).toFloat()); lineTo(200f + (Math.cos(b) * 700).toFloat(), 230f + (Math.sin(b) * 700).toFloat()); close() }; fill(p, Color.White.copy(alpha = 0.5f)) } }
        "nuvens" -> { sky(listOf(Color(0xFFAEDCF7), Color(0xFFE9F6FF))); cloud(80, 40, 1.3f); cloud(320, 110, 1.5f); cloud(60, 230, 1f); cloud(350, 300, 1.1f); cloud(70, 440, 1.8f); cloud(300, 500, 2.2f) }
        "arcoiris" -> { sky(listOf(Color(0xFFBFE4FA), Color(0xFFFFF0F6))); listOf(0xFFFF9AA8, 0xFFFFC38F, 0xFFFFE58F, 0xFFB6E3A1, 0xFFA3D5F2, 0xFFCDB4EB).forEachIndexed { i, k -> dot(200f, 400f, 280f - i * 20, Color(k)) }; dot(200f, 400f, 160f, Color(0xFFE4F2FC)); cloud(50, 420, 1.9f); cloud(340, 420, 1.9f); rect(0, 440, 400, 110, Color(0xFFBFE3A8)) }
        "pordosol" -> { sky(listOf(Color(0xFF9D8BD6), Color(0xFFF79BB4), Color(0xFFFFCF9A), Color(0xFFFFE7B8))); dot(200f, 330f, 74f, Color(0xFFFFF0C2)); cloud(70, 150, 1.1f, Color(0x88FFFFFF)); cloud(330, 210, 1.2f, Color(0x88FFFFFF)); fill(path("M0,420 C80,370 150,400 220,384 C300,366 350,390 400,376 L400,550 L0,550 Z"), Color(0xFFB57BB0)); fill(path("M0,470 C100,430 220,466 400,430 L400,550 L0,550 Z"), Color(0xFF8C5C96)) }
        "noite" -> { sky(listOf(Color(0xFF2B2A5E), Color(0xFF6A5AA8), Color(0xFFB892CF))); dot(318f, 44f, 36f, Color(0xFFFFF3C9)); dot(302f, 36f, 32f, Color(0xFF35336C)); listOf(40 to 10, 90 to 80, 150 to -10, 60 to 160, 360 to 150, 30 to 260, 370 to 260, 240 to -20, 110 to 210, 330 to 340, 60 to 360).forEachIndexed { i, (x, y) -> star(x.toFloat(), y.toFloat(), if (i % 2 == 0) 8f else 4.6f, Color(0xFFFFF3C9)) }; fill(path("M0,460 C120,420 260,470 400,440 L400,550 L0,550 Z"), Color(0xFF4A3F82)) }
        "jardim" -> { sky(listOf(Color(0xFFBDE5F8), Color(0xFFEFF9E8))); dot(340f, 20f, 34f, Color(0xFFFFE58F)); cloud(80, 50, 1.2f); fill(path("M0,360 C90,320 180,350 260,336 C330,324 370,340 400,330 L400,550 L0,550 Z"), Color(0xFFBCE09F)); fill(path("M0,430 C120,400 280,440 400,410 L400,550 L0,550 Z"), Color(0xFF9FD085)); listOf(30 to 450, 74 to 500, 116 to 440, 310 to 446, 352 to 496, 380 to 436, 290 to 510, 40 to 530).forEachIndexed { i, (x, y) -> line("M$x,$y L$x,${y + 22}", Color(0xFF6BA35A), 3f); flower(x.toFloat(), y.toFloat(), 14f, listOf(Color(0xFFFF9DBB), Color.White, Color(0xFFFFB37C), Color(0xFFC9A7EB))[i % 4]) } }
        "cerejeira" -> { sky(listOf(Color(0xFFFFE3EC), Color(0xFFFFF6F2))); line("M-10,470 C40,380 30,260 70,150 C84,110 120,70 170,50", Color(0xFF8A5A50), 20f); line("M58,190 C30,150 20,110 14,60", Color(0xFF8A5A50), 11f); listOf(Triple(170, 30, 50), Triple(100, 10, 56), Triple(30, 20, 58), Triple(10, 90, 42), Triple(110, 80, 40), Triple(220, 0, 38), Triple(56, 70, 44)).forEachIndexed { i, (x, y, r) -> dot(x.toFloat(), y.toFloat(), r.toFloat(), if (i % 2 == 0) Color(0xFFFFB9CE) else Color(0xFFFFCEDC)) }; rect(0, 460, 400, 90, Color(0xFFF7C6D2)); scatter { x, y, i -> if (i % 2 == 0) oval(x, y, 6f, 3.6f, Color(0xFFFF9DBB)) } }
        "praia" -> { sky(listOf(Color(0xFF9FDCF5), Color(0xFFE3F7FF))); dot(70f, 30f, 36f, Color(0xFFFFE58F)); cloud(290, 60, 1.3f); rect(0, 290, 400, 120, Color(0xFF6CC5DB)); line("M20,320 C40,312 60,328 80,320 M300,340 C320,332 340,348 360,340 M40,366 C60,358 80,374 100,366", Color.White, 3f); fill(path("M0,410 C100,388 300,424 400,398 L400,550 L0,550 Z"), Color(0xFFFBE3B4)); fill(path("M0,410 C100,388 300,424 400,398 L400,408 C300,434 100,398 0,420 Z"), Color.White); star(60f, 490f, 16f, Color(0xFFFF9A8A)); line("M348,430 C340,350 350,290 372,240", Color(0xFFA9765A), 13f); for (d in listOf("M372,240 C340,210 300,214 280,244 C310,232 340,236 372,244 Z", "M372,240 C360,200 330,178 300,182 C330,196 352,216 372,244 Z", "M372,240 C380,200 400,186 420,186 L420,260 Z")) fill(path(d), Color(0xFF6FB56B)) }
        "biblioteca" -> {
            flat(Color(0xFFE7C3A4))
            val spines = listOf(0xFFF06A9B, 0xFF8CC0DE, 0xFFFFD773, 0xFFB79AD9, 0xFF9CCB9A, 0xFFC2346B, 0xFFFFB08A, 0xFFFFF3E0)
            for (shelf in 0..4) {
                val floor = 52 + shelf * 100
                rect(0, floor - 92, 400, 92, Color(0xFFC99A78)); var x = 6; var i = shelf * 3
                while (x < 394) { val w = 15 + (i * 7) % 12; val h = 56 + (i * 13) % 26; if (i % 9 != 4) { rect(x, floor - h, w, h, Color(spines[i % spines.size])); rect(x, floor - h + 10, w, 4, Color(0x66FFFFFF)); rect(x + w - 3, floor - h, 3, h, Color(0x1F451C28)) }; x += w + 2; i++ }
                rect(0, floor, 400, 9, Color(0xFFA87558))
            }
            rect(0, 461, 400, 89, Color(0xFFD9A98A)); rect(0, 461, 400, 5, Color(0xFFB98465)); scope.drawRect(Color(0x55FFF5F0), origin, all)
        }
        "quarto" -> { flat(c.light(0.7f)); for (i in 0..13) rect(i * 32, -80, 12, 520, c.copy(alpha = 0.12f)); rect(0, 440, 400, 110, Color(0xFFE9C6A6)); rect(0, 432, 400, 9, Color.White); rect(34, 20, 104, 130, Color.White); rect(42, 28, 88, 114, Color(0xFFBDE5F8)); cloud(86, 90, 0.7f); rect(83, 28, 6, 114, Color.White); rect(42, 82, 88, 6, Color.White); fill(path("M24,10 L66,10 C62,70 50,120 26,160 Z"), c.light(0.25f)); fill(path("M148,10 L106,10 C110,70 122,120 146,160 Z"), c.light(0.25f)); rect(270, 340, 140, 60, c.light(0.3f)); rect(270, 392, 140, 50, Color.White); rect(262, 280, 10, 164, Color(0xFFC99A78)); shape(ellipse(306f, 334f, 30f, 17f), Color.White, 1.8f); rect(280, 60, 80, 60, Color.White); heart(320f, 88f, 17f, c); scope.drawOval(c.light(0.45f), Offset(90f, 478f), Size(220f, 52f)) }
        "cafeteria" -> { flat(Color(0xFFFFEBDD)); rect(0, 300, 400, 160, Color(0xFFC98F72)); rect(0, 290, 400, 13, Color(0xFFA56B52)); for (i in 0..7) rect(i * 52 + 8, 316, 36, 130, Color(0xFFB87C60)); rect(0, 460, 400, 90, Color(0xFFEBD0BB)); for (i in 0..9) fill(path("M${i * 40},-80 L${i * 40 + 40},-80 L${i * 40 + 40},0 C${i * 40 + 40},24 ${i * 40},24 ${i * 40},0 Z"), if (i % 2 == 0) c.light(0.2f) else Color.White); rect(28, 60, 110, 86, Color(0xFF6B4A42)); line("M44,84 L98,84 M44,102 L118,102 M44,120 L86,120", Color(0xFFFFEBDD), 3f); heart(118f, 80f, 7f, c); line("M320,20 L320,70", Color(0xFF6B4A42), 3f); fill(path("M292,96 C294,72 346,72 348,96 Z"), c); dot(320f, 98f, 9f, Color(0xFFFFF0B8)); rect(330, 256, 34, 34, Color.White); oval(347f, 250f, 26f, 8f, Color(0xFFFF9DBB)) }
        "castelo" -> { sky(listOf(Color(0xFFCDB4EB), Color(0xFFFFD9E6), Color(0xFFFFF3E6))); cloud(60, 60, 1.2f); cloud(350, 30, 1.1f); for ((x, y, w) in listOf(Triple(40, 210, 56), Triple(304, 210, 56), Triple(104, 150, 54), Triple(242, 150, 54), Triple(160, 100, 80))) { rect(x, y, w, 340, Color(0xFFFFF6F9)); rect(x + w - 10, y, 10, 340, Color(0xFFF3DCE6)); fill(path("M${x - 8},$y L${x + w / 2},${y - 78} L${x + w + 8},$y Z"), c.light(0.15f)); fill(path("M${x + w / 2 - 8},${y + 50} L${x + w / 2 - 8},${y + 32} C${x + w / 2 - 8},${y + 20} ${x + w / 2 + 8},${y + 20} ${x + w / 2 + 8},${y + 32} L${x + w / 2 + 8},${y + 50} Z"), Color(0xFFB79AD9)) }; fill(path("M0,450 C120,420 280,420 400,450 L400,550 L0,550 Z"), Color(0xFFBCE09F)) }
        "neve" -> { sky(listOf(Color(0xFFB9D6F2), Color(0xFFF1F7FF))); for ((x, y, s) in listOf(Triple(50, 420, 1.5f), Triple(350, 420, 1.7f), Triple(110, 400, 1f), Triple(295, 398, 1f))) for (i in 0..2) { val t = y - i * 40 * s; val w = (50 - i * 10) * s; fill(path("M${x - w},$t L$x,${t - 62 * s} L${x + w},$t Z"), Color(0xFF7FB39B)); fill(path("M${x - w * 0.34f},${t - 41 * s} L$x,${t - 62 * s} L${x + w * 0.34f},${t - 41 * s} Z"), Color.White) }; fill(path("M0,430 C120,396 280,440 400,410 L400,550 L0,550 Z"), Color.White); scatter { x, y, i -> dot(x, y, if (i % 2 == 0) 5f else 3f, Color.White) } }
        "doces" -> { flat(Color(0xFFFFE7F0)); for (i in 0..4) { val x = 30 + i * 85; line("M$x,470 L$x,${340 + i % 2 * 40}", Color.White, 7f); dot(x.toFloat(), 330f + i % 2 * 40, 30f, listOf(Color(0xFFFF9DBB), Color(0xFFA3D5F2), Color(0xFFFFE58F))[i % 3]); ovalLine(x.toFloat(), 330f + i % 2 * 40, 17f, 17f, Color.White, 6f) }; cloud(80, 40, 1.4f, Color(0xFFFFC9DB)); cloud(320, 90, 1.4f, Color(0xFFCDE9F8)); fill(path("M0,450 C60,430 100,468 150,450 C210,430 260,470 310,450 C350,436 380,452 400,446 L400,550 L0,550 Z"), Color(0xFFFFB9CE)); scatter { x, y, i -> if (y > 480f) scope.rotate(i * 40f, Offset(x, y)) { drawRect(listOf(Color.White, Color(0xFFFFE58F), Color(0xFFA3D5F2))[i % 3], Offset(x - 8, y - 2), Size(16f, 5f)) } } }
        else -> flat(Color(0xFFFFE1EA))
    }
}
