# Pokémon Comparator Android

**By DarknessMetal7**

Comparador de Pokémon para Android, em português brasileiro, tema escuro
preto + roxo. É a versão Android do Pokémon Comparator de Nintendo 3DS:
**só comparação e consulta** — não edita save, não injeta nada e **não usa
internet** (o app nem pede permissão de rede).

> ⚠️ **Ainda não foi testado no Redmi 13C do Guigo.** O APK é gerado pelo
> GitHub Actions; o primeiro teste em aparelho real ainda vai acontecer.

## O que dá para fazer

- Escolher o **Pokémon A** e o **Pokémon B** com busca por nome ou número,
  filtro por geração (1–9) e grade de sprites; dá para incluir ou esconder
  as **formas alternativas** (Mega, Gigantamax, regionais etc.).
- Botão **⇄** para trocar A e B de lado.
- Comparação lado a lado: sprite, nome, número, geração, tipos, altura e
  peso.
- **Atributos base** com barras proporcionais, vencedor destacado em verde,
  diferença numérica de cada atributo, total e placar de vitórias.
- **Habilidades** (incluindo a oculta) com descrição em pt-BR.
- **Efetividade de tipos (Gen 6+)**: confronto direto entre A e B e, para
  cada um, fraquezas, resistências e imunidades defensivas. É cálculo só
  de tipos — **não** é cálculo de dano completo.
- **Golpes principais** e **learnset completo** de cada um, com busca e
  separação em golpes em comum e exclusivos de cada lado.
- **Detalhes** de cada Pokémon: evolução/origem, sets recomendados de
  singles e duplas/VGC (marcados como **Sugestão** ou **Consagrado**),
  golpes, learnset e a lista de formas da espécie (toque para abrir).
- Tela **Sobre** com banner, autor, fontes e avisos.

Espécies e formas de **Gen 8 e Gen 9** aparecem marcadas como
**“Só de vitrine”**: elas não existem nos jogos de 3DS e estão aqui só para
ver e comparar. Nomes de Pokémon, golpes, habilidades, itens e natures
ficam em inglês, como nos jogos; todo o resto da interface é pt-BR.

## Dados e sprites embutidos

Tudo vai dentro do APK, sem download:

- `app/src/main/assets/comparator.json` — 1.025 espécies, 297 formas,
  learnsets completos (48.036 golpes), descrições de habilidades em pt-BR,
  evoluções e sets.
- `app/src/main/assets/sprites.zip` — 1.025 sprites PNG (um por espécie),
  carregados e cacheados a partir do zip embutido.

Formas alternativas reutilizam o sprite, a altura, o peso e o learnset da
espécie base (a base de origem não traz esses dados separados por forma) —
a interface avisa quando isso acontece.

### De onde vieram os dados

O conversor `tools/converter_dados.py` lê (sem alterar) os projetos de 3DS
do Guigo e gera o JSON:

| Dado | Fonte |
| --- | --- |
| Espécies, tipos, atributos, habilidades, golpes principais, tabela de efetividade Gen 6+ | `pokemon-comparator/source/pokedex.c` |
| Altura, peso, learnsets, nomes de golpes | `pokemon-comparator/source/dados_extra.c` (origem PokeAPI) |
| Descrições de habilidades em pt-BR | `pokemon-comparator/source/habilidades_desc.h` |
| 297 formas + sets | `pokedex-3ds-edition/source/formas.c` |
| Evoluções + sets singles/duplas | `pokedex-3ds-edition/source/guias.c` |
| Sprites | `pokemon-comparator/tools/sprites.zip` |
| Banner e ícone | arte do Pokémon Comparator de 3DS (`banner-full.png`, `icon.png`) |

Limitações conhecidas da base:

- 29 habilidades (em geral de formas novas) ainda não têm descrição em
  pt-BR na base; o app mostra “Descrição não disponível na base embutida”.
- Sets marcados como **Sugestão** foram gerados por modelo a partir dos
  dados oficiais — não são sets consagrados de torneio.
- Textos de evolução/descrição nas fontes são em ASCII; o conversor
  restaura acentos seguros (ex.: “nivel” → “nível”), mas pode sobrar
  alguma palavra sem acento.

Para regenerar o JSON depois de mexer nos projetos de 3DS:

```bash
python3 tools/converter_dados.py            # usa ~/workspace como raiz
python3 tools/converter_dados.py --raiz-workspace /caminho/do/workspace
```

## Como instalar o APK (teste)

O APK de teste é gerado pelo GitHub Actions a cada push:

1. Abra a aba **Actions** do repositório e entre no build mais recente
   (**Build APK debug**).
2. Baixe o artefato **Pokemon-Comparator-Android-debug** e descompacte —
   dentro está o `Pokemon-Comparator-Android-debug.apk`.
3. Passe o APK para o celular e toque nele para instalar. O Android pode
   pedir permissão para “instalar apps de fontes desconhecidas” para o app
   que você usou para abrir o arquivo (arquivos/navegador) — é normal para
   APK fora da Play Store.
4. Abra o **Pokémon Comparator** na gaveta de apps.

**Assinatura:** é um APK **debug**, assinado com a chave de depuração
padrão do Android. Serve para teste pessoal; não é a assinatura de
publicação da Play Store. Como a chave debug pode mudar entre builds de
CI, se uma atualização não instalar por cima, desinstale a versão anterior
e instale a nova (o app não guarda dados do usuário).

Requisitos: Android 8.0 (API 26) ou mais novo. O Redmi 13C atende.

## Próximos testes no Redmi 13C

1. Instalar o APK debug e abrir o app (tempo de carregamento da base).
2. Conferir se os sprites aparecem nítidos e na orientação certa.
3. Buscar por nome e por número, filtrar por geração e escolher formas.
4. Comparar um par conhecido (ex.: Umbreon x Espeon) e conferir atributos,
   efetividade e learnsets.
5. Girar a tela e voltar com o botão voltar do Android em cada tela.
6. Ver se o ícone e o nome aparecem certos na gaveta de apps.

## Estrutura do projeto

- Kotlin + Jetpack Compose (Material 3), módulo único, uma Activity.
- `model/` — modelos de dados; `data/` — leitura do JSON e dos sprites
  embutidos; `domain/` — tipos/efetividade, comparação e filtros;
  `ui/` — telas (comparação, escolha, detalhes, sobre); `theme/` — tema
  preto + roxo.
- Testes unitários JVM em `app/src/test/` (efetividade, comparação,
  filtros e formatação), rodados no CI com `testDebugUnitTest`.
- CI em `.github/workflows/build.yml`: JDK 17 + Gradle 8.9, roda os testes,
  gera o APK debug e publica como artefato. Não há wrapper do Gradle
  commitado de propósito — o CI instala o Gradle 8.9.

## Aviso

Projeto de fã, sem afiliação com Nintendo, Game Freak ou The Pokémon
Company. Pokémon e todos os nomes relacionados pertencem aos seus donos.
