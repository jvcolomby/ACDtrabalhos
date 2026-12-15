# Análise preliminar do experimento de caminhos mínimos

## Método

Foram usados os 15 grafos fornecidos no TP2, com 100, 200 e 500 vértices e cinco densidades nominais para cada tamanho. Cada grafo foi carregado como lista de adjacência (LA) e matriz de adjacência (MA). Dijkstra e Bellman-Ford partiram do vértice 0 e produziram as mesmas distâncias nas duas representações. Para cada combinação de grafo, representação e algoritmo, houve três execuções de aquecimento e dez medições. As 600 medições estão em `dados/saidas/caminhos_minimos.csv`.

O cronômetro mede somente a chamada do algoritmo, sem a leitura do ZIP. A coluna `memoria_bytes` registra bytes alocados pela thread durante essa chamada; **não** representa a memória total ocupada pela estrutura do grafo.

Os arquivos de entrada contêm arcos repetidos. Para representar o mesmo grafo em LA e MA, a leitura conserva o menor peso de cada par origem-destino. Por isso, a densidade real é inferior à nominal. Nos arquivos rotulados com densidade 1,0, a densidade real fica próxima de 0,63, não de 1,0. Os valores por arquivo estão em `dados/entradas/metadados.csv`.

## Resultados de tempo

Pela mediana das dez execuções em cada configuração, LA foi mais rápida que MA em 15 de 15 grafos para Bellman-Ford e em 13 de 15 para Dijkstra. As duas exceções de Dijkstra foram os grafos de 100 vértices com densidade nominal 0,2 e de 500 vértices com densidade nominal 0,6. Assim, a vantagem observada da lista é predominante, mas não universal.

| Algoritmo | Vértices | Mediana das razões MA/LA entre as cinco densidades |
| --- | ---: | ---: |
| Bellman-Ford | 100 | 1,61 |
| Bellman-Ford | 200 | 2,81 |
| Bellman-Ford | 500 | 1,66 |
| Dijkstra | 100 | 1,27 |
| Dijkstra | 200 | 1,72 |
| Dijkstra | 500 | 1,30 |

Uma razão maior que 1 significa que MA levou mais tempo que LA. A tabela resume razões de medianas por arquivo; não combina as medições brutas de grafos com tamanhos diferentes. A evolução com a densidade não é estritamente crescente em todos os arquivos, como mostram os boxplots. A ordem dos arcos, o número de relaxações e as condições de execução também influenciam o tempo.

### Boxplots

- Dijkstra: [100 vértices](../graficos/boxplot-dijkstra-100.svg), [200 vértices](../graficos/boxplot-dijkstra-200.svg), [500 vértices](../graficos/boxplot-dijkstra-500.svg).
- Bellman-Ford: [100 vértices](../graficos/boxplot-bellmanford-100.svg), [200 vértices](../graficos/boxplot-bellmanford-200.svg), [500 vértices](../graficos/boxplot-bellmanford-500.svg).

Cada caixa mostra os quartis e a mediana das dez medições. Os bigodes chegam aos valores dentro de 1,5 vez o intervalo interquartil, e pontos isolados mostram valores além desse limite. O eixo horizontal apresenta a densidade nominal e, logo abaixo, a densidade real de cada arquivo.

## Memória e hipóteses

A mediana de bytes alocados durante a execução também foi maior para MA na maior parte das combinações. Essa medida descreve alocações temporárias dos algoritmos e da interface de adjacência, não o espaço permanente de LA e MA. Para concluir sobre ocupação de memória das estruturas, será preciso medi-la separadamente.

Os resultados de tempo **não sustentam, de forma descritiva, a semelhança entre LA e MA** proposta pela hipótese nula do fator representação. Quanto ao fator densidade, há efeito em várias configurações, mas o padrão não é monotônico em todos os casos. Não foi aplicado teste estatístico formal; portanto, não se afirma rejeição estatística das hipóteses. A comparação deve ser feita dentro do mesmo algoritmo e número de vértices.

## Limitações

Há um único grafo para cada combinação de tamanho e densidade, com dez repetições do mesmo grafo. As execuções ocorreram em ordem fixa, podendo sofrer influência de JIT, coleta de lixo e carga do computador. A densidade nominal não corresponde ao número de pares distintos. Esses pontos devem acompanhar qualquer conclusão apresentada no artigo ou nos slides.

Os gráficos podem ser regenerados após uma nova rodada com `python3 graficos/gerar_boxplots.py`, a partir da pasta `trabalhos/tp2-grafos`.
