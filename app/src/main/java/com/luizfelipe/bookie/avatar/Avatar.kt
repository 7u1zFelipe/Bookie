package com.luizfelipe.bookie.avatar

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.min

data class Choice(val id: String, val label: String)

private fun choices(vararg pairs: Pair<String, String>) = pairs.map { Choice(it.first, it.second) }

private val hairColors = listOf(
    "2B1B22", "4A2C2E", "6B3F36", "8C5A42", "B27A4E", "D9A766", "F2D08C", "FBEBC8", "D9793F", "B5402F",
    "8E2440", "F58BB0", "FFC2D6", "B79AD9", "7A5BB5", "7FA9E0", "7CCFC8", "9CCB9A", "B9B4C4", "F4F0F5",
)
private val clothColors = listOf(
    "FFF6E3", "FFFFFF", "FFD6E2", "F58BB0", "E0416F", "A82C4C", "F3A6A0", "FFB37C", "FFD773", "C7DDA0",
    "8FC49A", "4F8F78", "A9DDE0", "8CC0EA", "4F78B8", "2F3E6B", "CDB4EB", "8E6BBF", "C99A78", "7A4B3C", "B9B4C4", "3D323C",
)
private val shineColors = listOf(
    "F2BE5C", "D9D6E3", "E8A48E", "F06A9B", "E0416F", "FF9A5C", "FFE08A", "7DC98F", "6FC3DC", "5C82D0", "A57BD6", "FFFFFF", "4A3A44",
)

/** Cada personalização: opções de desenho, cores e a região mostrada na miniatura. */
enum class Part(
    val label: String,
    val choices: List<Choice>,
    val colors: List<String>,
    val focus: Rect,
    /** Partes que dividem o mesmo lugar no corpo, como saia, short e calça. */
    val slot: String,
    val hasPrint: Boolean = false,
) {
    SKIN("Pele", emptyList(), listOf("FFEDE1", "FFDFCC", "FBD0B4", "F2BE9C", "E3A57E", "CF8D66", "B57350", "95593D", "74432F", "553024"), HEAD, "skin"),
    EYES(
        "Olhos",
        choices("brilhantes" to "Brilhantes", "redondos" to "Redondos", "meigos" to "Meigos", "gatinho" to "Gatinho", "cilios" to "Cílios longos", "piscadinha" to "Piscadinha", "felizes" to "Felizes", "dormindo" to "Fechados"),
        listOf("6B3E2C", "8C5236", "C08A4A", "4F8F5E", "3E8E8B", "4C86C6", "7FB7E6", "7B5BB8", "D9598C", "5E5A68", "2E2228", "C23B4A"), FACE, "eyes",
    ),
    BROWS("Sobrancelhas", choices("finas" to "Finas", "retas" to "Retas", "grossas" to "Grossas", "bravinhas" to "Bravinhas", "tristinhas" to "Meigas"), emptyList(), FACE, "brows"),
    MOUTH(
        "Boca",
        choices("sorriso" to "Sorriso", "aberto" to "Sorriso aberto", "gatinho" to "Gatinho", "batom" to "Batom", "biquinho" to "Biquinho", "linguinha" to "Linguinha", "serio" to "Séria"),
        listOf("E86A83", "D9415F", "B32A45", "F59AA8", "C9735E", "8E2F55"), FACE, "mouth",
    ),
    DETAIL(
        "Detalhes",
        choices("corado" to "Corada", "nenhum" to "Nenhum", "tracinhos" to "Bem corada", "sardas" to "Sardas", "sardascorado" to "Sardas e corada", "coracao" to "Coração", "estrelinha" to "Estrelinha", "pintinha" to "Pintinha", "curativo" to "Curativo"),
        emptyList(), FACE, "detail",
    ),
    HAIR(
        "Cabelo",
        choices("pontas" to "Longo com pontas", "liso" to "Longo liso", "ondulado" to "Longo ondulado", "cacheado" to "Longo cacheado", "medio" to "Médio", "chanel" to "Chanel", "desfiado" to "Desfiado", "pixie" to "Curtinho", "cachinhos" to "Cachinhos", "blackpower" to "Black power", "puffs" to "Puffs", "rabo" to "Rabo de cavalo", "chiquinhas" to "Maria-chiquinha", "chiquinhasbaixas" to "Chiquinhas baixas", "coque" to "Coque", "doiscoques" to "Dois coques", "meiopreso" to "Meio preso", "trancalateral" to "Trança lateral", "duastrancas" to "Duas tranças"),
        hairColors, Rect(20f, -50f, 380f, 420f), "hair",
    ),
    FRINGE(
        "Franja",
        choices("lateral" to "De lado", "reta" to "Reta", "meio" to "Partida ao meio", "cortina" to "Cortininha", "desfiada" to "Desfiada", "curtinha" to "Curtinha", "caida" to "Caída no rosto", "coracao" to "Coração", "mechas" to "Reta com mechas", "cacheada" to "Cacheada", "sem" to "Sem franja"),
        hairColors, HEAD, "fringe",
    ),
    TOP(
        "Blusas",
        choices("camiseta" to "Camiseta", "babylook" to "Baby look", "listrada" to "Listrada", "regata" to "Regata", "alcinha" to "Alcinha", "cropped" to "Cropped", "cropfranzido" to "Top franzido", "ciganinha" to "Ciganinha", "social" to "Camisa social", "socialgravata" to "Camisa e gravata", "marinheiro" to "Marinheira", "bufante" to "Manga bufante", "lacinho" to "Com laço", "golaalta" to "Gola alta", "sueter" to "Suéter", "moletom" to "Moletom", "ombrocaido" to "Ombro caído", "corset" to "Corset", "bata" to "Bata"),
        clothColors, TORSO, "top", hasPrint = true,
    ),
    SKIRT(
        "Saias",
        choices("rodada" to "Rodada", "plissada" to "Plissada", "saiajeans" to "Jeans", "saiabotoes" to "Com botões", "babados" to "Babados", "tutu" to "Tutu", "envelope" to "Envelope", "midi" to "Midi", "saialonga" to "Longa", "sereia" to "Sereia"),
        clothColors, LEGS, "bottom", hasPrint = true,
    ),
    SHORTS(
        "Shorts",
        choices("shortjeans" to "Jeans", "shortlaco" to "Com laço", "shortesporte" to "Esportivo", "shortbalao" to "Balonê", "shortsaia" to "Short-saia", "bermuda" to "Bermuda"),
        clothColors, LEGS, "bottom", hasPrint = true,
    ),
    PANTS(
        "Calças",
        choices("jeans" to "Jeans", "jeansrasgado" to "Jeans rasgada", "flare" to "Flare", "pantalona" to "Pantalona", "legging" to "Legging", "jogger" to "Jogger", "cargo" to "Cargo", "pijama" to "Pijama"),
        clothColors, LEGS, "bottom", hasPrint = true,
    ),
    DRESS(
        "Vestidos",
        choices("nenhum" to "Sem vestido", "alcinha" to "Alcinha", "babadinho" to "Babadinho", "rodadomanga" to "Rodado", "bonequinha" to "Bonequinha", "marinheiro" to "Marinheiro", "colegial" to "Colegial", "jardineira" to "Jardineira", "ciganinha" to "Ciganinha", "tubinho" to "Tubinho", "sueterdress" to "Suéter longo", "longo" to "Longo", "princesa" to "Princesa", "fada" to "Fada", "gotico" to "Gótico", "kimono" to "Kimono"),
        clothColors, Rect(70f, 205f, 330f, 515f), "dress", hasPrint = true,
    ),
    COAT(
        "Casacos",
        choices("nenhum" to "Sem casaco", "cardigan" to "Cardigã", "jeans" to "Jaqueta jeans", "couro" to "Jaqueta de couro", "blazer" to "Blazer", "bomber" to "Bomber", "pelucia" to "Pelúcia", "colete" to "Colete", "sobretudo" to "Sobretudo", "capa" to "Capa"),
        clothColors, Rect(90f, 205f, 310f, 440f), "coat",
    ),
    SHOES(
        "Sapatos",
        choices("sandalia" to "Sandália", "sapatilha" to "Sapatilha", "sapatilhalaco" to "Sapatilha com laço", "bailarina" to "Bailarina", "boneca" to "Boneca", "tamanco" to "Tamanco", "plataforma" to "Plataforma", "chinelo" to "Chinelo", "salto" to "Salto", "saltolaco" to "Salto com laço", "tenis" to "Tênis", "tenisalto" to "Tênis cano alto", "tenisplataforma" to "Tênis plataforma", "oxford" to "Oxford", "botinha" to "Botinha", "botacano" to "Bota média", "botalonga" to "Bota longa", "coturno" to "Coturno", "galocha" to "Galocha", "ugg" to "Bota peluda", "pantufa" to "Pantufa de coelho", "descalca" to "Descalça"),
        clothColors, Rect(140f, 415f, 260f, 535f), "shoes",
    ),
    SOCKS(
        "Meias",
        choices("nenhuma" to "Sem meia", "soquete" to "Soquete", "canomedio" to "Cano médio", "renda" to "Com renda", "tresquartos" to "Longa", "listradas" to "Listrada", "meiacalca" to "Meia-calça", "arrastao" to "Arrastão"),
        clothColors, Rect(110f, 370f, 290f, 535f), "socks",
    ),
    HEADWEAR(
        "Cabeça",
        choices("nenhum" to "Nenhum", "rosa" to "Rosa", "margaridas" to "Margaridas", "coroaflores" to "Coroa de flores", "laco" to "Laço", "lacogrande" to "Laço grande", "presilhas" to "Presilhas", "coracoes" to "Corações", "tiara" to "Tiara", "tiaralaco" to "Tiara com laço", "perolas" to "Tiara de pérolas", "tiaraprincesa" to "Diadema", "coroa" to "Coroa", "gatinho" to "Orelhas de gato", "tiaragato" to "Tiara de gato", "coelhinha" to "Coelhinha", "ursinho" to "Ursinho", "chifrinhos" to "Chifrinhos", "unicornio" to "Unicórnio", "boina" to "Boina", "chapeupalha" to "Chapéu de palha", "bucket" to "Bucket", "touca" to "Touca", "bandana" to "Bandana", "bruxa" to "Bruxa", "formatura" to "Formatura", "fones" to "Fones", "sapinho" to "Sapinho", "veu" to "Véu", "halo" to "Auréola"),
        clothColors + "F2BE5C", Rect(60f, -50f, 340f, 230f), "headwear",
    ),
    EARRINGS(
        "Brincos",
        choices("nenhum" to "Sem brinco", "bolinha" to "Bolinha", "perola" to "Pérola", "argolinha" to "Argolinha", "argola" to "Argola", "coracao" to "Coração", "estrela" to "Estrela", "flor" to "Flor", "gota" to "Gota", "lua" to "Lua", "laco" to "Laço", "cereja" to "Cereja", "borboleta" to "Borboleta", "pendente" to "Pendente"),
        shineColors, Rect(84f, 130f, 184f, 230f), "earrings",
    ),
    NECKLACE(
        "Colares",
        choices("nenhum" to "Sem colar", "coracao" to "Coração", "estrela" to "Estrela", "lua" to "Lua", "pingente" to "Pedra", "perolas" to "Pérolas", "contas" to "Contas", "camadas" to "Camadas", "gargantilha" to "Gargantilha", "lacinho" to "Lacinho", "gravatinha" to "Laço no pescoço", "lenco" to "Lenço", "cachecol" to "Cachecol"),
        shineColors + listOf("A82C4C", "8FC49A"), Rect(140f, 205f, 260f, 325f), "necklace",
    ),
    BRACELET(
        "Pulseiras",
        choices("nenhuma" to "Sem pulseira", "fina" to "Fina", "dupla" to "Dupla", "contas" to "Contas", "perolas" to "Pérolas", "pingente" to "Pingente", "relogio" to "Relógio", "laco" to "Laço", "luvas" to "Luvas"),
        shineColors, Rect(90f, 270f, 180f, 360f), "bracelet",
    ),
    GLASSES(
        "Óculos",
        choices("nenhum" to "Sem óculos", "redondo" to "Redondo", "quadrado" to "Quadrado", "gatinho" to "Gatinho", "meiolua" to "Leitura", "coracao" to "Coração", "sol" to "De sol", "naTesta" to "Na cabeça"),
        listOf("4A2C2E", "2B1B22", "E0416F", "F58BB0", "F2BE5C", "8E6BBF", "4F78B8", "4F8F78", "FFFFFF"), HEAD, "glasses",
    ),
    WINGS(
        "Costas",
        choices("nenhum" to "Nada", "fada" to "Asas de fada", "anjo" to "Asas de anjo", "borboleta" to "Borboleta", "morcego" to "Morcego", "mochila" to "Mochila"),
        clothColors, Rect(30f, 170f, 370f, 440f), "wings",
    ),
    HELD(
        "Na mão",
        choices("nenhum" to "Nada", "livro" to "Livro", "livroaberto" to "Livro aberto", "cafe" to "Café", "xicara" to "Xícara", "buque" to "Buquê", "bolsa" to "Bolsa", "gato" to "Gatinho", "urso" to "Ursinho", "balao" to "Balão", "varinha" to "Varinha", "sorvete" to "Sorvete", "guardachuva" to "Sombrinha"),
        clothColors, Rect(180f, 190f, 380f, 390f), "held",
    ),
    BACKGROUND(
        "Fundo",
        choices("xadrez" to "Xadrez", "liso" to "Liso", "degrade" to "Degradê", "bolinhas" to "Bolinhas", "coracoes" to "Corações", "estrelas" to "Estrelas", "flores" to "Flores", "raios" to "Raios", "biblioteca" to "Biblioteca", "quarto" to "Quarto", "cafeteria" to "Cafeteria", "jardim" to "Jardim", "cerejeira" to "Cerejeira", "praia" to "Praia", "nuvens" to "Nuvens", "arcoiris" to "Arco-íris", "pordosol" to "Pôr do sol", "noite" to "Noite", "castelo" to "Castelo", "neve" to "Neve", "doces" to "Doces"),
        clothColors, FULL, "background",
    ),
}

val Prints = choices(
    "liso" to "Lisa", "bolinhas" to "Bolinhas", "listras" to "Listras", "risca" to "Risca", "xadrez" to "Xadrez",
    "coracoes" to "Corações", "florzinhas" to "Florzinhas", "estrelas" to "Estrelas",
)

private val FULL get() = Rect(0f, -80f, 400f, 550f)
private val HEAD get() = Rect(80f, -10f, 320f, 230f)
private val FACE get() = Rect(120f, 95f, 280f, 215f)
private val TORSO get() = Rect(110f, 210f, 290f, 350f)
private val LEGS get() = Rect(120f, 280f, 280f, 515f)

/**
 * Tudo que foi escolhido para a bonequinha, em chaves de texto. Uma peça que não existe
 * mais, ou que veio de uma versão mais nova, volta para o padrão em vez de dar erro.
 */
data class Avatar(val values: Map<String, String> = emptyMap()) {
    fun choice(part: Part): String {
        val id = values[part.slot] ?: defaults[part.slot]
        return part.choices.find { it.id == id }?.id ?: if (part.slot == "bottom") "" else part.choices.firstOrNull()?.id.orEmpty()
    }

    fun colorHex(part: Part): String {
        val key = if (part == Part.FRINGE) Part.HAIR.slot else part.slot
        return (values["$key.color"] ?: defaults["$key.color"])?.takeIf { it.length == 6 && it.toLongOrNull(16) != null }
            ?: part.colors.first()
    }

    fun color(part: Part): Color = hexColor(colorHex(part))

    fun print(part: Part): String = values["${part.slot}.print"] ?: "liso"

    /** Se a peça aparece de fato: o vestido, por exemplo, esconde a saia. */
    fun isWorn(part: Part): Boolean {
        val dress = choice(Part.DRESS)
        return when (part.slot) {
            "bottom" -> dress == "nenhum"
            "top" -> dress == "nenhum" || dressOverTop(dress)
            else -> true
        }
    }

    fun withChoice(part: Part, id: String): Avatar {
        val next = values + (part.slot to id)
        // Vestido e conjunto ocupam o mesmo lugar: escolher um tira o outro.
        val overDress = part.slot == "bottom" || (part.slot == "top" && !dressOverTop(choice(Part.DRESS)))
        return Avatar(if (overDress) next + (Part.DRESS.slot to "nenhum") else next)
    }

    fun withColor(part: Part, hex: String) =
        Avatar(values + ((if (part == Part.FRINGE) Part.HAIR.slot else part.slot) + ".color" to hex))

    fun withPrint(part: Part, id: String) = Avatar(values + ("${part.slot}.print" to id))

    companion object {
        private val defaults = mapOf(
            "skin.color" to "FFDFCC", "eyes.color" to "6B3E2C", "mouth.color" to "E86A83",
            "hair" to "pontas", "hair.color" to "4A2C2E", "fringe" to "lateral",
            "dress" to "alcinha", "dress.color" to "FFF6E3",
            "top" to "bufante", "top.color" to "FFFFFF", "bottom" to "rodada", "bottom.color" to "F58BB0",
            "coat.color" to "FFD6E2", "shoes" to "sandalia", "shoes.color" to "C99A78", "socks.color" to "FFFFFF",
            "headwear" to "rosa", "headwear.color" to "F3A6A0", "background" to "xadrez", "background.color" to "F58BB0",
            "wings.color" to "FFD6E2", "held.color" to "F58BB0", "glasses.color" to "4A2C2E",
        )

        fun random(): Avatar {
            val map = mutableMapOf<String, String>()
            Part.entries.forEach { part ->
                if (part.colors.isNotEmpty() && part != Part.FRINGE) map["${part.slot}.color"] = part.colors.random()
                if (part.choices.isEmpty()) return@forEach
                val none = part.choices.find { it.id == "nenhum" || it.id == "nenhuma" }
                // Metade dos acessórios fica de fora, para o resultado não virar bagunça.
                map[part.slot] = if (none != null && Math.random() < 0.55) none.id else part.choices.random().id
                if (part.hasPrint) map["${part.slot}.print"] = if (Math.random() < 0.6) "liso" else Prints.random().id
            }
            return Avatar(map)
        }
    }
}

fun hexColor(hex: String) = Color(0xFF000000 or hex.toLong(16))

/** Desenha a bonequinha inteira, ou só a região [focus], preenchendo a área disponível. */
fun DrawScope.drawAvatar(avatar: Avatar, focus: Rect = Rect(0f, -80f, 400f, 550f), fillArea: Boolean = false) {
    val fit = min(size.width / focus.width, size.height / focus.height)
    val zoom = if (fillArea) maxOf(size.width / focus.width, size.height / focus.height) else fit
    clipRect {
        withTransform({
            translate(size.width / 2, size.height / 2)
            scale(zoom, zoom, Offset.Zero)
            translate(-focus.center.x, -focus.center.y)
        }) {
            Doll(this).draw(avatar)
        }
    }
}

private fun Doll.draw(a: Avatar) {
    val skin = a.color(Part.SKIN)
    val hair = a.color(Part.HAIR)
    val style = a.choice(Part.HAIR)
    val dress = a.choice(Part.DRESS)
    val top = a.choice(Part.TOP)
    val hat = a.choice(Part.HEADWEAR)
    val held = a.choice(Part.HELD)
    val bottomPart = listOf(Part.SKIRT, Part.SHORTS, Part.PANTS).find { a.choice(it).isNotEmpty() } ?: Part.SKIRT

    background(a.choice(Part.BACKGROUND), a.color(Part.BACKGROUND))
    oval(200f, 514f, 74f, 14f, Color(0x407A3A58))

    heldBack(held, a.color(Part.HELD))
    if (hat != "veu") big { headBack(hat, a.color(Part.HEADWEAR)) }
    big { hairBack(style, hair) }
    if (hat == "veu") big { headBack(hat, a.color(Part.HEADWEAR)) }
    // Na frente do cabelo solto, senão as asas sumiriam atrás dele.
    wings(a.choice(Part.WINGS), a.color(Part.WINGS))
    legsAndTorso(skin)
    // Por baixo da calça só aparece o tornozelo.
    val trousers = dress == "nenhum" && bottomPart == Part.PANTS
    scope.clipRect(left = -200f, top = if (trousers) 470f else 0f, right = 600f, bottom = 600f) {
        socks(a.choice(Part.SOCKS), a.color(Part.SOCKS), skin)
    }
    shoes(a.choice(Part.SHOES), a.color(Part.SHOES), skin)

    fun printed(part: Part, block: () -> Unit) {
        print = a.print(part)
        block()
        print = "liso"
    }
    val wearsTop = dress == "nenhum" || dressOverTop(dress)
    val drawTop = { printed(Part.TOP) { topBody(top, a.color(Part.TOP)) } }
    val drawBottom = { printed(bottomPart) { bottom(a.choice(bottomPart), a.color(bottomPart)) } }
    if (dress == "nenhum") {
        if (topOverBottom(top)) { drawBottom(); drawTop() } else { drawTop(); drawBottom() }
    } else if (wearsTop) {
        drawTop()
    }
    if (dress != "nenhum") printed(Part.DRESS) { dressBody(dress, a.color(Part.DRESS)) }
    arms(skin)
    if (wearsTop) printed(Part.TOP) { topSleeves(top, a.color(Part.TOP)) }
    if (dress != "nenhum") printed(Part.DRESS) { dressSleeves(dress, a.color(Part.DRESS)) }
    coat(a.choice(Part.COAT), a.color(Part.COAT))
    backStraps(a.choice(Part.WINGS), a.color(Part.WINGS))
    necklace(a.choice(Part.NECKLACE), a.color(Part.NECKLACE))
    bracelet(a.choice(Part.BRACELET), a.color(Part.BRACELET))
    if (held != "balao") held(held, a.color(Part.HELD))

    big {
        head(skin)
        faceDetail(a.choice(Part.DETAIL), skin)
        eyes(a.choice(Part.EYES), a.color(Part.EYES), skin)
        mouth(a.choice(Part.MOUTH), a.color(Part.MOUTH))
        brows(a.choice(Part.BROWS), hair)
        hairFront(a.choice(Part.FRINGE), hair)
        hairOver(style, hair)
        earrings(a.choice(Part.EARRINGS), a.color(Part.EARRINGS))
        glasses(a.choice(Part.GLASSES), a.color(Part.GLASSES))
        head(hat, a.color(Part.HEADWEAR), hair)
    }
    if (held == "balao") held(held, a.color(Part.HELD))
}

/** Cabeça grande em relação ao corpo, como pede o estilo chibi. */
private fun Doll.big(block: Doll.() -> Unit) = scope.scale(1.1f, 1.1f, Offset(200f, 214f)) { block() }
