package br.com.darknessmetal7.comparator.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Roxo = Color(0xFF9D6BFF)
val RoxoEscuro = Color(0xFF5B21B6)
val Fundo = Color(0xFF0B0614)
val Superficie = Color(0xFF17102A)
val SuperficieAlta = Color(0xFF221743)
val TextoClaro = Color(0xFFF3EFFF)
val TextoSuave = Color(0xFFC9BCE8)
val VerdeVencedor = Color(0xFF4ADE80)
val VermelhoVitrine = Color(0xFFF87171)
val Dourado = Color(0xFFFACC15)

private val esquema = darkColorScheme(
    primary = Roxo,
    onPrimary = Color.White,
    primaryContainer = RoxoEscuro,
    onPrimaryContainer = TextoClaro,
    secondary = Dourado,
    background = Fundo,
    onBackground = TextoClaro,
    surface = Superficie,
    onSurface = TextoClaro,
    surfaceVariant = SuperficieAlta,
    onSurfaceVariant = TextoSuave,
    outline = Color(0xFF4C3A7A),
    error = VermelhoVitrine
)

@Composable
fun TemaComparator(conteudo: @Composable () -> Unit) {
    MaterialTheme(colorScheme = esquema, content = conteudo)
}
