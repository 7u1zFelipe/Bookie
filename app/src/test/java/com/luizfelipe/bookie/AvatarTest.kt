package com.luizfelipe.bookie

import com.luizfelipe.bookie.avatar.Avatar
import com.luizfelipe.bookie.avatar.AvatarHistory
import com.luizfelipe.bookie.avatar.Part
import com.luizfelipe.bookie.data.Profile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AvatarTest {
    @Test
    fun `escolher saia tira o vestido e a calca`() {
        val pants = Avatar().withChoice(Part.PANTS, "jeans")
        assertEquals("nenhum", pants.choice(Part.DRESS))
        val skirt = pants.withChoice(Part.SKIRT, "tutu")
        assertEquals("tutu", skirt.choice(Part.SKIRT))
        assertEquals("", skirt.choice(Part.PANTS))
    }

    @Test
    fun `vestido esconde a blusa mas jardineira nao`() {
        assertFalse(Avatar().withChoice(Part.DRESS, "longo").isWorn(Part.TOP))
        val overalls = Avatar().withChoice(Part.DRESS, "jardineira")
        assertTrue(overalls.isWorn(Part.TOP))
        assertEquals("jardineira", overalls.withChoice(Part.TOP, "listrada").choice(Part.DRESS))
    }

    @Test
    fun `peca ou cor desconhecida volta para uma valida`() {
        val odd = Avatar(mapOf("hair" to "do-futuro", "hair.color" to "xyz"))
        assertEquals("pontas", odd.choice(Part.HAIR))
        assertEquals(Part.HAIR.colors.first(), odd.colorHex(Part.HAIR))
    }

    @Test
    fun `franja acompanha a cor do cabelo`() {
        assertEquals("FFC2D6", Avatar().withColor(Part.FRINGE, "FFC2D6").colorHex(Part.HAIR))
    }

    @Test
    fun `desfazer volta uma mudanca por vez e a foto continua escolhida`() {
        val history = AvatarHistory()
        val start = Profile(name = "Ana", photoId = "foto", usePhoto = true)
        val bob = history.edit(start) { it.withChoice(Part.HAIR, "chanel") }
        val hat = history.edit(bob) { it.withChoice(Part.HEADWEAR, "boina") }
        assertTrue(hat.usePhoto)
        // Repetir a mesma escolha não vira um passo para desfazer.
        assertEquals(hat, history.edit(hat) { it.withChoice(Part.HEADWEAR, "boina") })
        assertEquals(bob, history.undo(hat))
        assertEquals(start, history.undo(bob))
        assertEquals(start, history.undo(start))
    }

    @Test
    fun `nenhuma parte repete opcao ou cor`() = Part.entries.forEach { part ->
        assertEquals(part.name, part.choices.size, part.choices.map { it.id }.toSet().size)
        assertEquals(part.name, part.colors.size, part.colors.toSet().size)
    }
}
