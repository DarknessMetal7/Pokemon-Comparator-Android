#!/usr/bin/env python3
"""Converte os dados C dos projetos 3DS para o JSON embutido no app Android.

Fontes (somente leitura; os projetos-fonte nao sao alterados):
  - ~/workspace/pokemon-comparator/source/pokedex.c      (especies, tipos, efetividade)
  - ~/workspace/pokemon-comparator/source/dados_extra.c  (altura/peso, learnsets, nomes de golpes)
  - ~/workspace/pokemon-comparator/source/habilidades_desc.h (descricoes pt-BR)
  - ~/workspace/pokedex-3ds-edition/source/formas.c      (297 formas + sets)
  - ~/workspace/pokedex-3ds-edition/source/guias.c       (evolucao + sets singles/duplas)

Saida: app/src/main/assets/comparator.json
Uso:   python3 tools/converter_dados.py [--raiz-workspace ~/workspace]

O parser e um tokenizer/recursivo-descendente minimo para inicializadores
C (numeros, strings com escapes, identificadores e chaves aninhadas).
Comentarios sao removidos respeitando strings.
"""
import argparse
import json
import re
import sys
from pathlib import Path

# Ordem oficial da tabela (data.h dos dois projetos).
TIPOS_PT = ["Normal", "Lutador", "Voador", "Veneno", "Terra", "Pedra",
            "Inseto", "Fantasma", "Aço", "Fogo", "Água", "Grama",
            "Elétrico", "Psíquico", "Gelo", "Dragão", "Sombrio", "Fada"]
TIPO_ID = {}
for _i, _n in enumerate(["NORMAL", "LUTADOR", "VOADOR", "VENENO", "TERRA",
                         "PEDRA", "INSETO", "FANTASMA", "ACO", "FOGO", "AGUA",
                         "GRAMA", "ELETRICO", "PSIQUICO", "GELO", "DRAGAO",
                         "SOMBRIO", "FADA"]):
    TIPO_ID["T_" + _n] = _i
# Macros curtas usadas em pokemon-comparator/source/pokedex.c
TIPO_ID.update({"NOR": 0, "LUT": 1, "VOA": 2, "VEN": 3, "TER": 4, "PED": 5,
                "INS": 6, "FAN": 7, "ACO": 8, "FOG": 9, "AGU": 10, "GRA": 11,
                "ELE": 12, "PSI": 13, "GEL": 14, "DRA": 15, "SOM": 16,
                "FAD": 17, "NEN": 18, "T_NENHUM": 18})

# Restauracao segura de acentos em textos pt-BR gravados em ASCII nas fontes.
# Apenas palavras inteiras e inequivocas; nomes oficiais (ingles) nao sao tocados
# porque a substituicao so e aplicada a campos de texto pt-BR (evol/descricao).
ACENTOS = {
    "nivel": "nível", "Nao": "Não", "nao": "não", "Evolucao": "Evolução",
    "evolucao": "evolução", "Mega Evolucao": "Mega Evolução", "Tres": "Três",
    "tres": "três", "Mascara": "Máscara", "Poco": "Poço", "Chama": "Chama",
    "usuario": "usuário", "maximo": "máximo", "maxima": "máxima",
    "ultimo": "último", "proximo": "próximo", "tambem": "também",
    "alem": "além", "atraves": "através", "apos": "após", "so": "só",
    "ja": "já", "ate": "até", "pokemon": "Pokémon", "Pokemon": "Pokémon",
    "Poke Bola": "Poké Bola", "critico": "crítico", "criticos": "críticos",
    "eletrico": "elétrico", "Eletrico": "Elétrico", "agua": "água",
    "Agua": "Água", "fogo": "fogo", "aco": "aço", "Aco": "Aço",
    "dragao": "dragão", "Dragao": "Dragão", "psiquico": "psíquico",
    "Psiquico": "Psíquico", "voador": "voador", "precisao": "precisão",
    "reducao": "redução", "protecao": "proteção", "condicao": "condição",
    "status": "status", "unico": "único", "unica": "única",
    "inicio": "início", "comeco": "começo", "turno": "turno",
    "imune": "imune", "imunidade": "imunidade", "dano": "dano",
    "saude": "saúde", "forca": "força", "defesa": "defesa",
    "velocidade": "velocidade", "habilidade": "habilidade",
    "golpes": "golpes", "efeito": "efeito", "efeitos": "efeitos",
    "clima": "clima", "chuva": "chuva", "neve": "neve", "areia": "areia",
    "sol": "sol", "lua": "lua", "noite": "noite", "dia": "dia",
    "errante": "errante", "segmentos": "segmentos",
    "alternativa": "alternativa", "exclusiva": "exclusiva",
    "geracao": "geração", "regiao": "região", "origem": "origem",
    "forma": "forma", "Forma": "Forma", "estelar": "estelar",
    "lancada": "lançada", "capturar": "capturar", "falhou": "falhou",
    "metade": "metade", "acima": "acima", "abaixo": "abaixo",
    "oponente": "oponente", "oponentes": "oponentes", "aliados": "aliados",
    "aliado": "aliado", "campo": "campo", "batalha": "batalha",
    "contato": "contato", "desmaiar": "desmaiar", "causa": "causa",
    "aumenta": "aumenta", "reduz": "reduz", "dobra": "dobra",
    "impede": "impede", "protege": "protege", "anula": "anula",
    "inverte": "inverte", "bloqueia": "bloqueia", "avisa": "avisa",
    "recolhe": "recolhe", "fortalece": "fortalece", "entra": "entra",
    "boca": "boca", "dormindo": "dormindo", "tratado": "tratado",
    "outros": "outros", "problemas": "problemas", "envenenar": "envenenar",
    "permite": "permite", "muda": "muda", "atingiu": "atingiu",
    "agir": "agir", "poder": "poder", "mesmo": "mesmo", "tipo": "tipo",
    "tipos": "tipos", "vez": "vez", "vezes": "vezes", "cada": "cada",
    "todos": "todos", "todas": "todas", "qualquer": "qualquer",
    "primeiro": "primeiro", "segundo": "segundo", "terceiro": "terceiro",
    "prioridade": "prioridade", "mente": "mente", "auras": "auras",
    "sombrio": "sombrio", "Sombrio": "Sombrio", "fada": "fada",
    "Fada": "Fada", "fantasma": "fantasma", "inseto": "inseto",
    "pedra": "pedra", "terra": "terra", "veneno": "veneno",
    "lutador": "lutador", "gelo": "gelo", "grama": "grama",
    "normal": "normal",
}
# Remove entradas neutras (sem acento) para nao arriscar substituicoes inuteis.
ACENTOS = {k: v for k, v in ACENTOS.items() if k != v}
_RE_ACENTOS = re.compile(r"\b(" + "|".join(
    sorted((re.escape(k) for k in ACENTOS), key=len, reverse=True)) + r")\b")


def ptbr(texto: str) -> str:
    """Restaura acentos seguros e a seta de evolucao em texto pt-BR."""
    if not texto:
        return texto
    texto = texto.replace(" -> ", " → ")
    return _RE_ACENTOS.sub(lambda m: ACENTOS[m.group(1)], texto)


def remover_comentarios(src: str) -> str:
    out, i, n = [], 0, len(src)
    while i < n:
        c = src[i]
        if c == '"':  # copia string inteira
            j = i + 1
            while j < n:
                if src[j] == "\\":
                    j += 2
                    continue
                if src[j] == '"':
                    j += 1
                    break
                j += 1
            out.append(src[i:j])
            i = j
        elif src.startswith("/*", i):
            j = src.find("*/", i + 2)
            i = n if j < 0 else j + 2
        elif src.startswith("//", i):
            j = src.find("\n", i)
            i = n if j < 0 else j
        else:
            out.append(c)
            i += 1
    return "".join(out)


TOKEN_RE = re.compile(r"""
    \s*(?:
        (?P<string>"(?:\\.|[^"\\])*")
      | (?P<numero>-?\d+)
      | (?P<ident>[A-Za-z_][A-Za-z0-9_]*)
      | (?P<pont>[{},=\[\];])
    )""", re.VERBOSE)


def tokenizar(src: str):
    pos = 0
    while pos < len(src):
        m = TOKEN_RE.match(src, pos)
        if not m:
            if src[pos:].strip() == "":
                break
            raise ValueError(f"token invalido em {pos}: {src[pos:pos+40]!r}")
        pos = m.end()
        kind = m.lastgroup
        yield kind, m.group(kind)


def decodificar_string(tok: str) -> str:
    corpo = tok[1:-1]
    return bytes(corpo, "utf-8").decode("unicode_escape").encode(
        "latin-1").decode("utf-8")


class Parser:
    """Parser de inicializadores C: {a, "b", {c, d}, IDENT, NULL}."""

    def __init__(self, tokens):
        self._gen = iter(tokens)
        self._atual = None  # None = ainda nao buscado (preguicoso)

    def espiar(self):
        if self._atual is None:
            self._atual = next(self._gen, (None, None))
        return self._atual

    def consumir(self, esperado=None):
        kind, val = self.espiar()
        if esperado is not None and val != esperado:
            raise ValueError(f"esperado {esperado!r}, achei {val!r}")
        self._atual = None
        return kind, val

    def valor(self):
        kind, val = self.espiar()
        if val == "{":
            self.consumir("{")
            itens = []
            if self.espiar()[1] != "}":
                while True:
                    itens.append(self.valor())
                    if self.espiar()[1] == ",":
                        self.consumir(",")
                        if self.espiar()[1] == "}":  # virgula final
                            break
                        continue
                    break
            self.consumir("}")
            return itens
        self.consumir()
        if kind == "string":
            return decodificar_string(val)
        if kind == "numero":
            return int(val)
        if kind == "ident":
            return None if val in ("NULL",) else ("IDENT", val)
        raise ValueError(f"valor inesperado: {kind} {val!r}")


def extrair_array(src: str, nome: str):
    """Localiza `NOME[...] = { ... };` e devolve o inicializador parseado."""
    limpo = remover_comentarios(src)
    m = re.search(r"\b" + re.escape(nome) + r"\s*(?:\[[^\]]*\]\s*)+=", limpo)
    if not m:
        raise ValueError(f"array {nome} nao encontrado")
    resto = limpo[m.end():]
    abertura = resto.index("{")
    parser = Parser(tokenizar(resto[abertura:]))
    return parser.valor()


def tipo_id(v) -> int:
    if isinstance(v, tuple) and v[0] == "IDENT":
        if v[1] not in TIPO_ID:
            raise ValueError(f"tipo desconhecido: {v[1]}")
        return TIPO_ID[v[1]]
    raise ValueError(f"tipo inesperado: {v!r}")


def tipos(t1, t2):
    ids = [tipo_id(t1)]
    segundo = tipo_id(t2)
    if segundo != 18:
        ids.append(segundo)
    return ids


def gen_da_dex(dex: int) -> int:
    for limite, gen in [(151, 1), (251, 2), (386, 3), (493, 4), (649, 5),
                        (721, 6), (809, 7), (905, 8)]:
        if dex <= limite:
            return gen
    return 9


def parse_set(s):
    item, hab, nature, golpes, sugestao = s
    return {"item": item, "hab": hab, "nature": nature,
            "golpes": [g for g in golpes if g], "sugestao": bool(sugestao)}


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--raiz-workspace", default=str(Path.home() / "workspace"))
    args = ap.parse_args()
    ws = Path(args.raiz_workspace).expanduser()
    comp = ws / "pokemon-comparator" / "source"
    dex3ds = ws / "pokedex-3ds-edition" / "source"

    pokedex_c = (comp / "pokedex.c").read_text(encoding="utf-8")
    dados_c = (comp / "dados_extra.c").read_text(encoding="utf-8")
    hab_h = (comp / "habilidades_desc.h").read_text(encoding="utf-8")
    formas_c = (dex3ds / "formas.c").read_text(encoding="utf-8")
    guias_c = (dex3ds / "guias.c").read_text(encoding="utf-8")

    efetividade = extrair_array(pokedex_c, "TIPO_EFETIVIDADE")
    especies_c = extrair_array(pokedex_c, "POKEDEX")
    altura = extrair_array(dados_c, "ALTURA_DM")
    peso = extrair_array(dados_c, "PESO_HG")
    offsets = extrair_array(dados_c, "LEARN_OFFSET")
    learn_moves = extrair_array(dados_c, "LEARN_MOVES")
    nomes_golpe = extrair_array(dados_c, "NOME_GOLPE")
    hab_descs = extrair_array(hab_h, "HAB_DESCS")
    formas_raw = extrair_array(formas_c, "POKE_FORMAS")
    guias_raw = extrair_array(guias_c, "GUIAS")

    habilidades = {nome: ptbr(desc) for nome, desc in hab_descs}
    guias = {g[0]: g for g in guias_raw}

    especies = []
    for e in especies_c:
        dex, nome, t1, t2, h1, h2, hh = e[0], e[1], e[2], e[3], e[4], e[5], e[6]
        stats = e[7:13]
        principais = [g for g in e[13] if g]
        learn = learn_moves[offsets[dex]:offsets[dex + 1]]
        guia = guias[dex]
        especies.append({
            "dex": dex, "nome": nome, "tipos": tipos(t1, t2),
            "hab": [h for h in (h1, h2) if h], "habOculta": hh,
            "stats": stats, "golpesPrincipais": principais,
            "alturaDm": altura[dex], "pesoHg": peso[dex],
            "learnset": learn, "gen": gen_da_dex(dex),
            "evol": ptbr(guia[1]),
            "setSingle": parse_set(guia[2]), "setDuplas": parse_set(guia[3]),
        })

    formas = []
    for f in formas_raw:
        dex, nome, t1, t2, h1, h2, hh = f[0], f[1], f[2], f[3], f[4], f[5], f[6]
        formas.append({
            "dex": dex, "nome": nome, "tipos": tipos(t1, t2),
            "hab": [h for h in (h1, h2) if h], "habOculta": hh,
            "stats": f[7:13], "golpesPrincipais": [g for g in f[13] if g],
            "gen": f[14], "evol": ptbr(f[15]),
            "setSingle": parse_set(f[16]), "setDuplas": parse_set(f[17]),
        })

    dados = {
        "versao": 1,
        "tipos": TIPOS_PT,
        "efetividadeQuartos": efetividade,
        "nomesGolpes": [n if isinstance(n, str) else None for n in nomes_golpe],
        "habilidades": habilidades,
        "especies": especies,
        "formas": formas,
    }

    # ---- validacao dura ----
    erros = []
    if len(especies) != 1025:
        erros.append(f"especies={len(especies)} (esperado 1025)")
    if [e["dex"] for e in especies] != list(range(1, 1026)):
        erros.append("dex das especies nao e 1..1025 em ordem")
    if len(formas) != 297:
        erros.append(f"formas={len(formas)} (esperado 297)")
    if len(efetividade) != 18 or any(len(r) != 18 for r in efetividade):
        erros.append("efetividade nao e 18x18")
    if any(v not in (0, 2, 4, 8) for r in efetividade for v in r):
        erros.append("efetividade com valor fora de {0,2,4,8} quartos")
    total_learn = sum(len(e["learnset"]) for e in especies)
    if total_learn != len(learn_moves):
        erros.append(f"learnsets somam {total_learn}, LEARN_MOVES={len(learn_moves)}")
    if any(not e["learnset"] for e in especies):
        erros.append("especie sem learnset")
    max_id = max(max(e["learnset"]) for e in especies)
    if max_id >= len(nomes_golpe) or not isinstance(nomes_golpe[max_id], str):
        erros.append("id de golpe sem nome")
    sem_desc = sorted({h for e in especies + formas
                       for h in e["hab"] + ([e["habOculta"]] if e["habOculta"] else [])
                       if h not in habilidades})
    if any(len(e["stats"]) != 6 or any(s <= 0 or s > 255 for s in e["stats"])
           for e in especies + formas):
        erros.append("stats invalidos")
    if any(not (1 <= f["dex"] <= 1025) for f in formas):
        erros.append("forma com dex fora de 1..1025")
    if erros:
        print("ERROS DE VALIDACAO:", *erros, sep="\n  - ", file=sys.stderr)
        return 1

    destino = (Path(__file__).resolve().parent.parent
               / "app/src/main/assets/comparator.json")
    destino.parent.mkdir(parents=True, exist_ok=True)
    destino.write_text(json.dumps(dados, ensure_ascii=False,
                                  separators=(",", ":")), encoding="utf-8")
    print(f"OK: {len(especies)} especies, {len(formas)} formas, "
          f"{len(habilidades)} descricoes de habilidades, "
          f"{total_learn} golpes em learnsets, "
          f"{sum(1 for n in nomes_golpe if isinstance(n, str))} nomes de golpes")
    print(f"habilidades sem descricao: {len(sem_desc)} {sem_desc}")
    print(f"JSON: {destino} ({destino.stat().st_size} bytes)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
