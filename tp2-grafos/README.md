# TP2 - Grafos

Implementações e experimento do segundo trabalho prático de Algoritmos e Classificação de Dados.

As classes básicas seguem o modelo UML da disciplina: `IGraph`, `Vertex`, `Edge`,
`GraphType`, `AdjListGraph` e `AdjMatrixGraph`. Os vértices são numerados de zero
a `numVertices() - 1`. A aresta sem peso explícito recebe peso 1.

Os 15 grafos fornecidos estão em `dados/entradas/RandomGraphSamples.zip`.
O formato `.gr` usa identificadores de vértice a partir de 1; o leitor converte
para a numeração interna a partir de 0. Como os arquivos contêm arcos dirigidos
repetidos, o leitor mantém apenas o menor peso de cada par origem-destino.
Isso permite comparar lista e matriz com exatamente o mesmo grafo. O arquivo
`dados/entradas/metadados.csv` registra a densidade nominal e a densidade real
(arestas distintas / (V × (V - 1))), que deve ser usada na interpretação dos resultados.

## Algoritmos implementados

- Busca em largura
- Busca em profundidade
- Ordenação topológica (dígrafos sem ciclos)
- Dijkstra (caminho mínimo, pesos não negativos)
- Bellman-Ford (caminho mínimo, aceita pesos negativos e detecta ciclos negativos alcançáveis)
- Kruskal e Prim (árvore geradora mínima em grafos não dirigidos)
- Floyd-Warshall (caminhos mínimos entre todos os pares)
- Ford-Fulkerson (fluxo máximo em dígrafos com capacidades não negativas)

## Testes

Na pasta do TP2:

```bash
javac -d out src/main/java/acd/tp2/grafos/*.java src/main/java/acd/tp2/algoritmos/*.java src/main/java/acd/tp2/aplicacao/*.java src/test/java/acd/tp2/grafos/*.java src/test/java/acd/tp2/algoritmos/*.java src/test/java/acd/tp2/aplicacao/*.java
java -cp out acd.tp2.grafos.TestesRepresentacoes
java -cp out acd.tp2.algoritmos.TestesBuscas
java -cp out acd.tp2.grafos.TestesLeitorGrafos
java -cp out acd.tp2.algoritmos.TestesCaminhosMinimos
java -cp out acd.tp2.algoritmos.TestesAlgoritmosRestantes
java -cp out acd.tp2.aplicacao.TestesMenuGrafos
```

## Menu de demonstração

Na pasta `trabalhos/tp2-grafos`, após a compilação indicada acima, execute:

```bash
java -cp out acd.tp2.aplicacao.MenuGrafos
```

Escolha um dos nove algoritmos e a representação por lista ou matriz. Para cada
opção, o programa apresenta um grafo pequeno, seu resultado e o tempo de
execução. O tempo não inclui a criação nem a impressão do grafo.

## Experimento de caminhos mínimos

Com a pasta de trabalho em `trabalhos/tp2-grafos`, execute:

```bash
javac -d out src/main/java/acd/tp2/grafos/*.java src/main/java/acd/tp2/algoritmos/*.java src/main/java/acd/tp2/experimento/*.java
java -cp out acd.tp2.experimento.ExecutorCaminhosMinimos
```

O executor usa os 15 grafos de `RandomGraphSamples.zip`, mede Dijkstra e
Bellman-Ford com lista e matriz de adjacência, e grava 10 repetições de cada
combinação em `dados/saidas/caminhos_minimos.csv`. O primeiro argumento pode
definir mais repetições (mínimo 10) e o segundo, opcionalmente, o caminho do CSV.
Antes das medições, as distâncias calculadas pelos quatro casos são comparadas
em cada grafo; cada repetição também é conferida. A origem é o vértice interno 0.
Cada combinação passa por três aquecimentos antes das dez medições. `tempo_ns`
é o tempo de uma chamada ao algoritmo em nanossegundos.

`memoria_bytes` é a diferença no contador de bytes alocados pela thread da
execução, lido imediatamente antes e depois da chamada ao algoritmo por meio
de `ThreadMXBean`. Mede alocações feitas durante essa chamada, com possível
pequena contribuição da instrumentação de tempo. **Não mede a memória ocupada
pelo grafo**, que já foi carregado, nem o pico de memória do processo ou a
memória retida após a coleta de lixo. O carregamento do grafo, os aquecimentos,
a conferência das distâncias e a escrita do CSV ficam fora da medição.

### Conferência dos dados gerados

O CSV atual contém 600 resultados: 15 arquivos × 2 representações × 2
algoritmos × 10 repetições. A revisão integral confirmou as 60 combinações
esperadas, sem repetições ausentes ou duplicadas. Todas as 600 linhas têm
`tempo_ns` e `memoria_bytes` positivos; nomes, vértices, arestas distintas e
densidades coincidem com `dados/entradas/metadados.csv`. Os tempos variam de
252.312 a 54.003.335 ns e as alocações de 48.904 a 14.388.472 bytes.
Esses intervalos descrevem apenas esta execução; os gráficos devem comparar
as combinações por amostra e representação, sem tratar o intervalo global
como medida de desempenho de um algoritmo específico.

Os seis [boxplots](graficos/) e a [análise preliminar](docs/analise-experimento.md)
apresentam os resultados por algoritmo e tamanho. Para atualizar os gráficos
após uma nova execução, rode `python3 graficos/gerar_boxplots.py` nesta pasta.
