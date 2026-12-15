# Roteiro de apresentação — TP2 Grafos

## Slide 1 — Algoritmos e representações de grafos

“Nosso TP2 reúne três partes: a implementação de nove algoritmos de grafos, uma aplicação para demonstrar o funcionamento deles e um experimento comparando lista e matriz de adjacência nos algoritmos Dijkstra e Bellman-Ford.”

## Slide 2 — O que o TP2 exige

“Foram implementadas as buscas em largura e profundidade; ordenação topológica; Kruskal e Prim; Bellman-Ford, Dijkstra e Floyd-Warshall; e Ford-Fulkerson. As classes representam grafos e dígrafos, ponderados ou não, tanto por lista quanto por matriz. O trabalho também inclui o menu, os dados do experimento, os gráficos, o artigo e esta apresentação.”

## Slide 3 — Representação altera o custo?

“A lista armazena apenas as adjacências existentes, enquanto a matriz reserva uma posição para cada par de vértices. Por isso, esperamos que a lista tenha vantagem principalmente quando o grafo é esparso. Os fatores analisados foram a representação e as características do grafo, como tamanho e densidade. A análise é descritiva, pois não aplicamos teste estatístico formal.”

## Slide 4 — Como o experimento foi realizado

“Usamos os 15 grafos fornecidos: três tamanhos e cinco densidades nominais. Cada grafo foi carregado como lista e matriz. Dijkstra e Bellman-Ford partiram do vértice zero, com três aquecimentos e dez medições para cada combinação. Isso gerou 600 tempos. Antes de medir, o programa verificou se as distâncias calculadas nas representações eram iguais. A leitura do ZIP e a impressão não entram no cronômetro.”

## Slide 5 — Bellman-Ford

“No Bellman-Ford, a lista teve mediana menor em todos os 15 grafos. A razão matriz sobre lista ficou acima de um nos três tamanhos resumidos. Isso indica vantagem consistente da lista neste conjunto, mas os gráficos também mostram variação entre as repetições e entre as densidades.”

## Slide 6 — Dijkstra

“No Dijkstra, a lista foi mais rápida em 13 dos 15 grafos. Houve duas exceções, por isso não podemos afirmar que a lista sempre vence. Mesmo assim, a vantagem foi predominante. A densidade não produziu um crescimento perfeitamente monotônico, porque o tempo também depende da distribuição e da ordem das arestas e das condições da execução.”

## Slide 7 — Memória e limitações

“A coluna de memória registra os bytes alocados pela thread durante uma chamada do algoritmo. Ela não representa a memória total ocupada pela estrutura do grafo nem o pico do processo. Entre as limitações, existe um único grafo para cada combinação, as dez repetições usam o mesmo grafo e fatores como JIT, coleta de lixo e carga do computador podem interferir. A densidade real também é menor que a nominal porque arcos repetidos foram consolidados.”

## Slide 8 — Demonstração

“O menu possui uma opção para cada algoritmo e permite escolher lista ou matriz. Ele apresenta o grafo pequeno usado no exemplo, o resultado e o tempo da chamada. O tempo não inclui a criação nem a impressão do grafo.”

Ordem curta recomendada para a demonstração:

1. Execute a opção 1 em lista para mostrar uma busca.
2. Execute a opção 7 em lista e em matriz para mostrar caminhos mínimos.
3. Execute a opção 9 para mostrar fluxo máximo.
4. Informe que as demais opções seguem o mesmo padrão e podem ser abertas nas perguntas.

## Slide 9 — Conclusões

“Concluímos as nove implementações nas duas representações e validamos os resultados com testes. No experimento realizado, a lista foi predominantemente mais rápida para caminhos mínimos, especialmente no Bellman-Ford. Essa conclusão vale para os grafos e condições medidos; não é uma regra universal nem uma conclusão de significância estatística.”

## Comandos para a demonstração

Na pasta `trabalhos/tp2-grafos`:

```bash
javac -d out src/main/java/acd/tp2/grafos/*.java src/main/java/acd/tp2/algoritmos/*.java src/main/java/acd/tp2/aplicacao/*.java
java -cp out acd.tp2.aplicacao.MenuGrafos
```

