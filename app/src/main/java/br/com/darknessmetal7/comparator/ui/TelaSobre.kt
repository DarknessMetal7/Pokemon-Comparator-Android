package br.com.darknessmetal7.comparator.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.darknessmetal7.comparator.R
import br.com.darknessmetal7.comparator.data.Sprites
import br.com.darknessmetal7.comparator.model.BaseDados

@Composable
fun TelaSobre(base: BaseDados, aoVoltar: () -> Unit) {
    val especies = base.entradas.count { !it.ehForma }
    val formas = base.entradas.count { it.ehForma }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = aoVoltar) { Text("← Voltar") }
            Text(
                "Sobre",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
        Image(
            painter = painterResource(R.drawable.banner),
            contentDescription = "Banner do Pokémon Comparator",
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)),
            contentScale = ContentScale.FillWidth
        )
        CartaoSecao("Pokémon Comparator Android") {
            Text("By DarknessMetal7", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                "Comparador de Pokémon em português brasileiro: atributos, " +
                    "tipos, efetividade, habilidades, golpes, evoluções, " +
                    "formas e sets recomendados. É só consulta — o app não " +
                    "edita save, não injeta nada e não usa internet."
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Base embutida: $especies espécies, $formas formas e " +
                    "${Sprites.quantidade()} sprites, tudo dentro do APK. " +
                    "Espécies e formas de Gen 8/9 ficam marcadas como " +
                    "só para consulta, porque não existem nos jogos de 3DS."
            )
        }
        CartaoSecao("Fontes dos dados") {
            Text(
                "• Espécies, tipos, atributos, habilidades e efetividade " +
                    "(Gen 6+): tabela do Pokémon Comparator de 3DS, a partir " +
                    "dos dados oficiais dos jogos.\n" +
                    "• Altura, peso e learnsets: dados extras do mesmo " +
                    "projeto (origem PokeAPI).\n" +
                    "• Formas, evoluções e sets: Pokédex 3DS Edition.\n" +
                    "• Descrições de habilidades em pt-BR: base do projeto " +
                    "de 3DS (efeitos oficiais traduzidos/resumidos).\n" +
                    "• Sprites: pacote embutido do projeto de 3DS.\n" +
                    "Nomes de Pokémon, golpes, habilidades, itens e natures " +
                    "ficam em inglês, como nos jogos."
            )
        }
        CartaoSecao("Avisos") {
            Text(
                "Projeto de fã, sem afiliação com Nintendo, Game Freak ou " +
                    "The Pokémon Company. Pokémon e todos os nomes " +
                    "relacionados pertencem aos seus donos.\n\n" +
                    "Esta versão ainda não foi testada no Redmi 13C do " +
                    "Guigo. Se algo travar, fechar ou aparecer errado, " +
                    "anote o que aconteceu para corrigirmos na próxima " +
                    "versão."
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}
