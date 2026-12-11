package br.com.darknessmetal7.comparator.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.com.darknessmetal7.comparator.domain.Filtros
import br.com.darknessmetal7.comparator.model.BaseDados
import br.com.darknessmetal7.comparator.theme.Superficie
import br.com.darknessmetal7.comparator.theme.TextoSuave

/**
 * Escolha do Pokémon de um lado (A ou B): busca por nome/número,
 * filtro por geração, formas opcionais e grade de sprites.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaEscolha(
    base: BaseDados,
    lado: String,
    selecionadoId: String,
    aoEscolher: (String) -> Unit,
    aoVoltar: () -> Unit
) {
    var busca by rememberSaveable { mutableStateOf("") }
    var geracao by rememberSaveable { mutableStateOf(0) } // 0 = todas
    var incluirFormas by rememberSaveable { mutableStateOf(true) }

    val resultados = remember(base, busca, geracao, incluirFormas) {
        Filtros.filtrar(base.entradas, busca, geracao.takeIf { it != 0 }, incluirFormas)
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = aoVoltar) { Text("← Voltar") }
            Text(
                "Escolher Pokémon $lado",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
        OutlinedTextField(
            value = busca,
            onValueChange = { busca = it },
            label = { Text("Buscar por nome ou número (ex.: Umbreon ou 197)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            item {
                FilterChip(
                    selected = geracao == 0,
                    onClick = { geracao = 0 },
                    label = { Text("Todas as gerações") }
                )
            }
            items((1..9).toList()) { gen ->
                FilterChip(
                    selected = geracao == gen,
                    onClick = { geracao = if (geracao == gen) 0 else gen },
                    label = { Text("Gen $gen") }
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Incluir formas alternativas", Modifier.weight(1f))
            Switch(checked = incluirFormas, onCheckedChange = { incluirFormas = it })
        }
        Text(
            "${resultados.size} resultado(s). Gen 8/9 e formas dessas gerações " +
                "são só de vitrine (não existem nos jogos de 3DS).",
            style = MaterialTheme.typography.bodySmall,
            color = TextoSuave
        )
        Spacer(Modifier.height(8.dp))

        if (resultados.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "Nenhum Pokémon encontrado.",
                        style = MaterialTheme.typography.titleMedium
                    )
                    TextoSuave("Confira a busca ou limpe o filtro de geração.")
                    TextButton(onClick = {
                        busca = ""
                        geracao = 0
                        incluirFormas = true
                    }) { Text("Limpar filtros") }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 104.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(resultados, key = { it.id }) { entrada ->
                    val selecionado = entrada.id == selecionadoId
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (selecionado) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                Superficie
                            }
                        ),
                        modifier = Modifier.clickable { aoEscolher(entrada.id) }
                    ) {
                        Column(
                            Modifier.padding(8.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            SpritePokemon(entrada, 72.dp)
                            Text(
                                entrada.nome,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                "${numeroDex(entrada.dex)} · Gen ${entrada.geracao}" +
                                    if (entrada.ehForma) " · forma" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextoSuave,
                                textAlign = TextAlign.Center
                            )
                            if (entrada.somenteVitrine) {
                                Spacer(Modifier.height(4.dp))
                                SeloVitrine()
                            }
                        }
                    }
                }
            }
        }
    }
}
