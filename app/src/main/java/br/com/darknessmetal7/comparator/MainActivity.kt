package br.com.darknessmetal7.comparator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.com.darknessmetal7.comparator.data.Repositorio
import br.com.darknessmetal7.comparator.data.Sprites
import br.com.darknessmetal7.comparator.model.BaseDados
import br.com.darknessmetal7.comparator.theme.TemaComparator
import br.com.darknessmetal7.comparator.ui.TelaComparacao
import br.com.darknessmetal7.comparator.ui.TelaDetalhes
import br.com.darknessmetal7.comparator.ui.TelaEscolha
import br.com.darknessmetal7.comparator.ui.TelaSobre
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Telas do app (navegação simples, um nível de cada vez). */
private sealed interface Tela {
    data object Comparacao : Tela
    data class Escolha(val lado: String) : Tela
    data class Detalhes(val id: String, val voltarPara: Tela) : Tela
    data object Sobre : Tela
}

private sealed interface EstadoBase {
    data object Carregando : EstadoBase
    data class Pronta(val base: BaseDados) : EstadoBase
    data class Erro(val mensagem: String) : EstadoBase
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TemaComparator {
                Surface(
                    // targetSdk 35: edge-to-edge forcado no Android 15;
                    // sem insets o conteudo fica sob as barras.
                    modifier = Modifier.fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppComparator()
                }
            }
        }
    }
}

@Composable
private fun AppComparator() {
    val contexto = LocalContext.current
    var estado by remember { mutableStateOf<EstadoBase>(EstadoBase.Carregando) }
    var tentativa by remember { mutableStateOf(0) }

    LaunchedEffect(tentativa) {
        estado = EstadoBase.Carregando
        estado = try {
            val base = withContext(Dispatchers.IO) {
                Sprites.preparar(contexto)
                Repositorio.carregarBase(contexto)
            }
            EstadoBase.Pronta(base)
        } catch (e: Exception) {
            EstadoBase.Erro(e.message ?: "erro desconhecido")
        }
    }

    when (val atual = estado) {
        is EstadoBase.Carregando -> Box(
            Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
                Text(
                    "Carregando a Pokédex embutida…",
                    Modifier.padding(top = 12.dp)
                )
            }
        }

        is EstadoBase.Erro -> Box(
            Modifier.fillMaxSize().padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "Não consegui carregar os dados embutidos.",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    "Detalhe: ${atual.mensagem}",
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                Button(onClick = { tentativa++ }) { Text("Tentar de novo") }
            }
        }

        is EstadoBase.Pronta -> Navegacao(atual.base)
    }
}

@Composable
private fun Navegacao(base: BaseDados) {
    // Umbreon x Espeon como comparação inicial.
    var idA by rememberSaveable { mutableStateOf("dex:197") }
    var idB by rememberSaveable { mutableStateOf("dex:196") }
    var tela by remember { mutableStateOf<Tela>(Tela.Comparacao) }

    val entradaA = base.porId[idA] ?: base.entradas.first()
    val entradaB = base.porId[idB] ?: base.entradas.first()

    BackHandler(enabled = tela != Tela.Comparacao) {
        tela = when (val t = tela) {
            is Tela.Detalhes -> t.voltarPara
            else -> Tela.Comparacao
        }
    }

    when (val t = tela) {
        is Tela.Comparacao -> TelaComparacao(
            base = base,
            a = entradaA,
            b = entradaB,
            aoEscolherLado = { lado -> tela = Tela.Escolha(lado) },
            aoTrocarLados = {
                val temporario = idA
                idA = idB
                idB = temporario
            },
            aoAbrirDetalhes = { id -> tela = Tela.Detalhes(id, Tela.Comparacao) },
            aoAbrirSobre = { tela = Tela.Sobre }
        )

        is Tela.Escolha -> TelaEscolha(
            base = base,
            lado = t.lado,
            selecionadoId = if (t.lado == "A") idA else idB,
            aoEscolher = { id ->
                if (t.lado == "A") idA = id else idB = id
                tela = Tela.Comparacao
            },
            aoVoltar = { tela = Tela.Comparacao }
        )

        is Tela.Detalhes -> {
            val entrada = base.porId[t.id]
            if (entrada == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Pokémon não encontrado na base.")
                        Button(onClick = { tela = Tela.Comparacao }) {
                            Text("Voltar à comparação")
                        }
                    }
                }
            } else {
                TelaDetalhes(
                    base = base,
                    entrada = entrada,
                    aoVoltar = { tela = t.voltarPara },
                    aoUsarComo = { lado, id ->
                        if (lado == "A") idA = id else idB = id
                        tela = Tela.Comparacao
                    },
                    aoAbrirDetalhes = { id -> tela = Tela.Detalhes(id, t) }
                )
            }
        }

        is Tela.Sobre -> TelaSobre(
            base = base,
            aoVoltar = { tela = Tela.Comparacao }
        )
    }
}
