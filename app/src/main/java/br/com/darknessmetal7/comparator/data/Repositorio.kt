package br.com.darknessmetal7.comparator.data

import android.content.Context
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import br.com.darknessmetal7.comparator.model.BaseDados
import br.com.darknessmetal7.comparator.model.Entrada
import br.com.darknessmetal7.comparator.model.SetRecomendado
import org.json.JSONArray
import org.json.JSONObject
import java.util.zip.ZipInputStream

/**
 * Carrega a base embutida (assets/comparator.json) e os sprites
 * (assets/sprites.zip: 1.025 espécies + 289 formas).
 * Nada é baixado: o app não tem permissão de internet.
 */
object Repositorio {

    fun carregarBase(context: Context): BaseDados {
        val texto = context.assets.open("comparator.json")
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
        val raiz = JSONObject(texto)

        val nomesGolpes = raiz.getJSONArray("nomesGolpes")
        fun nomeGolpe(id: Int): String =
            if (id in 0 until nomesGolpes.length() && !nomesGolpes.isNull(id)) {
                nomesGolpes.getString(id)
            } else {
                "Golpe #$id"
            }

        fun JSONArray.paraListaStrings(): List<String> =
            (0 until length()).map { getString(it) }

        fun JSONArray.paraListaInts(): List<Int> =
            (0 until length()).map { getInt(it) }

        fun lerSet(obj: JSONObject): SetRecomendado = SetRecomendado(
            item = obj.optString("item"),
            habilidade = obj.optString("hab"),
            nature = obj.optString("nature"),
            golpes = obj.getJSONArray("golpes").paraListaStrings(),
            sugestao = obj.optBoolean("sugestao", true)
        )

        val especiesJson = raiz.getJSONArray("especies")
        val learnsetPorDex = HashMap<Int, List<String>>()
        val alturaPorDex = HashMap<Int, Int>()
        val pesoPorDex = HashMap<Int, Int>()
        val entradas = ArrayList<Entrada>(1400)

        for (i in 0 until especiesJson.length()) {
            val e = especiesJson.getJSONObject(i)
            val dex = e.getInt("dex")
            val learnset = e.getJSONArray("learnset").paraListaInts()
                .map { nomeGolpe(it) }
            learnsetPorDex[dex] = learnset
            alturaPorDex[dex] = e.getInt("alturaDm")
            pesoPorDex[dex] = e.getInt("pesoHg")
            entradas += Entrada(
                id = "dex:$dex",
                dex = dex,
                nome = e.getString("nome"),
                tipos = e.getJSONArray("tipos").paraListaInts(),
                habilidades = e.getJSONArray("hab").paraListaStrings(),
                habilidadeOculta = e.optString("habOculta"),
                stats = e.getJSONArray("stats").paraListaInts(),
                golpesPrincipais = e.getJSONArray("golpesPrincipais")
                    .paraListaStrings(),
                learnset = learnset,
                alturaDm = e.getInt("alturaDm"),
                pesoHg = e.getInt("pesoHg"),
                geracao = e.getInt("gen"),
                evolucao = e.optString("evol"),
                setSingle = lerSet(e.getJSONObject("setSingle")),
                setDuplas = lerSet(e.getJSONObject("setDuplas")),
                ehForma = false
            )
        }

        val formasJson = raiz.getJSONArray("formas")
        for (i in 0 until formasJson.length()) {
            val f = formasJson.getJSONObject(i)
            val dex = f.getInt("dex")
            val nome = f.getString("nome")
            entradas += Entrada(
                id = "forma:$dex:$nome",
                dex = dex,
                nome = nome,
                tipos = f.getJSONArray("tipos").paraListaInts(),
                habilidades = f.getJSONArray("hab").paraListaStrings(),
                habilidadeOculta = f.optString("habOculta"),
                stats = f.getJSONArray("stats").paraListaInts(),
                golpesPrincipais = f.getJSONArray("golpesPrincipais")
                    .paraListaStrings(),
                // Forma não tem learnset próprio na base: usa o da espécie.
                learnset = learnsetPorDex[dex].orEmpty(),
                alturaDm = alturaPorDex[dex],
                pesoHg = pesoPorDex[dex],
                geracao = f.getInt("gen"),
                evolucao = f.optString("evol"),
                setSingle = lerSet(f.getJSONObject("setSingle")),
                setDuplas = lerSet(f.getJSONObject("setDuplas")),
                ehForma = true,
                indiceForma = i
            )
        }

        val habJson = raiz.getJSONObject("habilidades")
        val descricoes = HashMap<String, String>()
        val chaves = habJson.keys()
        while (chaves.hasNext()) {
            val chave = chaves.next()
            descricoes[chave] = habJson.getString(chave)
        }

        // Espécies em ordem de Dex; cada forma logo depois da sua espécie.
        val ordenadas = entradas.sortedWith(
            compareBy<Entrada> { it.dex }
                .thenBy { if (it.ehForma) 1 else 0 }
                .thenBy { it.nome }
        )
        return BaseDados(ordenadas, descricoes)
    }
}

/**
 * Sprites embutidos: lê o zip uma vez (bytes por caminho) e
 * decodifica sob demanda, com cache de bitmaps. A chave é o
 * caminho completo ("sprites/0006.png" x "sprites/formas/003.png"):
 * só pelo nome, a forma sobrescreveria a espécie de mesmo número.
 * Forma sem sprite próprio (montarias 284–291) usa o da base.
 */
object Sprites {
    private var bytesPorCaminho: Map<String, ByteArray>? = null
    private val cache = LruCache<String, ImageBitmap>(256)

    @Synchronized
    fun preparar(context: Context) {
        if (bytesPorCaminho != null) return
        val mapa = HashMap<String, ByteArray>(1400)
        context.assets.open("sprites.zip").use { entrada ->
            ZipInputStream(entrada).use { zip ->
                var item = zip.nextEntry
                while (item != null) {
                    if (!item.isDirectory && item.name.endsWith(".png")) {
                        mapa[item.name] = zip.readBytes()
                    }
                    zip.closeEntry()
                    item = zip.nextEntry
                }
            }
        }
        bytesPorCaminho = mapa
    }

    fun quantidade(): Int = bytesPorCaminho?.size ?: 0

    fun sprite(dex: Int): ImageBitmap? =
        spriteCaminho("sprites/%04d.png".format(dex))

    fun spriteForma(indiceForma: Int, dex: Int): ImageBitmap? {
        if (indiceForma < 0) return sprite(dex)
        return spriteCaminho("sprites/formas/%03d.png".format(indiceForma))
            ?: sprite(dex)
    }

    private fun spriteCaminho(caminho: String): ImageBitmap? {
        cache.get(caminho)?.let { return it }
        val bytes = bytesPorCaminho?.get(caminho) ?: return null
        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            ?: return null
        val imagem = bitmap.asImageBitmap()
        cache.put(caminho, imagem)
        return imagem
    }
}
