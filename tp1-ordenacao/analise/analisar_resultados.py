#!/usr/bin/env python3

import argparse
import csv
import statistics
from collections import defaultdict
from pathlib import Path

import matplotlib.pyplot as plt


NOMES = {
    "bubble_sort": "Bubble Sort",
    "insertion_sort": "Insertion Sort",
    "selection_sort": "Selection Sort",
    "shell_sort": "Shell Sort",
    "heap_sort": "Heap Sort",
    "merge_sort": "Merge Sort",
    "quick_sort": "Quick Sort",
    "counting_sort": "Counting Sort",
    "radix_sort": "Radix Sort",
    "bucket_sort": "Bucket Sort",
}

CORES = {
    "bubble_sort": "#b91c1c",
    "insertion_sort": "#ea580c",
    "selection_sort": "#ca8a04",
    "shell_sort": "#16a34a",
    "heap_sort": "#0891b2",
    "merge_sort": "#2563eb",
    "quick_sort": "#7c3aed",
    "counting_sort": "#059669",
    "radix_sort": "#0284c7",
    "bucket_sort": "#9333ea",
}


def ler_csv(caminho):
    registros = []
    with caminho.open(encoding="utf-8", newline="") as arquivo:
        for linha in csv.DictReader(arquivo):
            registros.append(
                {
                    "algoritmo": linha["algoritmo"],
                    "tamanho": int(linha["tamanho"]),
                    "configuracao": linha["configuracao"],
                    "repeticao": int(linha["repeticao"]),
                    "tempo_ns": int(linha["tempo_ns"]),
                    "semente": int(linha["semente"]),
                }
            )
    return registros


def resumir(registros):
    grupos = defaultdict(list)
    for registro in registros:
        chave = (
            registro["algoritmo"],
            registro["tamanho"],
            registro["configuracao"],
        )
        grupos[chave].append(registro["tempo_ns"] / 1_000_000)

    resumo = []
    for (algoritmo, tamanho, configuracao), tempos in sorted(grupos.items()):
        resumo.append(
            {
                "algoritmo": algoritmo,
                "tamanho": tamanho,
                "configuracao": configuracao,
                "repeticoes": len(tempos),
                "media_ms": statistics.fmean(tempos),
                "mediana_ms": statistics.median(tempos),
                "minimo_ms": min(tempos),
                "maximo_ms": max(tempos),
                "desvio_padrao_ms": statistics.stdev(tempos) if len(tempos) > 1 else 0.0,
            }
        )
    return resumo


def salvar_resumo(caminho, resumo):
    campos = [
        "algoritmo",
        "tamanho",
        "configuracao",
        "repeticoes",
        "media_ms",
        "mediana_ms",
        "minimo_ms",
        "maximo_ms",
        "desvio_padrao_ms",
    ]
    with caminho.open("w", encoding="utf-8", newline="") as arquivo:
        escritor = csv.DictWriter(arquivo, fieldnames=campos, lineterminator="\n")
        escritor.writeheader()
        for linha in resumo:
            escritor.writerow(
                {
                    **linha,
                    **{
                        campo: f"{linha[campo]:.6f}"
                        for campo in campos
                        if campo.endswith("_ms")
                    },
                }
            )


def selecionar(resumo, configuracao=None, tamanho=None):
    return [
        linha
        for linha in resumo
        if (configuracao is None or linha["configuracao"] == configuracao)
        and (tamanho is None or linha["tamanho"] == tamanho)
    ]


def preparar_grafico():
    plt.rcParams.update(
        {
            "font.family": "DejaVu Sans",
            "font.size": 10,
            "axes.titlesize": 14,
            "axes.labelsize": 11,
            "legend.fontsize": 9,
            "figure.dpi": 140,
        }
    )


def salvar_linhas(resumo, configuracao, caminho, titulo):
    fig, eixo = plt.subplots(figsize=(9, 5.2))
    linhas = selecionar(resumo, configuracao=configuracao)
    algoritmos = sorted({linha["algoritmo"] for linha in linhas})

    for algoritmo in algoritmos:
        dados = sorted(
            [linha for linha in linhas if linha["algoritmo"] == algoritmo],
            key=lambda linha: linha["tamanho"],
        )
        eixo.plot(
            [linha["tamanho"] for linha in dados],
            [linha["media_ms"] for linha in dados],
            marker="o",
            linewidth=2,
            markersize=5,
            label=NOMES[algoritmo],
            color=CORES[algoritmo],
        )

    eixo.set_xscale("log")
    eixo.set_yscale("log")
    eixo.set_title(titulo)
    eixo.set_xlabel("Tamanho do vetor")
    eixo.set_ylabel("Tempo médio (ms, escala logarítmica)")
    eixo.grid(True, which="both", alpha=0.25)
    eixo.legend(ncol=2)
    fig.tight_layout()
    fig.savefig(caminho, bbox_inches="tight")
    plt.close(fig)


def salvar_barras_configuracoes(resumo, tamanho, caminho, titulo):
    dados = selecionar(resumo, tamanho=tamanho)
    algoritmos = sorted({linha["algoritmo"] for linha in dados})
    configuracoes = ["crescente", "decrescente", "aleatoria"]
    largura = 0.24
    posicoes = list(range(len(algoritmos)))
    fig, eixo = plt.subplots(figsize=(10, 5.5))

    for indice, configuracao in enumerate(configuracoes):
        mapa = {
            linha["algoritmo"]: linha["media_ms"]
            for linha in dados
            if linha["configuracao"] == configuracao
        }
        eixo.bar(
            [posicao + (indice - 1) * largura for posicao in posicoes],
            [mapa[algoritmo] for algoritmo in algoritmos],
            width=largura,
            label=configuracao.capitalize(),
        )

    eixo.set_yscale("log")
    eixo.set_title(titulo)
    eixo.set_ylabel("Tempo médio (ms, escala logarítmica)")
    eixo.set_xticks(posicoes, [NOMES[algoritmo].replace(" Sort", "") for algoritmo in algoritmos])
    eixo.grid(True, axis="y", which="both", alpha=0.25)
    eixo.legend()
    fig.tight_layout()
    fig.savefig(caminho, bbox_inches="tight")
    plt.close(fig)


def salvar_boxplot(registros, algoritmos, tamanho, configuracao, caminho, titulo):
    series = []
    rotulos = []
    for algoritmo in algoritmos:
        valores = [
            registro["tempo_ns"] / 1_000_000
            for registro in registros
            if registro["algoritmo"] == algoritmo
            and registro["tamanho"] == tamanho
            and registro["configuracao"] == configuracao
        ]
        mediana = statistics.median(valores)
        series.append([(valor / mediana - 1) * 100 for valor in valores])
        rotulos.append(NOMES[algoritmo].replace(" Sort", ""))

    fig, eixo = plt.subplots(figsize=(8.5, 5.2))
    caixas = eixo.boxplot(series, tick_labels=rotulos, patch_artist=True, showfliers=True)
    for caixa, algoritmo in zip(caixas["boxes"], algoritmos):
        caixa.set_facecolor(CORES[algoritmo])
        caixa.set_alpha(0.65)
    eixo.axhline(0, color="#64748b", linestyle="--", linewidth=1)
    eixo.set_title(titulo)
    eixo.set_ylabel("Diferença em relação à mediana (%)")
    eixo.grid(True, axis="y", alpha=0.25)
    fig.tight_layout()
    fig.savefig(caminho, bbox_inches="tight")
    plt.close(fig)


def validar_repeticoes(resumo, esperadas):
    divergencias = [linha for linha in resumo if linha["repeticoes"] != esperadas]
    if divergencias:
        exemplos = ", ".join(
            f"{linha['algoritmo']}/{linha['tamanho']}/{linha['configuracao']}={linha['repeticoes']}"
            for linha in divergencias[:5]
        )
        raise ValueError(f"Quantidade de repetições inesperada: {exemplos}")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--raiz", type=Path, default=Path(__file__).resolve().parents[1])
    args = parser.parse_args()

    raiz = args.raiz.resolve()
    brutos = raiz / "dados" / "brutos"
    processados = raiz / "dados" / "processados"
    graficos = raiz / "graficos"
    processados.mkdir(parents=True, exist_ok=True)
    graficos.mkdir(parents=True, exist_ok=True)

    comparacao = ler_csv(brutos / "tempos-comparacao.csv")
    lineares = ler_csv(brutos / "tempos-lineares.csv")
    resumo_comparacao = resumir(comparacao)
    resumo_lineares = resumir(lineares)

    validar_repeticoes(resumo_comparacao, 35)
    validar_repeticoes(resumo_lineares, 35)
    salvar_resumo(processados / "resumo-comparacao.csv", resumo_comparacao)
    salvar_resumo(processados / "resumo-lineares.csv", resumo_lineares)

    preparar_grafico()
    salvar_linhas(
        resumo_comparacao,
        "aleatoria",
        graficos / "comparacao-entrada-aleatoria.png",
        "Algoritmos de comparação em entradas aleatórias",
    )
    salvar_barras_configuracoes(
        resumo_comparacao,
        100_000,
        graficos / "comparacao-configuracoes-100000.png",
        "Influência da configuração da entrada em n = 100.000",
    )
    salvar_boxplot(
        comparacao,
        ["shell_sort", "heap_sort", "merge_sort", "quick_sort"],
        1_000_000,
        "aleatoria",
        graficos / "boxplot-comparacao-aleatoria-1000000.png",
        "Variação das 35 medições em n = 1.000.000",
    )
    salvar_linhas(
        resumo_lineares,
        "aleatoria",
        graficos / "lineares-entrada-aleatoria.png",
        "Algoritmos lineares em entradas aleatórias",
    )
    salvar_barras_configuracoes(
        resumo_lineares,
        1_000_000,
        graficos / "lineares-configuracoes-1000000.png",
        "Algoritmos lineares por configuração em n = 1.000.000",
    )

    print(f"Registros de comparação: {len(comparacao)}")
    print(f"Registros lineares: {len(lineares)}")
    print(f"Resumos: {len(resumo_comparacao) + len(resumo_lineares)} configurações")


if __name__ == "__main__":
    main()
