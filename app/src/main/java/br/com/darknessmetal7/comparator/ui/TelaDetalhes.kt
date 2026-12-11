package br.com.darknessmetal7.comparator.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.darknessmetal7.comparator.domain.Comparacao
import br.com.darknessmetal7.comparator.model.BaseDados
import br.com.darknessmetal7.comparator.model.Entrada
import br.com.darknessmetal7.comparator.model.SetRecomendado
import br.com.darknessmetal7.comparator.theme.Dourado
import br.com.darknessmetal7.comparator.theme.TextoSuave

@Composable
fun TelaDetalhes(
    base: BaseDados,
    entrada: Entrada,
    aoVoltar: () -> Unit,
    aoUsarComo: (lado: String, id: String) -> Unit,
    aoAbrirDetalhes: (String) -> Unit
) {
    val formas = base.formasDaEspecie(entrada.dex)
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = aoVoltar) { Text("← Voltar") }
                Text(
                    "Detalhes",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        item {
            CartaoSecao(entrada.nome) {
                Column(
                    Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SpritePokemon(entrada, 128.dp)
                    if (entrada.ehForma) {
                        TextoSuave("Sprite da espécie base (sem sprite próprio da forma)")
                    }
                    Text(
                        "${numeroDex(entrada.dex)} · Gen ${entrada.geracao}" +
                            if (entrada.ehForma) " · forma alternativa" else "",
                        color = TextoSuave
                    )
                    Spacer(Modifier.height(4.dp))
                    LinhaTipos(entrada)
                    if (entrada.somenteVitrine) {
                        Spacer(Modifier.height(4.dp))
                        SeloVitrine()
                        TextoSuave(
                            "Gen 8/9: não existe nos jogos de 3DS; " +
                                "aparece aqui só de vitrine."
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("Altura ${entrada.alturaTexto} · Peso ${entrada.pesoTexto}")
                    if (entrada.ehForma) {
                        TextoSuave("(altura/peso da espécie base)")
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { aoUsarComo("A", entrada.id) },
                        modifier = Modifier.weight(1f)
                    ) { Text("Usar como A") }
                    OutlinedButton(
                        onClick = { aoUsarComo("B", entrada.id) },
                        modifier = Modifier.weight(1f)
                    ) { Text("Usar como B") }
                }
            }
        }
        item {
            CartaoSecao("Atributos base (total ${entrada.totalStats})") {
                Comparacao.NOMES_STATS.forEachIndexed { indice, nome ->
                    Row(Modifier.fillMaxWidth()) {
                        Text(nome, Modifier.weight(1f), color = TextoSuave)
                        Text(
                            entrada.stats[indice].toString(),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        item {
            CartaoSecao("Habilidades") {
                val todas = entrada.habilidades.map { it to false } +
                    listOfNotNull(
                        entrada.habilidadeOculta.takeIf { it.isNotEmpty() }
                            ?.let { it to true }
                    )
                if (todas.isEmpty()) TextoSuave("Sem habilidade registrada na base.")
                todas.forEach { (nome, oculta) ->
                    Text(
                        nome + if (oculta) " (oculta)" else "",
                        fontWeight = FontWeight.Bold,
                        color = if (oculta) Dourado
                        else MaterialTheme.colorScheme.onSurface
                    )
                    TextoSuave(base.descricaoHabilidade(nome))
                    Spacer(Modifier.height(6.dp))
                }
            }
        }
        item {
            CartaoSecao("Evolução / origem") {
                Text(
                    entrada.evolucao.ifEmpty { "Sem informação na base." }
                )
            }
        }
        item {
            CartaoSecao("Sets recomendados") {
                BlocoSet("Singles", entrada.setSingle)
                Spacer(Modifier.height(10.dp))
                BlocoSet("Duplas / VGC", entrada.setDuplas)
                Spacer(Modifier.height(6.dp))
                TextoSuave(
                    "“Sugestão” = set gerado por modelo a partir dos dados " +
                        "oficiais. “Consagrado” = set reconhecido de " +
                        "competitivo. Confira sempre no jogo da sua geração."
                )
            }
        }
        item {
            CartaoSecao("Golpes principais") {
                if (entrada.golpesPrincipais.isEmpty()) {
                    TextoSuave("Sem golpes principais na base.")
                }
                entrada.golpesPrincipais.forEach { Text("• $it") }
                Spacer(Modifier.height(6.dp))
                TextoSuave(
                    "Learnset completo: ${entrada.learnset.size} golpes" +
                        if (entrada.ehForma) " (da espécie base)." else "."
                )
                Text(entrada.learnset.sorted().joinToString(", "),
                    style = MaterialTheme.typography.bodySmall)
            }
        }
        if (formas.isNotEmpty()) {
            item {
                CartaoSecao("Formas desta espécie (${formas.size})") {
                    formas.forEach { forma ->
                        Row(
                            Modifier.fillMaxWidth()
                                .clickable { aoAbrirDetalhes(forma.id) }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SpritePokemon(forma, 48.dp)
                            Column(Modifier.weight(1f).padding(start = 8.dp)) {
                                Text(forma.nome, fontWeight = FontWeight.Bold)
                                Text(
                                    "Gen ${forma.geracao} · total ${forma.totalStats}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextoSuave
                                )
                            }
                            if (forma.somenteVitrine) SeloVitrine()
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun BlocoSet(titulo: String, set: SetRecomendado) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(titulo, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text(
                if (set.sugestao) "Sugestão" else "Consagrado",
                style = MaterialTheme.typography.labelMedium,
                color = if (set.sugestao) TextoSuave else Dourado,
                fontWeight = FontWeight.Bold
            )
        }
        if (set.item.isNotEmpty()) Text("Item: ${set.item}")
        if (set.habilidade.isNotEmpty()) Text("Habilidade: ${set.habilidade}")
        if (set.nature.isNotEmpty()) Text("Nature: ${set.nature}")
        if (set.golpes.isNotEmpty()) {
            Text("Golpes: ${set.golpes.joinToString(", ")}")
        }
        if (set.item.isEmpty() && set.habilidade.isEmpty() &&
            set.nature.isEmpty() && set.golpes.isEmpty()
        ) {
            TextoSuave("Sem set registrado na base.")
        }
    }
}
