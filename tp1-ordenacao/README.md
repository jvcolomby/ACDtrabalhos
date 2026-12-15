# TP1 - Algoritmos de ordenação

Trabalho pratico da disciplina de Algoritmos e Classificação de Dados.

O objetivo e implementar e comparar algoritmos de ordenacao em Java, realizando testes de corretude e experimentos de desempenho.

## Algoritmos

- [x] Bubble Sort
- [x] Insertion Sort
- [x] Selection Sort
- [x] Shell Sort
- [x] Heap Sort
- [x] Merge Sort
- [x] Quick Sort
- [x] Counting Sort
- [x] Radix Sort
- [x] Bucket Sort

## Estrutura

- `docs/`: enunciado e documentação do trabalho;
- `src/main/java/`: implementacoes dos algoritmos;
- `src/test/java/`: testes de corretude;
- `dados/`: tempos brutos e dados processados;
- `graficos/`: graficos produzidos a partir dos experimentos;
- `relatorio/`: texto do relatório ou artigo;
- `apresentacao/`: material da apresentação.

## Executando os testes

Na pasta `trabalhos/tp1-ordenacao`, execute:

```bash
javac -d out $(find src/main/java src/test/java -name "*.java")
java -cp out acd.tp1.ordenacao.TestesOrdenacao
java -cp out acd.tp1.ordenacao.TestesOrdenadoresLineares
```

O comando de teste compara cada implementacao com `Arrays.sort`. Esse método e usado apenas como referencia de corretude, nunca como implementacao dos algoritmos solicitados.

## Coleta de tempos

Os executores realizam 30 aquecimentos antes da coleta, usam a mesma entrada para todos os algoritmos de uma configuração e medem somente o trecho de ordenação.

```bash
java -cp out acd.tp1.experimentos.ExecutorExperimentosComparacao --rapido
java -cp out acd.tp1.experimentos.ExecutorExperimentosLineares --rapido
```

O modo `--rapido` serve apenas para validar o fluxo e utiliza três repetições, portanto seus dados não fazem parte dos resultados finais. Sem esse argumento, são executadas 35 repetições por configuração. Os tamanhos são divididos da seguinte forma:

- Bubble, Insertion e Selection Sort: 1.000, 5.000, 10.000 e 100.000 elementos;
- Shell, Heap, Merge e Quick Sort: 1.000, 5.000, 10.000, 100.000 e 1.000.000 de elementos;
- Counting, Radix e Bucket Sort: 1.000, 10.000, 100.000 e 1.000.000 de elementos.

Os dados são gravados em:

- `dados/brutos/tempos-comparacao.csv`;
- `dados/brutos/tempos-lineares.csv`.

As coletas finais possuem 35 repetições por configuração:

- 3.360 medições dos algoritmos baseados em comparação;
- 1.260 medições dos algoritmos lineares;
- 4.620 tempos individuais no total.

## Gerando estatísticas e gráficos

O script de análise calcula média, mediana, mínimo, máximo e desvio-padrão, além de gerar os gráficos usados no relatório.

```bash
python3 -m pip install matplotlib
python3 analise/analisar_resultados.py
```

Os resumos são salvos em `dados/processados/` e as figuras em `graficos/`.

## Restrições dos algoritmos lineares

- `countingSort` e `radixSort` recebem vetores de inteiros nao negativos;
- `bucketSort` recebe valores `double` no intervalo `[0, 1)`;
- essas condicoes devem ser registradas na metodologia e consideradas na análise dos resultados.

## Proximas etapas

- [x] Estrutura inicial do projeto
- [x] Testes de corretude para os algoritmos implementados
- [x] Implementar os sete algoritmos de comparação
- [x] Implementar Counting, Radix e Bucket Sort
- [x] Criar os executores de experimentos
- [x] Coletar os tempos definitivos e gerar gráficos
- [x] Elaborar relatorio e apresentação

## Entregáveis

- Código-fonte e testes em `src/`;
- tempos individuais em `dados/brutos/`;
- estatísticas em `dados/processados/`;
- gráficos em `graficos/`;
- relatório editável e PDF em `relatorio/`;
- apresentação em `apresentacao/`.
