package br.com.darknessmetal7.comparator

import br.com.darknessmetal7.comparator.domain.Tipos
import org.junit.Assert.assertEquals
import org.junit.Test

/** Efetividade em quartos: 0, 1 (0,25x), 2 (0,5x), 4 (1x), 8 (2x), 16 (4x). */
class EfetividadeTest {

    @Test
    fun `eletrico contra terra nao tem efeito`() {
        assertEquals(0, Tipos.multiplicadorQuartos(Tipos.ELETRICO, listOf(Tipos.TERRA)))
        assertEquals(
            0,
            Tipos.multiplicadorQuartos(
                Tipos.ELETRICO, listOf(Tipos.AGUA, Tipos.TERRA)
            )
        )
    }

    @Test
    fun `gelo contra dragao voador e 4x`() {
        assertEquals(
            16,
            Tipos.multiplicadorQuartos(
                Tipos.GELO, listOf(Tipos.DRAGAO, Tipos.VOADOR)
            )
        )
    }

    @Test
    fun `dupla resistencia e 0,25x exato`() {
        // Grama contra Fogo/Voador: 0,5 * 0,5 = 0,25.
        assertEquals(
            1,
            Tipos.multiplicadorQuartos(
                Tipos.GRAMA, listOf(Tipos.FOGO, Tipos.VOADOR)
            )
        )
    }

    @Test
    fun `casos classicos da tabela gen 6`() {
        // Lutador x Normal = 2x; Normal x Fantasma = 0; Fada x Dragão = 2x.
        assertEquals(8, Tipos.multiplicadorQuartos(Tipos.LUTADOR, listOf(Tipos.NORMAL)))
        assertEquals(0, Tipos.multiplicadorQuartos(Tipos.NORMAL, listOf(Tipos.FANTASMA)))
        assertEquals(8, Tipos.multiplicadorQuartos(Tipos.FADA, listOf(Tipos.DRAGAO)))
        // Aço não resiste mais a Sombrio/Fantasma na Gen 6+.
        assertEquals(4, Tipos.multiplicadorQuartos(Tipos.SOMBRIO, listOf(Tipos.ACO)))
        assertEquals(4, Tipos.multiplicadorQuartos(Tipos.FANTASMA, listOf(Tipos.ACO)))
        // Veneno x Aço = 0; Terra x Voador = 0.
        assertEquals(0, Tipos.multiplicadorQuartos(Tipos.VENENO, listOf(Tipos.ACO)))
        assertEquals(0, Tipos.multiplicadorQuartos(Tipos.TERRA, listOf(Tipos.VOADOR)))
    }

    @Test
    fun `defesa completa cobre os 18 tipos`() {
        val defesa = Tipos.defesaContra(listOf(Tipos.DRAGAO, Tipos.VOADOR))
        assertEquals(18, defesa.size)
        assertEquals(16, defesa[Tipos.GELO])
        assertEquals(0, defesa[Tipos.TERRA])
    }

    @Test
    fun `texto do multiplicador em pt-BR`() {
        assertEquals("0x", Tipos.textoMultiplicador(0))
        assertEquals("0,25x", Tipos.textoMultiplicador(1))
        assertEquals("0,5x", Tipos.textoMultiplicador(2))
        assertEquals("1x", Tipos.textoMultiplicador(4))
        assertEquals("2x", Tipos.textoMultiplicador(8))
        assertEquals("4x", Tipos.textoMultiplicador(16))
    }
}
