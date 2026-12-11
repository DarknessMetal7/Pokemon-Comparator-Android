package br.com.darknessmetal7.comparator

import br.com.darknessmetal7.comparator.domain.Comparacao
import br.com.darknessmetal7.comparator.domain.Filtros
import br.com.darknessmetal7.comparator.domain.Tipos
import br.com.darknessmetal7.comparator.model.Entrada
import br.com.darknessmetal7.comparator.model.SetRecomendado
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ComparacaoEFiltrosTest {

    private fun entrada(
        dex: Int,
        nome: String,
        stats: List<Int>,
        geracao: Int = 1,
        forma: Boolean = false,
        learnset: List<String> = emptyList()
    ) = Entrada(
        id = if (forma) "forma:$dex:$nome" else "dex:$dex",
        dex = dex,
        nome = nome,
        tipos = listOf(Tipos.NORMAL),
        habilidades = emptyList(),
        habilidadeOculta = "",
        stats = stats,
        golpesPrincipais = emptyList(),
        learnset = learnset,
        alturaDm = 10,
        pesoHg = 100,
        geracao = geracao,
        evolucao = "",
        setSingle = SetRecomendado("", "", "", emptyList(), true),
        setDuplas = SetRecomendado("", "", "", emptyList(), true),
        ehForma = forma
    )

    @Test
    fun `vencedor de stat e placar com total`() {
        val a = entrada(1, "A", listOf(100, 50, 50, 50, 50, 50))
        val b = entrada(2, "B", listOf(90, 60, 50, 50, 50, 40))
        assertEquals(-1, Comparacao.vencedor(100, 90))
        assertEquals(1, Comparacao.vencedor(50, 60))
        assertEquals(0, Comparacao.vencedor(50, 50))
        // A vence HP, Velocidade e total (350 x 340); B vence Ataque.
        assertEquals(3 to 1, Comparacao.placarStats(a, b))
        assertEquals(350, a.totalStats)
    }

    @Test
    fun `golpes em comum e exclusivos`() {
        val a = entrada(1, "A", List(6) { 50 }, learnset = listOf("Tackle", "Surf"))
        val b = entrada(2, "B", List(6) { 50 }, learnset = listOf("Surf", "Fly"))
        assertEquals(listOf("Surf"), Comparacao.golpesEmComum(a, b))
        assertEquals(listOf("Tackle"), Comparacao.golpesExclusivos(a, b))
        assertEquals(listOf("Fly"), Comparacao.golpesExclusivos(b, a))
    }

    @Test
    fun `filtro por nome numero geracao e formas`() {
        val lista = listOf(
            entrada(197, "Umbreon", List(6) { 50 }, geracao = 2),
            entrada(196, "Espeon", List(6) { 50 }, geracao = 2),
            entrada(906, "Sprigatito", List(6) { 50 }, geracao = 9),
            entrada(6, "Charizard Mega X", List(6) { 50 }, geracao = 6, forma = true)
        )
        assertEquals(
            listOf("Umbreon"),
            Filtros.filtrar(lista, "umbre", null, true).map { it.nome }
        )
        assertEquals(
            listOf("Umbreon"),
            Filtros.filtrar(lista, "197", null, true).map { it.nome }
        )
        assertEquals(
            listOf("Umbreon"),
            Filtros.filtrar(lista, "#197", null, true).map { it.nome }
        )
        assertEquals(2, Filtros.filtrar(lista, "", 2, true).size)
        assertEquals(3, Filtros.filtrar(lista, "", null, false).size)
        assertTrue(Filtros.filtrar(lista, "xyz", null, true).isEmpty())
    }

    @Test
    fun `vitrine apenas gen 8 e 9`() {
        assertFalse(entrada(809, "Melmetal", List(6) { 50 }, geracao = 7)
            .somenteVitrine)
        assertTrue(entrada(810, "Grookey", List(6) { 50 }, geracao = 8)
            .somenteVitrine)
        assertTrue(entrada(1025, "Pecharunt", List(6) { 50 }, geracao = 9)
            .somenteVitrine)
    }

    @Test
    fun `altura e peso formatados em pt-BR`() {
        val e = entrada(1, "A", List(6) { 50 }).copy(alturaDm = 17, pesoHg = 905)
        assertEquals("1,7 m", e.alturaTexto)
        assertEquals("90,5 kg", e.pesoTexto)
        val semDados = e.copy(alturaDm = null, pesoHg = null)
        assertEquals("—", semDados.alturaTexto)
        assertEquals("—", semDados.pesoTexto)
    }
}
