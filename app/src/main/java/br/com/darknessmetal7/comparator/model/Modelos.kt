package br.com.darknessmetal7.comparator.model

/** Set recomendado (singles ou duplas) vindo dos guias do projeto 3DS. */
data class SetRecomendado(
    val item: String,
    val habilidade: String,
    val nature: String,
    val golpes: List<String>,
    /** true = sugestão gerada por modelo; false = set consagrado. */
    val sugestao: Boolean
)

/**
 * Uma entrada comparável: espécie base ou forma alternativa.
 * [id] é estável: "dex:6" para espécie, "forma:6:Charizard Mega X" p/ forma.
 */
data class Entrada(
    val id: String,
    val dex: Int,
    val nome: String,
    val tipos: List<Int>,
    val habilidades: List<String>,
    val habilidadeOculta: String,
    /** HP, Ataque, Defesa, Atq. Esp., Def. Esp., Velocidade. */
    val stats: List<Int>,
    val golpesPrincipais: List<String>,
    /** Nomes do learnset completo (formas usam o da espécie base). */
    val learnset: List<String>,
    val alturaDm: Int?,
    val pesoHg: Int?,
    val geracao: Int,
    val evolucao: String,
    val setSingle: SetRecomendado,
    val setDuplas: SetRecomendado,
    val ehForma: Boolean,
    /** Índice global da forma (0–296) p/ sprite; -1 = espécie. */
    val indiceForma: Int = -1
) {
    val totalStats: Int get() = stats.sum()

    /** Gen 8/9: não existe nos jogos de 3DS, fica só de vitrine. */
    val somenteVitrine: Boolean get() = geracao >= 8

    val alturaTexto: String
        get() = alturaDm?.let { formatarDecimal(it / 10.0) + " m" } ?: "—"

    val pesoTexto: String
        get() = pesoHg?.let { formatarDecimal(it / 10.0) + " kg" } ?: "—"

    private fun formatarDecimal(valor: Double): String =
        if (valor == valor.toInt().toDouble()) valor.toInt().toString()
        else String.format(java.util.Locale("pt", "BR"), "%.1f", valor)
}

/** Base completa carregada do assets/comparator.json. */
data class BaseDados(
    val entradas: List<Entrada>,
    val descricoesHabilidades: Map<String, String>
) {
    val porId: Map<String, Entrada> = entradas.associateBy { it.id }

    fun formasDaEspecie(dex: Int): List<Entrada> =
        entradas.filter { it.ehForma && it.dex == dex }

    fun descricaoHabilidade(nome: String): String =
        descricoesHabilidades[nome] ?: "Descrição não disponível na base embutida."
}
