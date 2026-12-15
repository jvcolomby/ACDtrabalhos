from __future__ import annotations

from pathlib import Path

from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER, TA_JUSTIFY
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import cm
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import (
    Image,
    KeepTogether,
    Paragraph,
    SimpleDocTemplate,
    Spacer,
    Table,
    TableStyle,
)


BASE = Path(__file__).resolve().parents[1]
SAIDA = Path(__file__).with_name("artigo-tp2.pdf")
FONTE = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
FONTE_NEGRITO = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
pdfmetrics.registerFont(TTFont("DejaVu", FONTE))
pdfmetrics.registerFont(TTFont("DejaVu-Bold", FONTE_NEGRITO))

estilos = getSampleStyleSheet()
estilos.add(ParagraphStyle(name="TituloTP", parent=estilos["Title"], fontName="DejaVu-Bold",
                            fontSize=15, leading=19, alignment=TA_CENTER, spaceAfter=12))
estilos.add(ParagraphStyle(name="AutoresTP", fontName="DejaVu", fontSize=9, leading=13,
                            alignment=TA_CENTER, spaceAfter=15))
estilos.add(ParagraphStyle(name="SecaoTP", fontName="DejaVu-Bold", fontSize=10.5, leading=13,
                            spaceBefore=12, spaceAfter=5))
estilos.add(ParagraphStyle(name="CorpoTP", fontName="DejaVu", fontSize=8.8, leading=13,
                            alignment=TA_JUSTIFY, spaceAfter=7))
estilos.add(ParagraphStyle(name="LegendaTP", fontName="DejaVu", fontSize=7.5, leading=10,
                            alignment=TA_CENTER, spaceBefore=4, spaceAfter=11))
estilos.add(ParagraphStyle(name="TabelaTP", fontName="DejaVu", fontSize=7.5, leading=10,
                            alignment=TA_CENTER))


def p(texto: str):
    return Paragraph(texto, estilos["CorpoTP"])


def secao(titulo: str):
    return Paragraph(titulo, estilos["SecaoTP"])


def grafico(algoritmo: str, vertices: int):
    caminho = BASE / "graficos" / f"boxplot-{algoritmo}-{vertices}.png"
    if not caminho.is_file():
        raise FileNotFoundError(caminho)
    return Image(str(caminho), width=8.1 * cm, height=4.63 * cm)


def pagina(canvas, documento):
    canvas.setFont("DejaVu", 7)
    canvas.setFillColor(colors.HexColor("#555555"))
    canvas.drawString(1.6 * cm, 1.0 * cm, "ACD · Trabalho Prático 2 · Grafos")
    canvas.drawRightString(A4[0] - 1.6 * cm, 1.0 * cm, str(documento.page))


def main():
    doc = SimpleDocTemplate(str(SAIDA), pagesize=A4, leftMargin=1.6 * cm,
                            rightMargin=1.6 * cm, topMargin=1.6 * cm,
                            bottomMargin=1.7 * cm, title="TP2 - Grafos",
                            author="Tiago Saraçol; João Colomby")
    historia = [
        Paragraph("Representações de grafos e desempenho de algoritmos de caminhos mínimos", estilos["TituloTP"]),
        Paragraph("Tiago Saraçol · João Colomby<br/>Algoritmos e Classificação de Dados — UNIPAMPA · 2026<br/>Professor: Carlos Michael Betemps", estilos["AutoresTP"]),
        secao("Resumo"),
        p("Este trabalho implementa nove algoritmos de grafos em Java e compara lista de adjacência (LA) e matriz de adjacência (MA) na execução de Bellman-Ford e Dijkstra. Foram usados 15 grafos dirigidos, com 100, 200 e 500 vértices e cinco densidades nominais, em dez repetições por combinação. Os tempos, as alocações durante a execução e a memória retida pelas representações foram medidos separadamente. Nos dados observados, LA apresentou menor média de tempo em todas as 15 amostras com Bellman-Ford e em 13 com Dijkstra. A diferença não constitui, isoladamente, rejeição estatística de uma hipótese."),
        secao("1. Introdução e objetivo"),
        p("Grafos podem ser representados por listas ou matrizes de adjacência. A escolha altera o custo de armazenamento e de acesso às arestas. O objetivo é avaliar, do ponto de vista do programador, como a representação e a densidade influenciam o tempo de Bellman-Ford e Dijkstra em Java, no contexto do componente de Algoritmos e Classificação de Dados. Também foram implementados busca em largura, busca em profundidade, ordenação topológica, Kruskal, Prim, Floyd-Warshall e Ford-Fulkerson, disponíveis em um menu que mostra grafo, resultado e tempo."),
        p("O fator A é a representação (LA ou MA); o fator B é o tipo de grafo, aproximado pela densidade. Para A, a hipótese nula propõe médias semelhantes entre LA e MA em grafos esparsos e densos; a alternativa propõe diferença em pelo menos uma situação. Para B, a hipótese nula propõe médias semelhantes entre grafos esparsos e densos dentro de cada representação; a alternativa propõe diferença em pelo menos uma. A avaliação aqui é descritiva, sem teste de significância."),
        secao("2. Implementação e método"),
        p("As classes Java representam grafos dirigidos e não dirigidos, ponderados ou não, por LA ou MA, conforme o modelo de objetos da disciplina. O menu usa pequenos grafos adequados às restrições de cada algoritmo. Os testes automáticos cobrem as representações, leitura, algoritmos e as 18 combinações do menu: nove opções em LA e MA."),
        p("Foram usados os 15 arquivos .gr fornecidos: 100, 200 ou 500 vértices, com densidades nominais 0,2; 0,4; 0,6; 0,8; 1,0. Cada arquivo foi carregado nas duas representações. Como há arcos repetidos, manteve-se o menor peso por par origem–destino para que LA e MA descrevessem o mesmo grafo. A densidade real, |E|/[|V|(|V|−1)], variou aproximadamente de 0,18 a 0,63; mesmo o grupo rotulado 1,0 não corresponde a um grafo completo."),
        p("Bellman-Ford e Dijkstra partiram do vértice interno 0. As distâncias dos dois algoritmos foram comparadas antes e durante a coleta. Houve três aquecimentos e dez medições por combinação: 15 × 2 × 2 × 10 = 600 tempos individuais. O tempo foi obtido com System.nanoTime() somente ao redor da chamada do algoritmo. Os bytes alocados pela thread durante essa chamada não representam o espaço permanente do grafo."),
        p("A memória retida por LA e MA foi medida separadamente, com dez cargas de cada arquivo em cada representação: 15 × 2 × 10 = 300 observações. Comparou-se o heap usado antes e depois de carregar o grafo, com solicitação de coleta de lixo e referência forte ao objeto. Essa diferença estima a ocupação retida; não é o pico do processo e depende do coletor de lixo."),
        secao("3. Resultados de tempo"),
        p("Os seis diagramas de caixa apresentam as dez repetições por par representação–densidade, separadas por algoritmo e tamanho. A linha central é a mediana. A tabela resume, para cada tamanho, a mediana das cinco razões entre as <b>médias</b> de tempo MA/LA. Razão superior a 1 indica MA mais lenta. LA foi mais rápida na média em 15 de 15 grafos com Bellman-Ford e 13 de 15 com Dijkstra. As exceções de Dijkstra foram 100 vértices/densidade nominal 0,2 e 500 vértices/densidade nominal 0,6."),
    ]

    dados = [["Algoritmo", "100 V", "200 V", "500 V"],
             ["Bellman-Ford", "1,66", "2,49", "1,41"],
             ["Dijkstra", "1,23", "1,73", "1,29"]]
    tabela = Table([[Paragraph(c, estilos["TabelaTP"]) for c in linha] for linha in dados],
                   colWidths=[5.1 * cm, 3.6 * cm, 3.6 * cm, 3.6 * cm])
    tabela.setStyle(TableStyle([
        ("BACKGROUND", (0, 0), (-1, 0), colors.HexColor("#e8eff5")),
        ("LINEBELOW", (0, 0), (-1, 0), 0.5, colors.HexColor("#667788")),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 6),
        ("TOPPADDING", (0, 0), (-1, -1), 6),
    ]))
    historia.extend([tabela, Paragraph("Tabela 1 — Mediana das cinco razões entre médias de tempo MA/LA.", estilos["LegendaTP"]),
                     p("A densidade não produziu crescimento estritamente monotônico em todas as séries. Com 500 vértices, Dijkstra em LA passou de média 1,45 ms na densidade nominal 0,2 para 7,72 ms na densidade 1,0, com oscilações intermediárias. Em Bellman-Ford com 100 vértices e densidade 0,8, a média de MA (11,73 ms) foi influenciada por valores altos; por isso os boxplots e medianas também ajudam a interpretar a dispersão.")])

    for algoritmo, rotulo in (("bellmanford", "Bellman-Ford"), ("dijkstra", "Dijkstra")):
        for vertices in (100, 200, 500):
            historia.append(KeepTogether([
                grafico(algoritmo, vertices),
                Paragraph(f"Figura — {rotulo}, {vertices} vértices; tempo em ms, dez medições por representação e densidade.", estilos["LegendaTP"]),
            ]))

    historia.extend([
        secao("4. Resultados de memória"),
        p("As medianas de memória retida aumentaram com vértices e arestas nas duas representações. Para 500 vértices e densidade nominal 0,2, LA ocupou cerca de 1,82 MiB e MA, 2,56 MiB (razão 1,40). Na densidade 1,0, foram 6,58 MiB e 6,82 MiB (razão 1,04). A diferença diminuiu com a densidade. Essas medidas são distintas dos bytes temporários alocados durante Bellman-Ford e Dijkstra no CSV de tempos."),
        secao("5. Hipóteses e limitações"),
        p("Os resultados não sustentam descritivamente a semelhança das médias LA e MA proposta pela hipótese nula do fator A: LA foi mais rápida na grande maioria dos pares. A densidade também se relaciona com o custo em várias séries, mas não há um padrão uniforme, então o fator B não pode ser resumido por uma única direção de crescimento. Sem teste estatístico formal, não se afirma rejeição estatística de nenhuma hipótese."),
        p("Há apenas um grafo por combinação de tamanho e densidade; dez repetições do mesmo arquivo não equivalem a dez grafos independentes. A ordem fixa das execuções pode sofrer efeitos de JIT, coleta de lixo e carga do computador. A deduplicação reduziu a densidade real. A estimativa de heap retido depende do coletor de lixo. Isso limita generalizações para outros grafos, implementações e computadores."),
        secao("6. Conclusão"),
        p("As nove implementações podem ser demonstradas por menu, com visualização de entrada, saída e tempo. No experimento obrigatório, LA predominou em tempo e memória retida, especialmente nos grafos menos densos. MA aproximou-se de LA em memória conforme aumentou a densidade, sem vantagem geral de tempo. A escolha deve considerar algoritmo, densidade real, tamanho e características da implementação."),
        secao("Referências"),
        p("CORMEN, T. H. et al. <i>Algoritmos: teoria e prática.</i> 4. ed. GEN LTC, 2024.<br/>GTgraph. <i>A suite of synthetic random graph generators.</i> 2024. github.com/Bader-Research/GTgraph.<br/>WOHLIN, C. et al. <i>Experimentation in software engineering.</i> Springer, 2012.<br/>TRAVASSOS, G. H.; GUROV, D.; AMARAL, E. A. G. <i>Introdução à Engenharia de Software Experimental.</i> COPPE/UFRJ, 2002."),
    ])
    doc.build(historia, onFirstPage=pagina, onLaterPages=pagina)
    print(SAIDA)


if __name__ == "__main__":
    main()
