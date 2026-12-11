package br.com.darknessmetal7.comparator.domain

/**
 * Tipos e tabela de efetividade (Gen 6+, com Fada).
 * Valores em QUARTOS: 0 = sem efeito, 2 = 0,5x, 4 = 1x, 8 = 2x.
 * Tabela gerada a partir de pokemon-comparator/source/pokedex.c
 * (TIPO_EFETIVIDADE) e conferida contra o comparator.json embutido.
 */
object Tipos {
    const val NORMAL = 0
    const val LUTADOR = 1
    const val VOADOR = 2
    const val VENENO = 3
    const val TERRA = 4
    const val PEDRA = 5
    const val INSETO = 6
    const val FANTASMA = 7
    const val ACO = 8
    const val FOGO = 9
    const val AGUA = 10
    const val GRAMA = 11
    const val ELETRICO = 12
    const val PSIQUICO = 13
    const val GELO = 14
    const val DRAGAO = 15
    const val SOMBRIO = 16
    const val FADA = 17
    const val TOTAL = 18

    val NOMES = listOf(
        "Normal", "Lutador", "Voador", "Veneno", "Terra", "Pedra",
        "Inseto", "Fantasma", "Aço", "Fogo", "Água", "Grama",
        "Elétrico", "Psíquico", "Gelo", "Dragão", "Sombrio", "Fada"
    )

    /** Cor de fundo do selo de cada tipo (ARGB). */
    val CORES = longArrayOf(
        0xFF9FA19F, 0xFFFF8000, 0xFF81B9EF, 0xFF9141CB, 0xFF915121, 0xFFAFA981,
        0xFF91A119, 0xFF704170, 0xFF60A1B8, 0xFFE62829, 0xFF2980EF, 0xFF3FA129,
        0xFFFAC000, 0xFFEF4179, 0xFF3DCEF3, 0xFF5060E1, 0xFF624D4E, 0xFFEF70EF
    )

    /** [ataque][defesa] em quartos. Ordem das colunas = ordem de [NOMES]. */
    val EFETIVIDADE: Array<IntArray> = arrayOf(
        intArrayOf(4, 4, 4, 4, 4, 2, 4, 0, 2, 4, 4, 4, 4, 4, 4, 4, 4, 4),
        intArrayOf(8, 4, 2, 2, 4, 8, 2, 0, 8, 4, 4, 4, 4, 2, 8, 4, 8, 2),
        intArrayOf(4, 8, 4, 4, 4, 2, 8, 4, 2, 4, 4, 8, 2, 4, 4, 4, 4, 4),
        intArrayOf(4, 4, 4, 2, 2, 2, 4, 2, 0, 4, 4, 8, 4, 4, 4, 4, 4, 8),
        intArrayOf(4, 4, 0, 8, 4, 8, 2, 4, 8, 8, 4, 2, 8, 4, 4, 4, 4, 4),
        intArrayOf(4, 2, 8, 4, 2, 4, 8, 4, 2, 8, 4, 4, 4, 4, 8, 4, 4, 4),
        intArrayOf(4, 2, 2, 2, 4, 4, 4, 2, 2, 2, 4, 8, 4, 8, 4, 4, 8, 2),
        intArrayOf(0, 4, 4, 4, 4, 4, 4, 8, 4, 4, 4, 4, 4, 8, 4, 4, 2, 4),
        intArrayOf(4, 4, 4, 4, 4, 8, 4, 4, 2, 2, 2, 4, 2, 4, 8, 4, 4, 8),
        intArrayOf(4, 4, 4, 4, 4, 2, 8, 4, 8, 2, 2, 8, 4, 4, 8, 2, 4, 4),
        intArrayOf(4, 4, 4, 4, 8, 8, 4, 4, 4, 8, 2, 2, 4, 4, 4, 2, 4, 4),
        intArrayOf(4, 4, 2, 2, 8, 8, 2, 4, 2, 2, 8, 2, 4, 4, 4, 2, 4, 4),
        intArrayOf(4, 4, 8, 4, 0, 4, 4, 4, 4, 4, 8, 2, 2, 4, 4, 2, 4, 4),
        intArrayOf(4, 8, 4, 8, 4, 4, 4, 4, 2, 4, 4, 4, 4, 2, 4, 4, 0, 4),
        intArrayOf(4, 4, 8, 4, 8, 4, 4, 4, 2, 2, 2, 8, 4, 4, 2, 8, 4, 4),
        intArrayOf(4, 4, 4, 4, 4, 4, 4, 4, 2, 4, 4, 4, 4, 4, 4, 8, 4, 0),
        intArrayOf(4, 2, 4, 4, 4, 4, 4, 8, 4, 4, 4, 4, 4, 8, 4, 4, 2, 2),
        intArrayOf(4, 8, 4, 2, 4, 4, 4, 4, 2, 2, 4, 4, 4, 4, 4, 8, 8, 4)
    )

    /**
     * Multiplicador de um golpe do tipo [ataque] contra um Pokémon com os
     * tipos [defesa], em quartos: 0, 1 (0,25x), 2 (0,5x), 4 (1x), 8 (2x)
     * ou 16 (4x). A escala em quartos mantém o 0,25x exato.
     */
    fun multiplicadorQuartos(ataque: Int, defesa: List<Int>): Int {
        var resultado = 4
        for (tipoDefesa in defesa) {
            resultado = resultado * EFETIVIDADE[ataque][tipoDefesa] / 4
        }
        return resultado
    }

    /** Texto pt-BR do multiplicador em quartos: "0x", "0,25x", "2x"... */
    fun textoMultiplicador(quartos: Int): String = when (quartos) {
        0 -> "0x"
        1 -> "0,25x"
        2 -> "0,5x"
        4 -> "1x"
        8 -> "2x"
        16 -> "4x"
        else -> "${quartos / 4.0}x"
    }

    /** Efetividade defensiva completa: tipo atacante -> multiplicador. */
    fun defesaContra(tiposDefensor: List<Int>): Map<Int, Int> =
        (0 until TOTAL).associateWith { multiplicadorQuartos(it, tiposDefensor) }
}
