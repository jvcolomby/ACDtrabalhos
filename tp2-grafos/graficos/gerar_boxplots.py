from __future__ import annotations

import csv
from collections import defaultdict
from pathlib import Path


BASE = Path(__file__).resolve().parents[1]
ENTRADA = BASE / "dados/saidas/caminhos_minimos.csv"
SAIDA = BASE / "graficos"
CORES = {"LISTA": "#176b93", "MATRIZ": "#d67c2c"}


def percentil(valores: list[float], proporcao: float) -> float:
    ordenados = sorted(valores)
    indice = (len(ordenados) - 1) * proporcao
    inferior = int(indice)
    superior = min(inferior + 1, len(ordenados) - 1)
    return ordenados[inferior] + (ordenados[superior] - ordenados[inferior]) * (indice - inferior)


def caixa(valores: list[float]) -> tuple[float, float, float, float, float, list[float]]:
    q1, mediana, q3 = (percentil(valores, p) for p in (0.25, 0.5, 0.75))
    intervalo = q3 - q1
    dentro = [v for v in valores if q1 - 1.5 * intervalo <= v <= q3 + 1.5 * intervalo]
    fora = [v for v in valores if v not in dentro]
    return min(dentro), q1, mediana, q3, max(dentro), fora


def carregar() -> tuple[dict, dict]:
    grupos = defaultdict(list)
    densidades = {}
    with ENTRADA.open(newline="", encoding="utf-8") as arquivo:
        for linha in csv.DictReader(arquivo):
            chave = (linha["algoritmo"], int(linha["vertices"]), linha["densidade_nominal"], linha["representacao"])
            grupos[chave].append(int(linha["tempo_ns"]) / 1_000_000)
            densidades[(int(linha["vertices"]), linha["densidade_nominal"])] = float(linha["densidade_real"])
    if len(grupos) != 60 or any(len(valores) < 10 for valores in grupos.values()):
        raise ValueError("Esperadas 60 combinações com pelo menos 10 medições cada")
    return grupos, densidades


def gerar(algoritmo: str, vertices: int, grupos: dict, densidades: dict) -> None:
    largura, altura = 980, 560
    esquerda, direita, topo, fundo = 92, 945, 90, 455
    niveis = ["0.20", "0.40", "0.60", "0.80", "1.00"]
    valores = [v for nivel in niveis for representacao in CORES for v in grupos[(algoritmo, vertices, nivel, representacao)]]
    maximo = max(valores) * 1.08
    y = lambda valor: fundo - (valor / maximo) * (fundo - topo)
    partes = [f'<svg xmlns="http://www.w3.org/2000/svg" width="{largura}" height="{altura}" viewBox="0 0 {largura} {altura}">',
              '<rect width="100%" height="100%" fill="white"/>',
              f'<text x="{esquerda}" y="39" font-family="sans-serif" font-size="24" font-weight="bold" fill="#1f2937">{algoritmo} - {vertices} vértices</text>',
              f'<text x="{esquerda}" y="64" font-family="sans-serif" font-size="14" fill="#475569">Tempo de execução (ms); 10 repetições por combinação</text>']
    for passo in range(6):
        valor = maximo * passo / 5
        posicao = y(valor)
        partes.append(f'<line x1="{esquerda}" y1="{posicao:.1f}" x2="{direita}" y2="{posicao:.1f}" stroke="#e5e7eb"/>')
        partes.append(f'<text x="{esquerda - 12}" y="{posicao + 5:.1f}" text-anchor="end" font-family="sans-serif" font-size="13" fill="#475569">{valor:.1f}</text>')
    partes.append(f'<line x1="{esquerda}" y1="{fundo}" x2="{direita}" y2="{fundo}" stroke="#64748b"/>')
    for indice, nivel in enumerate(niveis):
        centro = esquerda + (indice + 0.5) * (direita - esquerda) / 5
        for representacao, deslocamento in (("LISTA", -27), ("MATRIZ", 27)):
            x = centro + deslocamento
            minimo, q1, mediana, q3, maximo_caixa, fora = caixa(grupos[(algoritmo, vertices, nivel, representacao)])
            cor = CORES[representacao]
            partes.append(f'<line x1="{x:.1f}" y1="{y(minimo):.1f}" x2="{x:.1f}" y2="{y(maximo_caixa):.1f}" stroke="{cor}" stroke-width="2"/>')
            for extremo in (minimo, maximo_caixa):
                partes.append(f'<line x1="{x-12:.1f}" y1="{y(extremo):.1f}" x2="{x+12:.1f}" y2="{y(extremo):.1f}" stroke="{cor}" stroke-width="2"/>')
            partes.append(f'<rect x="{x-18:.1f}" y="{y(q3):.1f}" width="36" height="{max(1, y(q1)-y(q3)):.1f}" fill="{cor}" fill-opacity="0.38" stroke="{cor}" stroke-width="2"/>')
            partes.append(f'<line x1="{x-18:.1f}" y1="{y(mediana):.1f}" x2="{x+18:.1f}" y2="{y(mediana):.1f}" stroke="{cor}" stroke-width="3"/>')
            for ponto in fora:
                partes.append(f'<circle cx="{x:.1f}" cy="{y(ponto):.1f}" r="3" fill="{cor}"/>')
        partes.append(f'<text x="{centro:.1f}" y="482" text-anchor="middle" font-family="sans-serif" font-size="14" fill="#1f2937">{nivel}</text>')
        partes.append(f'<text x="{centro:.1f}" y="501" text-anchor="middle" font-family="sans-serif" font-size="12" fill="#64748b">real {densidades[(vertices, nivel)]:.3f}</text>')
    partes.append(f'<text x="{(esquerda+direita)/2:.1f}" y="527" text-anchor="middle" font-family="sans-serif" font-size="14" fill="#475569">Densidade nominal (densidade real abaixo)</text>')
    for indice, (rotulo, cor) in enumerate(CORES.items()):
        x = 730 + indice * 104
        partes.append(f'<rect x="{x}" y="28" width="16" height="16" fill="{cor}" fill-opacity="0.55" stroke="{cor}"/>')
        partes.append(f'<text x="{x+22}" y="41" font-family="sans-serif" font-size="13" fill="#334155">{rotulo.title()}</text>')
    partes.append('</svg>')
    (SAIDA / f'boxplot-{algoritmo.lower()}-{vertices}.svg').write_text("\n".join(partes), encoding="utf-8")


def main() -> None:
    grupos, densidades = carregar()
    SAIDA.mkdir(exist_ok=True)
    for algoritmo in ("Dijkstra", "BellmanFord"):
        for vertices in (100, 200, 500):
            gerar(algoritmo, vertices, grupos, densidades)


if __name__ == "__main__":
    main()
