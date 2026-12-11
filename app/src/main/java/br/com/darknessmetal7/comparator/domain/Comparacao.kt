package br.com.darknessmetal7.comparator.domain

import br.com.darknessmetal7.comparator.model.Entrada
import java.text.Normalizer

object Comparacao {
    val NOMES_STATS = listOf(
        "HP", "Ataque", "Defesa", "Atq. Esp.", "Def. Esp.", "Velocidade"
    )

    /** -1 = A vence, 0 = empate, 1 = B vence. */
    fun vencedor(valorA: Int, valorB: Int): Int = when {
        valorA > valorB -> -1
        valorB > valorA -> 1
        else -> 0
    }

    /** Quantos stats cada um vence (o total entra como sétimo item). */
    fun placarStats(a: Entrada, b: Entrada): Pair<Int, Int> {
        var vitoriasA = 0
        var vitoriasB = 0
        for (i in a.stats.indices) {
            when (vencedor(a.stats[i], b.stats[i])) {
                -1 -> vitoriasA++
                1 -> vitoriasB++
            }
        }
        when (vencedor(a.totalStats, b.totalStats)) {
            -1 -> vitoriasA++
            1 -> vitoriasB++
        }
        return vitoriasA to vitoriasB
    }

    fun golpesEmComum(a: Entrada, b: Entrada): List<String> =
        a.learnset.intersect(b.learnset.toSet()).sorted()

    fun golpesExclusivos(de: Entrada, outro: Entrada): List<String> =
        de.learnset.filter { it !in outro.learnset.toSet() }.sorted()
}

object Filtros {
    /** Remove acentos e baixa a caixa, para busca tolerante. */
    fun normalizar(texto: String): String =
        Normalizer.normalize(texto, Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .lowercase()
            .trim()

    /**
     * Filtra por busca (nome ou número da Dex), geração (null = todas)
     * e inclusão de formas.
     */
    fun filtrar(
        entradas: List<Entrada>,
        busca: String,
        geracao: Int?,
        incluirFormas: Boolean
    ): List<Entrada> {
        val termo = normalizar(busca)
        val numero = termo.removePrefix("#").toIntOrNull()
        return entradas.filter { entrada ->
            if (!incluirFormas && entrada.ehForma) return@filter false
            if (geracao != null && entrada.geracao != geracao) return@filter false
            if (termo.isEmpty()) return@filter true
            if (numero != null) {
                entrada.dex == numero
            } else {
                normalizar(entrada.nome).contains(termo)
            }
        }
    }
}
