package br.com.darknessmetal7.comparator.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.com.darknessmetal7.comparator.domain.Comparacao
import br.com.darknessmetal7.comparator.domain.Filtros
import br.com.darknessmetal7.comparator.domain.Tipos
import br.com.darknessmetal7.comparator.model.BaseDados
import br.com.darknessmetal7.comparator.model.Entrada
import br.com.darknessmetal7.comparator.theme.Dourado
import br.com.darknessmetal7.comparator.theme.Roxo
import br.com.darknessmetal7.comparator.theme.Superficie
import br.com.darknessmetal7.comparator.theme.SuperficieAlta
import br.com.darknessmetal7.comparator.theme.TextoSuave
import br.com.darknessmetal7.comparator.theme.VerdeVencedor
import kotlin.math.abs

@Composable
fun TelaComparacao(
    base: BaseDados,
    a: Entrada,
    b: Entrada,
    aoEscolherLado: (String) -> Unit,
    aoTrocarLados: () -> Unit,
    aoAbrirDetalhes: (String) -> Unit,
    aoAbrirSobre: () -> Unit
) {
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                Modifier.fillMaxWidth().padding(top = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Pokémon Comparator",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    TextoSuave("Só comparação e consulta — não edita save.")
                }
                TextButton(onClick = aoAbrirSobre) { Text("Sobre") }
            }
        }
        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CartaoLado(
                    entrada = a, lado = "A", modifier = Modifier.weight(1f),
                    aoEscolher = { aoEscolherLado("A") },
                    aoDetalhes = { aoAbrirDetalhes(a.id) }
                )
                OutlinedButton(onClick = aoTrocarLados) { Text("⇄") }
                CartaoLado(
                    entrada = b, lado = "B", modifier = Modifier.weight(1f),
                    aoEscolher = { aoEscolherLado("B") },
                    aoDetalhes = { aoAbrirDetalhes(b.id) }
                )
            }
        }
        item { SecaoStats(a, b) }
        item { SecaoHabilidades(base, a, b) }
        item { SecaoEfetividade(a, b) }
        item { SecaoGolpes(a, b) }
        item {
            TextoSuave(
                "Efetividade calculada só pelos tipos (tabela Gen 6+). " +
                    "Não é cálculo de dano: habilidades, itens, clima e " +
                    "nível também influenciam numa batalha de verdade."
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun CartaoLado(
    entrada: Entrada,
    lado: String,
    modifier: Modifier = Modifier,
    aoEscolher: () -> Unit,
    aoDetalhes: () -> Unit
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Superficie),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            Modifier.padding(10.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Pokémon $lado",
                style = MaterialTheme.typography.labelMedium,
                color = Roxo,
                fontWeight = FontWeight.Bold
            )
            SpritePokemon(entrada, 96.dp)
            Text(
                entrada.nome,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                "${numeroDex(entrada.dex)} · Gen ${entrada.geracao}" +
                    if (entrada.ehForma) " · forma" else "",
                style = MaterialTheme.typography.bodySmall,
                color = TextoSuave
            )
            Spacer(Modifier.height(4.dp))
            LinhaTipos(entrada)
            if (entrada.somenteVitrine) {
                Spacer(Modifier.height(4.dp))
                SeloVitrine()
            }
            if (entrada.ehForma) {
                TextoSuave("Sprite da espécie base")
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "${entrada.alturaTexto} · ${entrada.pesoTexto}",
                style = MaterialTheme.typography.bodySmall
            )
            if (entrada.ehForma) {
                TextoSuave("(altura/peso da espécie base)")
            }
            Spacer(Modifier.height(6.dp))
            Button(onClick = aoEscolher, modifier = Modifier.fillMaxWidth()) {
                Text("Trocar $lado")
            }
            TextButton(onClick = aoDetalhes) { Text("Detalhes") }
        }
    }
}

@Composable
private fun SecaoStats(a: Entrada, b: Entrada) {
    val (vitoriasA, vitoriasB) = remember(a, b) { Comparacao.placarStats(a, b) }
    CartaoSecao("Atributos base") {
        Text(
            "Placar: ${a.nome} vence $vitoriasA · ${b.nome} vence $vitoriasB " +
                "(6 atributos + total; empates não contam).",
            style = MaterialTheme.typography.bodySmall,
            color = TextoSuave
        )
        Spacer(Modifier.height(8.dp))
        Comparacao.NOMES_STATS.forEachIndexed { indice, nome ->
            LinhaStat(nome, a.stats[indice], b.stats[indice], maximo = 255)
        }
        LinhaStat("Total", a.totalStats, b.totalStats, maximo = 800, destaque = true)
    }
}

@Composable
private fun LinhaStat(
    nome: String,
    valorA: Int,
    valorB: Int,
    maximo: Int,
    destaque: Boolean = false
) {
    val vencedor = Comparacao.vencedor(valorA, valorB)
    val diferenca = abs(valorA - valorB)
    Column(Modifier.padding(vertical = 3.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                valorA.toString(),
                Modifier.weight(1f),
                textAlign = TextAlign.End,
                fontWeight = if (vencedor == -1 || destaque) FontWeight.Bold
                else FontWeight.Normal,
                color = if (vencedor == -1) VerdeVencedor
                else MaterialTheme.colorScheme.onSurface
            )
            Text(
                nome,
                Modifier.weight(1.4f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (destaque) FontWeight.Bold else FontWeight.Normal
            )
            Text(
                valorB.toString(),
                Modifier.weight(1f),
                fontWeight = if (vencedor == 1 || destaque) FontWeight.Bold
                else FontWeight.Normal,
                color = if (vencedor == 1) VerdeVencedor
                else MaterialTheme.colorScheme.onSurface
            )
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BarraStat(valorA, maximo, vencedor == -1, Modifier.weight(1f), invertida = true)
            Text(
                when {
                    diferenca == 0 -> "empate"
                    vencedor == -1 -> "◀ +$diferenca"
                    else -> "+$diferenca ▶"
                },
                Modifier.weight(1.4f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelSmall,
                color = TextoSuave
            )
            BarraStat(valorB, maximo, vencedor == 1, Modifier.weight(1f), invertida = false)
        }
    }
}

@Composable
private fun BarraStat(
    valor: Int,
    maximo: Int,
    vencedor: Boolean,
    modifier: Modifier = Modifier,
    invertida: Boolean
) {
    val fracao = (valor.toFloat() / maximo).coerceIn(0f, 1f)
    Box(
        modifier
            .height(8.dp)
            .clip(RoundedCornerShape(50))
            .background(SuperficieAlta),
        contentAlignment = if (invertida) Alignment.CenterEnd
        else Alignment.CenterStart
    ) {
        Box(
            Modifier
                .fillMaxWidth(fracao)
                .height(8.dp)
                .clip(RoundedCornerShape(50))
                .background(if (vencedor) VerdeVencedor else Roxo)
        )
    }
}

@Composable
private fun SecaoHabilidades(base: BaseDados, a: Entrada, b: Entrada) {
    CartaoSecao("Habilidades") {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ColunaHabilidades(base, a, Modifier.weight(1f))
            ColunaHabilidades(base, b, Modifier.weight(1f))
        }
    }
}

@Composable
private fun ColunaHabilidades(base: BaseDados, entrada: Entrada, modifier: Modifier) {
    Column(modifier) {
        Text(entrada.nome, fontWeight = FontWeight.Bold)
        val todas = entrada.habilidades.map { it to false } +
            listOfNotNull(
                entrada.habilidadeOculta.takeIf { it.isNotEmpty() }
                    ?.let { it to true }
            )
        if (todas.isEmpty()) {
            TextoSuave("Sem habilidade registrada na base.")
        }
        todas.forEach { (nome, oculta) ->
            Spacer(Modifier.height(6.dp))
            Text(
                nome + if (oculta) " (oculta)" else "",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = if (oculta) Dourado else MaterialTheme.colorScheme.onSurface
            )
            TextoSuave(base.descricaoHabilidade(nome))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SecaoEfetividade(a: Entrada, b: Entrada) {
    CartaoSecao("Efetividade de tipos (Gen 6+)") {
        Text("Confronto direto", fontWeight = FontWeight.Bold)
        ConfrontoTipos(a, b)
        ConfrontoTipos(b, a)
        Spacer(Modifier.height(10.dp))
        DefesaDe(a)
        Spacer(Modifier.height(10.dp))
        DefesaDe(b)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ConfrontoTipos(atacante: Entrada, defensor: Entrada) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            "${atacante.nome} → ${defensor.nome}:",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f)
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            atacante.tipos.forEach { tipo ->
                val mult = Tipos.multiplicadorQuartos(tipo, defensor.tipos)
                SeloTipo(tipo, " ${Tipos.textoMultiplicador(mult)}")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DefesaDe(entrada: Entrada) {
    val defesa = remember(entrada) { Tipos.defesaContra(entrada.tipos) }
    val fraquezas = defesa.filterValues { it > 4 }.entries
        .sortedByDescending { it.value }
    val resistencias = defesa.filterValues { it in 1..3 }.entries
        .sortedBy { it.value }
    val imunidades = defesa.filterValues { it == 0 }.keys
    Column {
        Text("${entrada.nome} defendendo", fontWeight = FontWeight.Bold)
        GrupoDefesa("Fraquezas", fraquezas.map { it.key to it.value })
        GrupoDefesa("Resistências", resistencias.map { it.key to it.value })
        GrupoDefesa("Imunidades", imunidades.map { it to 0 })
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GrupoDefesa(titulo: String, itens: List<Pair<Int, Int>>) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(
            "$titulo:",
            style = MaterialTheme.typography.bodySmall,
            color = TextoSuave,
            modifier = Modifier.width(104.dp)
        )
        if (itens.isEmpty()) {
            Text("nenhuma", style = MaterialTheme.typography.bodySmall)
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f)
            ) {
                itens.forEach { (tipo, mult) ->
                    SeloTipo(tipo, " ${Tipos.textoMultiplicador(mult)}")
                }
            }
        }
    }
}

@Composable
private fun SecaoGolpes(a: Entrada, b: Entrada) {
    var expandido by rememberSaveable { mutableStateOf(false) }
    var busca by rememberSaveable { mutableStateOf("") }
    val comuns = remember(a, b) { Comparacao.golpesEmComum(a, b) }
    val exclusivosA = remember(a, b) { Comparacao.golpesExclusivos(a, b) }
    val exclusivosB = remember(a, b) { Comparacao.golpesExclusivos(b, a) }

    CartaoSecao("Golpes") {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ColunaGolpesPrincipais(a, Modifier.weight(1f))
            ColunaGolpesPrincipais(b, Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        TextoSuave(
            "Learnset completo: ${a.nome} aprende ${a.learnset.size} golpes, " +
                "${b.nome} aprende ${b.learnset.size}; ${comuns.size} em comum."
        )
        if (a.ehForma || b.ehForma) {
            TextoSuave(
                "Forma usa o learnset da espécie base (a base não traz " +
                    "learnset separado por forma)."
            )
        }
        TextButton(onClick = { expandido = !expandido }) {
            Text(if (expandido) "Ocultar learnsets ▲" else "Ver learnsets completos ▼")
        }
        if (expandido) {
            OutlinedTextField(
                value = busca,
                onValueChange = { busca = it },
                label = { Text("Buscar golpe nos learnsets") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            val termo = Filtros.normalizar(busca)
            fun filtrar(lista: List<String>) =
                if (termo.isEmpty()) lista
                else lista.filter { Filtros.normalizar(it).contains(termo) }
            ListaGolpes("Em comum (${filtrar(comuns).size})", filtrar(comuns))
            ListaGolpes(
                "Só ${a.nome} (${filtrar(exclusivosA).size})",
                filtrar(exclusivosA)
            )
            ListaGolpes(
                "Só ${b.nome} (${filtrar(exclusivosB).size})",
                filtrar(exclusivosB)
            )
        }
    }
}

@Composable
private fun ColunaGolpesPrincipais(entrada: Entrada, modifier: Modifier) {
    Column(modifier) {
        Text("${entrada.nome} — principais", fontWeight = FontWeight.Bold)
        if (entrada.golpesPrincipais.isEmpty()) {
            TextoSuave("Sem golpes principais na base.")
        }
        entrada.golpesPrincipais.forEach { golpe ->
            Text("• $golpe", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun ListaGolpes(titulo: String, golpes: List<String>) {
    Spacer(Modifier.height(8.dp))
    Text(titulo, fontWeight = FontWeight.Bold)
    if (golpes.isEmpty()) {
        TextoSuave("Nenhum golpe.")
    } else {
        Text(
            golpes.joinToString(", "),
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFE6DEFF)
        )
    }
}
