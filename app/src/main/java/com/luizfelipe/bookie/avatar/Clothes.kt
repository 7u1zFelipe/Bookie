package com.luizfelipe.bookie.avatar

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

private const val SHORT = "M177,235 C160,232 151,247 145,265 L168,278 C173,264 178,250 177,235 Z"
private const val LONG = "M177,235 C158,232 151,249 146,267 C141,287 134,303 126,317 L145,328 C155,308 164,292 170,274 C175,260 178,248 177,235 Z"
private const val PUFF = "M179,235 C158,224 137,239 141,263 C146,274 161,279 169,274 C177,262 181,248 179,235 Z"
private const val BELL = "M177,235 C158,232 151,249 146,267 C139,288 124,304 112,322 C122,336 142,340 154,330 C159,310 166,292 170,274 C175,260 178,248 177,235 Z"
private const val LOOSE = "M179,234 C154,229 146,248 140,268 C134,288 127,302 120,315 C124,325 138,331 148,328 C160,310 168,294 173,274 C178,260 181,248 179,234 Z"

private const val TEE = "M200,243 C191,242 186,237 185,230 C176,233 169,235 164,240 L168,270 C172,282 173,300 170,326 C180,331 190,332 200,332"
private const val TANK = "M200,262 C189,262 183,252 182,236 L173,236 C174,252 171,262 168,268 C173,282 174,300 170,326 C180,331 190,332 200,332"
private const val WIDE = "M200,240 C191,239 186,235 185,229 C175,232 167,234 161,240 L165,272 C166,292 163,310 160,328 C172,338 188,339 200,339"

private fun Doll.folds(d: String, c: Color) = line(d, c.outline().copy(alpha = 0.42f), 1.6f)
private fun contrast(c: Color) = if (c.luminance() > 0.72f) Color(0xFFF58BB0) else Color(0xFFFFFAF2)

private fun Doll.sideShade(c: Color) = fill(path("M222,220 L260,220 L260,345 L214,345 C224,310 218,280 224,250 Z"), c.shade(0.14f))

/** Tecido do corpo da blusa. */
fun Doll.topBody(style: String, c: Color) {
    fun Doll.tee(d: String = TEE) = cloth(sym(d), c) {
        sideShade(c)
        folds("M174,300 C180,304 186,304 190,302 M226,288 C220,294 214,296 210,296", c)
    }
    when (style) {
        "camiseta" -> tee()
        "babylook" -> {
            tee(); line("M186,231 C187,241 194,245 200,245 C206,245 213,241 214,231", contrast(c), 3f)
            heart(200f, 274f, 10f, contrast(c), true)
        }
        "listrada" -> cloth(sym(TEE), c) {
            for (y in 256..330 step 14) fill(path("M150,$y L250,$y L250,${y + 6} L150,${y + 6} Z"), contrast(c))
            sideShade(Color(0x22A03060))
        }
        "regata" -> tee(TANK)
        "alcinha" -> {
            both { line("M183,254 L181,236", c.outline(), 5f); line("M183,254 L181,236", c, 2.6f) }
            tee("M200,260 C194,252 184,250 176,254 C173,262 171,268 169,272 C173,284 174,302 170,326 C180,331 190,332 200,332")
            line("M176,256 C184,252 194,254 200,262 C206,254 216,252 224,256", contrast(c), 2f)
        }
        "cropped" -> {
            tee("M200,243 C191,242 186,237 185,230 C176,233 169,235 164,240 L168,266 L171,274 C182,278 190,278 200,278")
            line("M172,269 C182,273 218,273 228,269", c.outline().copy(alpha = 0.5f), 1.6f)
        }
        "cropfranzido" -> {
            cloth(sym("M200,260 C192,254 180,252 170,256 L168,266 L171,274 C182,278 190,278 200,278"), c) {
                sideShade(c)
                folds("M180,258 L182,274 M190,258 L191,277 M210,258 L209,277 M220,258 L218,274", c)
            }
            bow(200f, 262f, 9f, contrast(c))
        }
        "ciganinha" -> {
            tee("M200,262 C188,262 176,258 166,250 L168,274 C173,286 174,302 170,326 C180,331 190,332 200,332")
            cloth(sym("M200,254 C186,254 172,250 160,243 C154,252 150,262 150,270 C158,276 164,270 170,276 C176,280 182,274 188,280 C192,282 196,278 200,280"), c) {
                folds("M168,256 L166,270 M182,260 L181,274 M200,260 L200,276 M218,260 L219,274 M232,256 L234,270", c)
            }
        }
        "social" -> {
            tee()
            line("M200,243 L200,330", c.outline().copy(alpha = 0.6f), 1.6f)
            for (y in listOf(258, 276, 294, 312)) dot(204f, y.toFloat(), 2f, c.outline())
            both { shape(path("M200,244 L186,226 L178,236 L188,254 Z"), c, 2f) }
        }
        "socialgravata" -> {
            tee(); both { shape(path("M200,244 L186,226 L178,236 L188,254 Z"), c, 2f) }
            val tie = if (c.luminance() > 0.6f) Color(0xFFC2346B) else Color(0xFFFFE1EA)
            shape(path("M195,245 L205,245 L203,254 L208,290 L200,300 L192,290 L197,254 Z"), tie, 2f)
        }
        "marinheiro" -> {
            tee()
            both {
                shape(path("M200,264 L186,227 C176,230 168,234 162,240 L166,256 C178,258 190,260 200,264 Z"), contrast(c), 2f) {
                    line("M196,262 C184,254 176,252 168,250", c, 2.2f)
                }
            }
            bow(200f, 268f, 13f, Color(0xFFE0416F))
        }
        "bufante" -> {
            tee("M200,252 C188,252 180,248 178,234 C172,236 167,237 164,240 L168,270 C172,282 173,300 170,326 C180,331 190,332 200,332")
            blob((0..6).map { Triple(182 + it * 6, if (it in 2..4) 252 else 246, 4) }, contrast(c), 1.4f)
            line("M200,258 L200,328", c.outline().copy(alpha = 0.5f), 1.5f)
            for (y in listOf(270, 288, 306)) dot(200f, y.toFloat(), 2.4f, contrast(c).shade(0.2f))
        }
        "lacinho" -> { tee(); bow(200f, 248f, 15f, contrast(c)); line("M198,254 L192,280 M202,254 L208,280", contrast(c).shade(0.25f), 3.4f) }
        "golaalta" -> {
            tee(); shape(sym("M200,218 L186,218 L184,238 C190,243 196,244 200,244"), c, 2.2f) { folds("M190,220 L190,240 M196,220 L196,242 M204,220 L204,242 M210,220 L210,240", c) }
        }
        "sueter" -> {
            cloth(sym(WIDE), c) { sideShade(c); folds("M166,322 L166,336 M174,324 L174,338 M182,326 L182,338 M190,326 L190,340 M200,326 L200,340 M210,326 L210,340 M218,326 L218,338 M226,324 L226,338 M234,322 L234,336", c) }
            line("M161,322 C176,330 224,330 239,322", c.outline().copy(alpha = 0.6f), 1.8f)
            line("M185,231 C186,242 194,246 200,246 C206,246 214,242 215,231", c.shade(0.25f), 4f)
            line("M190,262 C196,268 196,276 190,282 C184,288 184,296 190,302 M210,262 C204,268 204,276 210,282 C216,288 216,296 210,302", c.shade(0.35f), 2.6f)
        }
        "moletom" -> {
            shape(path("M170,238 C172,220 184,216 200,216 C216,216 228,220 230,238 C216,248 184,248 170,238 Z"), c.shade(0.2f))
            cloth(sym(WIDE), c) { sideShade(c) }
            shape(sym("M200,292 L180,292 L170,318 C182,322 190,322 200,322"), c, 2f)
            line("M192,243 L191,266 M208,243 L209,266", contrast(c), 2.8f)
        }
        "ombrocaido" -> {
            both { line("M183,250 L181,235", c.outline(), 4.4f); line("M183,250 L181,235", Color(0xFFFFFAF2), 2.2f) }
            cloth(sym("M200,266 C184,266 170,258 156,246 C152,256 160,270 166,280 C168,300 164,314 160,328 C172,338 188,339 200,339"), c) { sideShade(c) }
            line("M158,249 C172,262 186,268 200,268 C214,268 228,262 242,249", c.shade(0.3f), 3f)
        }
        "corset" -> {
            cloth(sym("M200,262 C194,250 182,248 173,256 L170,272 C174,284 176,296 173,318 C184,324 192,328 200,332"), c) { sideShade(c) }
            line("M188,254 L190,324 M212,254 L210,324", c.outline().copy(alpha = 0.5f), 1.6f)
            for (y in 270..310 step 10) line("M195,$y L205,${y + 7} M205,$y L195,${y + 7}", contrast(c), 1.8f)
            blob((0..8).map { Triple(176 + it * 6, if (it in 3..5) 258 else 254, 3) }, contrast(c), 1.2f)
        }
        "bata" -> {
            cloth(sym("M200,250 C190,248 184,242 183,232 C174,234 168,236 164,240 L170,266 C162,290 154,312 150,334 C166,344 184,346 200,346"), c) {
                sideShade(c); folds("M176,282 L166,336 M190,276 L186,342 M210,276 L214,342 M224,282 L234,336", c)
            }
            line("M170,268 C184,274 216,274 230,268", c.outline().copy(alpha = 0.6f), 1.8f)
            flower(192f, 260f, 5f, contrast(c)); flower(208f, 260f, 5f, contrast(c))
        }
    }
}

fun Doll.topSleeves(style: String, c: Color) = both {
    val s: String? = when (style) {
        "camiseta", "babylook", "listrada", "cropped", "marinheiro" -> SHORT
        "social", "socialgravata", "golaalta" -> LONG
        "bufante", "lacinho" -> PUFF
        "sueter", "moletom" -> LOOSE
        "ombrocaido" -> "M160,247 C148,256 142,272 138,286 C132,300 126,308 120,316 C124,326 138,331 148,328 C158,312 166,296 170,280 Z"
        "bata" -> BELL
        else -> null
    }
    if (s != null) cloth(path(s), c) {
        if (style == "listrada") for (y in 246..280 step 14) fill(path("M130,$y L185,${y + 8} L185,${y + 14} L130,${y + 6} Z"), contrast(c))
        fill(path("M182,240 C172,262 166,286 150,330 L170,320 L190,262 Z"), c.shade(0.16f))
        when (style) {
            "bufante", "lacinho" -> folds("M150,262 C152,254 156,250 160,248 M160,268 C162,260 166,254 170,252", c)
            "sueter", "moletom" -> line("M120,308 L150,322", c.outline().copy(alpha = 0.6f), 1.8f)
            "social", "socialgravata" -> line("M128,309 L148,320", c.outline().copy(alpha = 0.6f), 1.8f)
        }
    }
}

/** Blusas curtas ou soltas ficam por cima da saia; as outras, por dentro. */
fun topOverBottom(style: String) = style in setOf("sueter", "moletom", "ombrocaido", "bata", "corset")

private const val PLAIN_SKIRT = "M200,290 L177,290 C168,318 152,346 142,368 C156,378 180,384 200,384"

fun Doll.bottom(style: String, c: Color) {
    fun Doll.band(color: Color = c) = shape(sym("M200,287 L176,287 L175,298 C184,301 192,301 200,301"), color, 2f)
    fun Doll.legs(d: String, inside: Doll.() -> Unit = {}) = cloth(sym(d), c) {
        fill(path("M200,350 L212,350 C216,400 212,460 206,500 L200,500 Z M224,290 L240,290 L250,500 L228,500 C234,430 232,340 224,290 Z"), c.shade(0.14f))
        fill(path("M188,350 L200,350 L200,500 L190,500 C194,450 194,390 188,350 Z"), c.shade(0.14f))
        inside()
    }
    val jean = "M184,304 C180,310 176,312 171,312 M216,304 C220,310 224,312 229,312 M200,300 L200,330"
    when (style) {
        "rodada" -> {
            cloth(sym(PLAIN_SKIRT), c) { fill(path("M222,300 L270,370 L230,386 Z"), c.shade(0.14f)); folds("M182,306 L166,372 M192,306 L187,380 M208,306 L214,380 M218,306 L234,372", c) }
            band()
        }
        "plissada" -> {
            cloth(sym("M200,290 L177,290 L146,366 L154,374 L162,368 L172,378 L181,371 L191,381 L200,373"), c) {
                both { fill(path("M184,298 L162,368 L172,380 L190,298 Z"), c.shade(0.16f)); fill(path("M196,298 L191,382 L200,376 L200,298 Z"), c.shade(0.16f)) }
                folds("M181,298 L154,374 M188,298 L172,378 M195,298 L191,381 M205,298 L209,381 M212,298 L228,378 M219,298 L246,374", c)
            }
            band()
        }
        "saiajeans" -> {
            cloth(sym("M200,290 L176,290 C168,310 162,330 158,352 C172,358 188,359 200,359"), c) { fill(path("M224,290 L246,360 L226,360 Z"), c.shade(0.16f)); folds(jean, c); line("M160,346 C176,352 224,352 240,346", c.light(0.5f), 1.6f) }
            band(); dot(200f, 294f, 2.6f, Color(0xFFFFD773))
        }
        "saiabotoes" -> {
            cloth(sym("M200,290 L176,290 C166,314 158,338 153,362 C170,369 188,370 200,370"), c) { fill(path("M224,290 L252,366 L228,370 Z"), c.shade(0.14f)) }
            band(); for (y in listOf(308, 324, 340, 356)) dot(200f, y.toFloat(), 3f, Color(0xFFFFD773))
        }
        "babados" -> {
            val hem = listOf(368, 344, 320)
            hem.forEachIndexed { i, y ->
                val w = 62 - i * 11
                cloth(sym("M200,290 L178,290 L${200 - w},$y C${200 - w * 0.8f},${y + 10} ${200 - w * 0.7f},${y + 2} ${200 - w * 0.55f},${y + 9} C${200 - w * 0.4f},${y + 13} ${200 - w * 0.2f},${y + 4} 200,${y + 10}"), c.light(i * 0.1f)) {
                    folds("M${200 - w * 0.55f},${y + 6} L${200 - w * 0.5f},${y - 8} M${200 + w * 0.55f},${y + 6} L${200 + w * 0.5f},${y - 8} M200,${y + 8} L200,${y - 6}", c)
                }
            }
            band()
        }
        "tutu" -> {
            for (i in 2 downTo 0) shape(sym("M200,290 L178,290 C160,308 ${138 - i * 8},${330 + i * 8} ${132 - i * 9},${352 + i * 9} C${142 - i * 5},${366 + i * 6} ${156 - i * 4},${358 + i * 7} 166,${370 + i * 6} C178,${376 + i * 6} 188,${366 + i * 6} 200,${374 + i * 6}"), c.light(0.12f + i * 0.2f).copy(alpha = 0.86f), 1.8f)
            band()
        }
        "midi" -> {
            cloth(sym("M200,290 L177,290 C168,330 156,390 148,430 C166,440 184,442 200,442"), c) { fill(path("M224,296 L262,436 L230,444 Z"), c.shade(0.14f)); folds("M184,306 L172,434 M208,306 L216,440 M216,306 L238,434", c) }
            band()
        }
        "saialonga" -> {
            cloth(sym("M200,290 L177,290 C166,340 152,420 142,484 C152,494 162,486 172,494 C182,499 190,490 200,496"), c) { fill(path("M224,296 L270,490 L232,500 Z"), c.shade(0.14f)); folds("M184,306 L166,488 M193,306 L186,492 M208,306 L216,492 M216,306 L240,488", c) }
            band()
        }
        "sereia" -> cloth(sym("M200,288 L176,288 C164,316 164,380 172,424 C164,452 150,476 140,492 C156,500 166,490 178,498 C188,502 194,494 200,500"), c) { fill(path("M226,290 L240,420 L266,500 L226,500 Z"), c.shade(0.14f)); folds("M180,430 L168,490 M192,430 L190,494 M208,430 L212,494 M220,430 L236,490", c) }
        "envelope" -> {
            cloth(sym("M200,290 L176,290 C166,314 158,342 154,366 C170,373 188,374 200,374"), c) { fill(path("M224,290 L252,370 L228,374 Z"), c.shade(0.14f)) }
            line("M222,292 C214,324 196,352 172,372", c.outline(), 2.2f); band(); bow(221f, 296f, 9f, c)
        }
        "shortjeans" -> {
            legs("M200,290 L176,290 C168,308 164,332 162,354 C174,360 188,360 198,357 L200,340") { folds(jean, c); line("M163,349 C174,354 188,354 198,351 M202,351 C212,354 226,354 237,349", c.light(0.55f), 2f) }
            band(); dot(200f, 294f, 2.6f, Color(0xFFFFD773))
        }
        "shortlaco" -> { legs("M200,290 L176,290 C166,310 160,336 157,358 C170,366 188,366 198,361 L200,342") { folds("M184,302 L174,356 M216,302 L226,356", c) }; band(); bow(200f, 295f, 11f, c) }
        "shortesporte" -> { legs("M200,290 L176,290 C168,308 164,326 162,346 C174,352 188,350 198,344 L200,336"); both { line("M172,302 C168,318 167,332 166,346", contrast(c), 3.4f) }; band(contrast(c)) }
        "bermuda" -> { legs("M200,290 L176,290 C166,312 163,350 162,392 C174,398 188,398 197,395 L200,348") { folds(jean, c); line("M163,386 L197,389 M203,389 L237,386", c.outline().copy(alpha = 0.5f), 1.6f) }; band() }
        "shortbalao" -> { legs("M200,290 L176,290 C154,306 150,342 160,358 C172,366 190,364 198,358 L200,344") { folds("M180,304 L166,354 M190,306 L186,358 M210,306 L214,358 M220,304 L234,354", c) }; band() }
        "shortsaia" -> { cloth(sym("M200,290 L176,290 C166,312 158,336 154,358 C168,366 186,366 200,362"), c) { fill(path("M200,300 L212,360 L188,360 Z"), c.shade(0.22f)); folds("M184,304 L174,360 M216,304 L226,360", c) }; band() }
        "jeans" -> {
            legs("M200,290 L176,290 C166,312 164,360 168,410 C169,440 171,466 172,486 C180,490 190,490 198,487 L200,350") { folds(jean + " M172,398 L184,402 M228,398 L216,402", c); line("M172,480 L198,481 M202,481 L228,480", c.light(0.5f), 2f) }
            band(); dot(200f, 294f, 2.6f, Color(0xFFFFD773))
        }
        "jeansrasgado" -> {
            legs("M200,290 L176,290 C166,312 164,360 168,410 C169,440 171,466 172,486 C180,490 190,490 198,487 L200,350") {
                folds(jean, c); both { oval(182f, 402f, 9f, 6f, Color(0xFFFFD9C2)); line("M174,399 L190,400 M174,403 L190,404", Color.White, 1.5f) }
                oval(218f, 360f, 7f, 4f, Color(0xFFFFD9C2))
            }
            band(); dot(200f, 294f, 2.6f, Color(0xFFFFD773))
        }
        "flare" -> { legs("M200,290 L176,290 C166,312 166,360 170,404 C168,440 158,470 152,496 C166,503 184,503 197,499 L200,350") { folds("M178,420 L170,496 M222,420 L230,496", c) }; band() }
        "pantalona" -> { legs("M200,288 L176,288 C160,330 152,420 148,496 C164,503 184,503 198,499 L200,350") { folds("M182,304 L172,496 M218,304 L228,496", c) }; band(); bow(200f, 294f, 10f, c) }
        "legging" -> legs("M200,290 L177,290 C166,312 165,360 171,408 C174,440 176,464 176,480 C182,484 190,484 196,481 L199,400 L200,344")
        "jogger" -> {
            legs("M200,290 L176,290 C160,316 158,372 160,420 C161,446 164,464 172,474 L172,486 C180,490 190,490 196,487 L198,474 C202,440 200,390 200,350") { line("M170,474 L198,475 M202,475 L230,474", c.outline().copy(alpha = 0.6f), 1.8f); folds("M166,400 C172,406 178,406 182,404 M234,400 C228,406 222,406 218,404", c) }
            band(); line("M196,298 L194,316 M204,298 L206,316", contrast(c), 2.4f)
        }
        "cargo" -> {
            legs("M200,290 L176,290 C162,316 160,370 162,420 C163,448 165,470 167,490 C178,495 190,495 198,491 L200,350") { folds("M184,304 C180,312 176,314 170,314 M216,304 C220,312 224,314 230,314", c) }
            both { shape(path("M160,372 L180,374 L180,404 L161,402 Z"), c.shade(0.08f), 2f) { line("M158,381 L182,383", c.outline(), 1.6f) } }; band()
        }
        "pijama" -> {
            legs("M200,290 L176,290 C162,320 160,420 160,488 C172,494 188,494 198,490 L200,350") { grid(); line("M160,480 L198,483 M202,483 L240,480", contrast(c), 3f) }
            band(); bow(200f, 295f, 9f, contrast(c))
        }
    }
}

private fun Doll.grid() {
    for (y in 310..480 step 26) for (x in 166..236 step 23) star(x + (y / 26 % 2) * 8f, y.toFloat(), 4.6f, Color(0xFFFFE9A8))
}

fun Doll.dressBody(style: String, c: Color) {
    fun Doll.skirt(d: String, marks: String) = cloth(sym(d), c) {
        fill(path("M222,292 C232,330 240,370 236,500 L290,500 L262,340 Z"), c.shade(0.13f)); folds(marks, c)
    }
    val bodice = "M200,262 C194,248 180,246 172,256 L169,272 C172,280 175,286 176,296 L200,298"
    val straps = "M181,252 C182,246 182,240 180,234"
    fun Doll.thin() = both { line(straps, c.outline(), 4.6f); line(straps, c, 2.2f) }
    val round = "M200,290 L176,290 C166,316 148,344 138,370 C150,382 160,374 170,383 C180,389 190,380 200,387"
    val roundMarks = "M182,300 L164,376 M192,302 L186,382 M208,302 L214,382 M218,302 L236,376"
    when (style) {
        "alcinha" -> {
            thin(); skirt(round, roundMarks)
            cloth(sym(bodice), c) { folds("M184,262 C186,270 188,276 190,280 M216,262 C214,270 212,276 210,280", c) }
            shape(sym("M200,288 L176,287 L176,295 C184,298 192,298 200,298"), c, 1.8f)
            line("M202,297 C206,306 204,316 208,326 M200,297 C198,306 200,312 198,320", c.outline(), 1.8f)
        }
        "babadinho" -> {
            thin()
            skirt("M200,290 L176,290 C166,318 146,352 134,382 C146,394 156,384 168,394 C180,400 190,390 200,397", "M182,300 L160,386 M192,302 L186,392 M208,302 L214,392 M218,302 L240,386")
            line("M152,346 C166,356 180,350 200,358 C220,350 234,356 248,346", c.outline().copy(alpha = 0.6f), 2f)
            cloth(sym(bodice), c); bow(200f, 292f, 13f, contrast(c))
        }
        "rodadomanga", "bonequinha", "marinheiro", "colegial" -> {
            skirt(round, roundMarks)
            cloth(sym("M200,243 C191,242 186,237 185,230 C176,233 169,235 164,240 L168,270 C172,280 175,286 176,296 L200,298"), c) { sideShade(c) }
            when (style) {
                "rodadomanga" -> shape(sym("M200,288 L176,287 L176,297 C184,300 192,300 200,300"), contrast(c), 1.8f)
                "bonequinha" -> {
                    both { shape(path("M200,246 C196,234 190,230 186,228 C176,232 174,246 182,254 C190,258 198,254 200,246 Z"), Color(0xFFFFFAF2), 2f) }
                    for (y in listOf(262, 274, 286)) dot(200f, y.toFloat(), 2.6f, Color(0xFFFFFAF2))
                    line("M142,366 C156,376 164,368 172,376 C182,382 190,374 200,380 C210,374 218,382 228,376 C236,368 244,376 258,366", Color(0xFFFFFAF2), 3f)
                }
                "marinheiro" -> {
                    both { shape(path("M200,264 L186,227 C176,230 168,234 162,240 L166,256 C178,258 190,260 200,264 Z"), contrast(c), 2f) { line("M196,262 C184,254 176,252 168,250", c, 2.2f) } }
                    bow(200f, 268f, 13f, Color(0xFFE0416F))
                    line("M146,356 C164,366 236,366 254,356", contrast(c), 3f)
                }
                "colegial" -> {
                    both { shape(path("M200,244 L186,226 L178,236 L188,254 Z"), Color(0xFFFFFAF2), 2f) }
                    bow(200f, 250f, 10f, Color(0xFFC2346B)); shape(sym("M200,288 L176,287 L176,295 C184,298 192,298 200,298"), c.shade(0.35f), 1.8f)
                }
            }
        }
        "jardineira" -> {
            cloth(sym("M200,256 L182,256 L180,290 C170,314 154,340 146,362 C164,372 184,374 200,374"), c) { fill(path("M218,290 L260,366 L228,376 Z"), c.shade(0.14f)); folds("M184,302 L172,364 M216,302 L228,364", c) }
            both { shape(path("M184,260 L178,234 L171,236 L179,262 Z"), c, 2f); dot(183f, 262f, 3f, Color(0xFFFFD773)) }
            shape(sym("M200,266 L190,266 L190,282 L200,284"), c.light(0.12f), 1.8f)
            line("M180,292 L220,292", c.outline().copy(alpha = 0.6f), 1.8f)
        }
        "tubinho" -> { thin(); cloth(sym("M200,256 C190,254 180,250 172,256 L169,272 C174,284 177,292 175,302 C166,320 164,346 166,370 C178,376 190,376 200,376"), c) { sideShade(c); fill(path("M226,300 L250,376 L222,376 Z"), c.shade(0.13f)) } }
        "longo" -> {
            thin(); skirt("M200,290 L176,290 C164,340 146,420 134,488 C146,500 158,490 170,498 C182,504 190,494 200,501", "M182,300 L156,492 M192,302 L182,496 M208,302 L218,496 M218,302 L244,492")
            cloth(sym(bodice), c); shape(sym("M200,288 L176,287 L176,295 C184,298 192,298 200,298"), c.light(0.35f), 1.8f)
        }
        "princesa" -> {
            skirt("M200,288 L176,288 C140,320 104,410 92,490 C108,504 122,492 138,502 C156,508 178,496 200,504", "M178,304 C158,350 136,430 126,496 M190,304 C182,360 174,430 170,500 M210,304 C218,360 226,430 230,500 M222,304 C242,350 264,430 274,496")
            both { shape(path("M178,292 C148,312 122,350 112,392 C126,392 132,382 142,384 C150,360 170,330 196,300 Z"), c.light(0.4f), 2f) }
            cloth(sym(bodice), c) { folds("M190,262 L192,294 M210,262 L208,294", c) }
            for (x in listOf(176, 188, 200, 212, 224)) dot(x.toFloat(), 293f, 3f, Color(0xFFFFE9A8))
            star(200f, 268f, 6f, Color(0xFFFFE9A8))
        }
        "fada" -> {
            both { line(straps, c.outline(), 4.6f); line(straps, c, 2.2f) }
            for (i in 1 downTo 0) shape(sym("M200,290 L176,290 L${134 - i * 8},${362 + i * 16} L${152 - i * 4},${356 + i * 12} L${160 - i * 4},${388 + i * 12} L176,${362 + i * 10} L186,${394 + i * 12} L200,${368 + i * 10}"), c.light(i * 0.4f), 2.2f)
            cloth(sym(bodice), c); flower(200f, 262f, 9f, Color.White, outlined = true)
        }
        "sueterdress" -> cloth(sym("M200,240 C191,239 186,235 185,229 C175,232 167,234 161,240 L166,272 C164,310 160,344 158,372 C172,380 188,381 200,381"), c) { sideShade(c); fill(path("M226,300 L256,380 L224,380 Z"), c.shade(0.13f)); line("M150,364 C176,372 224,372 250,364", c.outline().copy(alpha = 0.6f), 1.8f); folds("M190,250 L188,362 M210,250 L212,362", c) }
        "kimono" -> {
            cloth(sym("M200,238 C192,236 187,232 185,228 C174,232 167,234 162,240 L168,290 C164,350 162,420 162,484 C176,490 190,490 200,490"), c) { fill(path("M224,300 L250,490 L224,490 Z"), c.shade(0.13f)) }
            line("M186,229 C194,250 208,264 222,274 M214,229 C210,240 206,248 200,256", Color(0xFFFFFAF2), 5f); line("M206,320 C202,380 200,440 196,488", c.outline().copy(alpha = 0.6f), 2f)
            shape(sym("M200,276 L171,274 L171,304 C182,308 192,308 200,308"), contrast(c), 2.2f); line("M171,290 C190,295 210,295 229,290", c.shade(0.2f), 3.4f); flower(200f, 291f, 8f, Color(0xFFFFE1EA), outlined = true)
        }
        "ciganinha" -> {
            skirt(round, roundMarks)
            cloth(sym("M200,262 C188,262 176,258 167,250 L168,274 C172,282 175,288 176,296 L200,298"), c)
            cloth(sym("M200,254 C186,254 172,250 160,243 C154,252 150,262 150,270 C158,276 164,270 170,276 C176,280 182,274 188,280 C192,282 196,278 200,280"), c.light(0.12f)) { folds("M168,256 L166,270 M182,260 L181,274 M200,260 L200,276 M218,260 L219,274 M232,256 L234,270", c) }
        }
        "gotico" -> {
            for (i in 1 downTo 0) skirt("M200,290 L176,290 C166,316 ${146 - i * 6},${344 + i * 6} ${136 - i * 8},${368 + i * 14} C${150 - i * 6},${382 + i * 14} ${160 - i * 2},${374 + i * 14} 170,${383 + i * 14} C180,${389 + i * 14} 190,${380 + i * 14} 200,${387 + i * 14}", roundMarks)
            cloth(sym("M200,243 C191,242 186,237 185,230 C176,233 169,235 164,240 L168,270 C172,280 175,286 176,296 L200,298"), c)
            for (y in 256..284 step 9) line("M194,$y L206,${y + 6} M206,$y L194,${y + 6}", contrast(c), 1.8f)
            blob((0..5).map { Triple(185 + it * 6, 234 + (if (it in 1..4) 6 else 0), 4) }, contrast(c), 1.4f)
        }
    }
}

fun Doll.dressSleeves(style: String, c: Color) = both {
    val s: String? = when (style) {
        "rodadomanga", "marinheiro" -> SHORT
        "bonequinha", "gotico" -> PUFF
        "colegial" -> LONG
        "sueterdress" -> LOOSE
        "princesa" -> "M172,250 C156,240 142,248 144,264 C150,274 162,276 170,270 Z"
        "kimono" -> "M179,234 C156,230 146,250 138,268 C130,286 114,304 104,318 L112,362 C130,364 146,350 152,334 C160,312 168,292 173,274 C178,260 181,248 179,234 Z"
        else -> null
    }
    if (s != null) cloth(path(s), c) { fill(path("M182,240 C172,262 166,286 150,330 L170,320 L190,262 Z"), c.shade(0.16f)) }
}

/** Vestidos que pedem uma camiseta por baixo. */
fun dressOverTop(style: String) = style == "jardineira"

fun Doll.coat(style: String, c: Color) {
    if (style == "nenhum") return
    val hem = when (style) { "cardigan" -> 344; "sobretudo", "capa" -> 420; "colete" -> 318; else -> 316 }
    if (style == "capa") {
        both { shape(path("M196,236 C176,228 154,238 144,266 C130,320 122,380 116,424 C136,434 156,434 172,430 C170,370 176,300 196,236 Z"), c) { folds("M160,260 C148,320 144,370 140,428", c) } }
        bow(200f, 240f, 13f, contrast(c)); return
    }
    both {
        val low = if (hem > 400) 136 else 161
        cloth(path("M187,229 C176,231 167,234 161,240 L165,272 C167,292 164,300 $low,$hem C168,${hem + 5} 176,${hem + 5} 183,${hem + 3} C185,310 180,276 190,250 Z"), c) {
            fill(path("M184,250 C178,280 182,310 178,430 L190,430 L194,250 Z"), c.shade(0.16f))
        }
        if (style != "colete") cloth(path(if (style == "jeans" || style == "couro" || style == "blazer") LONG else LOOSE), c) {
            fill(path("M182,240 C172,262 166,286 150,330 L170,320 L190,262 Z"), c.shade(0.16f))
            line("M118,307 L150,322", c.outline().copy(alpha = 0.6f), 1.8f)
        }
        when (style) {
            "jeans", "couro" -> {
                shape(path("M188,227 L176,232 L178,252 L190,244 Z"), if (style == "jeans") c.light(0.3f) else c, 2f)
                line("M166,268 L183,270 M168,310 L183,312", if (style == "jeans") c.light(0.55f) else Color(0xFFD9D3DA), 1.8f)
            }
            "blazer", "sobretudo" -> { shape(path("M188,227 L176,233 L175,254 L184,262 L190,250 Z"), c.light(0.1f), 2f); dot(181f, 286f, 2.4f, c.outline()) }
            "cardigan" -> for (y in listOf(270, 288, 306, 324)) dot(181f, y.toFloat(), 2.6f, contrast(c))
            "bomber" -> { line("M164,309 L184,313", contrast(c), 4f); line("M186,230 C182,238 184,244 188,250", contrast(c), 4f) }
            "pelucia" -> blob(listOf(Triple(186, 234, 7), Triple(179, 240, 7), Triple(181, 250, 6), Triple(124, 316, 6), Triple(132, 321, 6), Triple(141, 325, 6)), c.light(0.4f), 1.8f)
            "colete" -> line("M170,300 L182,302", c.light(0.4f), 1.8f)
        }
    }
}

fun Doll.shoes(style: String, c: Color, skin: Color) {
    val sole = Color(0xFFFFFAF2)
    fun Doll.flat(top: Int = 494) = shape(path("M174,$top C170,502 168,512 175,515 C184,518 194,517 198,513 C200,506 198,500 197,$top C192,${top + 9} 180,${top + 9} 174,$top Z"), c) { fill(path("M190,480 L204,480 L204,520 L186,520 Z"), c.shade(0.16f)) }
    fun Doll.toes() = line("M177,508 L177,512 M182,510 L182,514 M187,510 L187,514 M192,510 L192,513", skin.outline(), 1.2f)
    fun Doll.sneaker(high: Int) {
        shape(path("M175,$high C174,490 168,504 170,512 C180,516 192,516 199,512 C200,500 198,490 197,$high C190,${high + 3} 182,${high + 3} 175,$high Z"), c) { fill(path("M190,440 L204,440 L204,520 L188,520 Z"), c.shade(0.14f)) }
        shape(path("M169,508 C178,512 192,512 200,508 L200,515 C190,519 178,519 169,515 Z"), sole, 2f)
    }
    fun Doll.boot(top: Int, wide: Int = 0) = shape(path("M${172 - wide},$top C174,460 175,480 172,494 C167,504 167,512 172,516 C182,519 194,518 199,514 C201,500 198,480 ${199 + wide / 3},$top C192,${top + 4} 180,${top + 4} ${172 - wide},$top Z"), c) { fill(path("M190,${top - 5} L206,${top - 5} L206,520 L187,520 C192,480 194,440 190,$top Z"), c.shade(0.16f)); line("M168,511 C180,515 192,515 200,510", c.outline(), 2f) }
    both {
        when (style) {
            "sandalia" -> { shape(path("M171,511 C180,517 192,517 199,511 L199,516 C190,521 180,521 171,516 Z"), c, 2f); line("M173,502 C180,507 192,507 198,501", c.outline(), 7f); line("M173,502 C180,507 192,507 198,501", c, 4f); line("M176,488 C184,492 190,492 196,487", c.outline(), 5.4f); line("M176,488 C184,492 190,492 196,487", c, 2.8f); toes() }
            "sapatilha" -> flat()
            "sapatilhalaco" -> { flat(); bow(185f, 505f, 7f, contrast(c)) }
            "bailarina" -> { flat(); line("M176,496 L196,478 M196,496 L176,478 M176,478 L196,462 M196,478 L175,462", c.shade(0.15f), 2.6f) }
            "boneca" -> { flat(498); line("M175,493 C182,497 190,497 197,492", c.outline(), 6f); line("M175,493 C182,497 190,497 197,492", c, 3.4f); dot(177f, 494f, 2.2f, Color(0xFFFFD773)) }
            "tamanco" -> { shape(path("M170,508 C180,512 192,512 200,508 L200,520 C190,524 180,524 170,520 Z"), Color(0xFFC98F62), 2f); shape(path("M171,500 C178,492 192,492 199,499 L200,510 C190,514 180,514 170,510 Z"), c); dot(174f, 508f, 1.6f, Color(0xFFFFD773)); dot(185f, 510f, 1.6f, Color(0xFFFFD773)); dot(196f, 508f, 1.6f, Color(0xFFFFD773)) }
            "plataforma" -> { shape(path("M169,508 C180,512 192,512 201,508 L201,526 C190,530 180,530 169,526 Z"), c.light(0.35f), 2f); flat(496); line("M175,488 C182,492 190,492 197,487", c.outline(), 6f); line("M175,488 C182,492 190,492 197,487", c, 3.4f) }
            "chinelo" -> { shape(path("M170,511 C180,517 192,517 200,511 L200,516 C190,521 180,521 170,516 Z"), c, 2f); line("M173,502 L185,510 L198,502", c, 3.4f); toes() }
            "pantufa" -> { shape(path("M172,496 C162,502 162,518 174,518 C186,520 200,520 202,512 C203,502 200,496 197,494 C190,499 180,499 172,496 Z"), c); shape(path("M176,500 C168,484 172,478 178,498 Z"), c, 1.8f); shape(path("M190,499 C190,480 197,480 195,499 Z"), c, 1.8f); dot(179f, 508f, 1.6f, Color(0xFF451C28)); dot(189f, 508f, 1.6f, Color(0xFF451C28)); dot(184f, 512f, 1.6f, Color(0xFFF06A9B)) }
            "salto" -> { shape(path("M178,508 L188,508 L186,526 L181,526 Z"), c.shade(0.2f), 2f); shape(path("M175,496 C170,504 172,516 185,522 C197,516 200,504 197,496 C192,506 180,506 175,496 Z"), c) }
            "saltolaco" -> { shape(path("M178,508 L188,508 L186,526 L181,526 Z"), c.shade(0.2f), 2f); shape(path("M175,496 C170,504 172,516 185,522 C197,516 200,504 197,496 C192,506 180,506 175,496 Z"), c); line("M176,484 C184,488 190,488 196,483", c, 3.4f); bow(186f, 485f, 7f, c) }
            "tenis" -> { sneaker(488); line("M181,497 L191,500 M181,503 L191,505", sole, 2f) }
            "tenisalto" -> { sneaker(464); line("M181,474 L192,477 M181,481 L192,484 M181,488 L192,491 M181,495 L192,498", sole, 2f); star(177f, 480f, 0.1f, sole); shape(path("M174,506 C176,498 194,498 197,506 Z"), sole, 1.6f) }
            "tenisplataforma" -> { sneaker(486); shape(path("M168,510 C178,514 192,514 201,510 L201,526 C190,530 178,530 168,526 Z"), sole, 2f); line("M170,520 C180,524 192,524 200,520", Color(0xFFF58BB0), 2f); line("M181,496 L191,499 M181,502 L191,504", sole, 2f) }
            "oxford" -> { flat(490); line("M180,502 L191,504 M181,507 L190,509", sole, 1.8f) }
            "botinha" -> boot(462, 1)
            "botacano" -> boot(420, 2)
            "botalonga" -> boot(384, 3)
            "coturno" -> { boot(446, 1); line("M180,456 L191,459 M180,465 L191,468 M180,474 L191,477 M180,483 L191,486", sole, 2f); shape(path("M168,510 C178,514 192,514 201,510 L201,521 C190,525 178,525 168,521 Z"), c.shade(0.4f), 2f) }
            "galocha" -> { boot(432, 5); line("M168,440 C180,444 192,444 200,440", sole, 3f) }
            "ugg" -> { boot(452, 4); blob((0..5).map { Triple(171 + it * 6, 453, 6) }, c.light(0.5f), 1.6f) }
        }
    }
}
