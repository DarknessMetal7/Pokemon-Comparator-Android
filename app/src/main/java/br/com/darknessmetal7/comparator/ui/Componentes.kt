package br.com.darknessmetal7.comparator.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.com.darknessmetal7.comparator.data.Sprites
import br.com.darknessmetal7.comparator.domain.Tipos
import br.com.darknessmetal7.comparator.model.Entrada
import br.com.darknessmetal7.comparator.theme.Superficie
import br.com.darknessmetal7.comparator.theme.TextoSuave
import br.com.darknessmetal7.comparator.theme.VermelhoVitrine

@Composable
fun SpritePokemon(entrada: Entrada, tamanho: Dp, modifier: Modifier = Modifier) {
    val imagem = remember(entrada.dex) { Sprites.sprite(entrada.dex) }
    Box(
        modifier = modifier
            .size(tamanho)
            .semantics { contentDescription = "Sprite de ${entrada.nome}" },
        contentAlignment = Alignment.Center
    ) {
        if (imagem != null) {
            Image(
                bitmap = imagem,
                contentDescription = null,
                modifier = Modifier.size(tamanho),
                contentScale = ContentScale.Fit,
                filterQuality = FilterQuality.None
            )
        } else {
            Text("?", style = MaterialTheme.typography.headlineMedium)
        }
    }
}

@Composable
fun SeloTipo(tipo: Int, sufixo: String = "") {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color(Tipos.CORES[tipo]))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = Tipos.NOMES[tipo] + sufixo,
            color = Color.White,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SeloVitrine() {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(VermelhoVitrine.copy(alpha = 0.18f))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = "Só de vitrine",
            color = VermelhoVitrine,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun LinhaTipos(entrada: Entrada) {
    Row {
        entrada.tipos.forEachIndexed { indice, tipo ->
            if (indice > 0) Spacer(Modifier.size(4.dp))
            SeloTipo(tipo)
        }
    }
}

@Composable
fun CartaoSecao(titulo: String, conteudo: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Superficie),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(
                titulo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(8.dp))
            conteudo()
        }
    }
}

@Composable
fun TextoSuave(texto: String) {
    Text(
        texto,
        style = MaterialTheme.typography.bodySmall,
        color = TextoSuave
    )
}

fun numeroDex(dex: Int): String = "#" + dex.toString().padStart(4, '0')
