# Resultados finais do TP2

O artigo entregue é `artigo-tp2.pdf`. `artigo-tp2.tex` contém o texto editável
em LaTeX para Overleaf; `gerar_pdf.py` reproduz o PDF localmente com ReportLab.

Na raiz de `trabalhos/tp2-grafos`, os comandos para reproduzir as medições são:

```bash
mkdir -p out
javac -d out src/main/java/acd/tp2/grafos/*.java src/main/java/acd/tp2/algoritmos/*.java src/main/java/acd/tp2/experimento/*.java
java -cp out acd.tp2.experimento.ExecutorCaminhosMinimos
java -Xmx1g -cp out acd.tp2.experimento.ExecutorMemoriaGrafos
python3 graficos/gerar_boxplots.py
```

Os tempos e bytes alocados durante os algoritmos ficam em
`dados/saidas/caminhos_minimos.csv` (600 medições). A estimativa de memória
retida por lista ou matriz fica em `dados/saidas/memoria_grafos.csv` (300
medições). O segundo valor não é o pico de memória do processo: usa a diferença
de heap ocupado após solicitar coleta de lixo antes e depois do carregamento.

Para regenerar o PDF, execute `artigo/gerar_pdf.py` com um Python que tenha
ReportLab instalado. Os gráficos PNG devem existir em `graficos/`.
