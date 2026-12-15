package acd.tp1.experimentos;

import acd.tp1.ordenacao.Ordenadores;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

/**
 * Executa experimentos reproduziveis para os algoritmos de ordenacao por comparacao.
 */
public final class ExecutorExperimentosComparacao {
    private static final long SEMENTE = 20261022L;
    private static final int AQUECIMENTOS = 30;

    private static final List<Algoritmo> ALGORITMOS = List.of(
        new Algoritmo("bubble_sort", Ordenadores::bubbleSort, 100_000),
        new Algoritmo("insertion_sort", Ordenadores::insertionSort, 100_000),
        new Algoritmo("selection_sort", Ordenadores::selectionSort, 100_000),
        new Algoritmo("shell_sort", Ordenadores::shellSort, 1_000_000),
        new Algoritmo("heap_sort", Ordenadores::heapSort, 1_000_000),
        new Algoritmo("merge_sort", Ordenadores::mergeSort, 1_000_000),
        new Algoritmo("quick_sort", Ordenadores::quickSort, 1_000_000)
    );

    private ExecutorExperimentosComparacao() {
    }

    public static void main(String[] args) throws IOException {
        boolean modoRapido = Arrays.asList(args).contains("--rapido");
        int[] tamanhos = modoRapido
            ? new int[] {100, 1_000}
            : new int[] {1_000, 5_000, 10_000, 100_000, 1_000_000};
        int repeticoes = modoRapido ? 3 : 35;
        Path arquivoSaida = Path.of("dados", "brutos", "tempos-comparacao.csv");

        Files.createDirectories(arquivoSaida.getParent());

        try (BufferedWriter escritor = Files.newBufferedWriter(arquivoSaida)) {
            escritor.write("algoritmo,tamanho,configuracao,repeticao,tempo_ns,semente");
            escritor.newLine();

            for (TipoEntrada tipoEntrada : TipoEntrada.values()) {
                for (int tamanho : tamanhos) {
                    Integer[] original = gerarEntrada(tamanho, tipoEntrada, SEMENTE);

                    for (Algoritmo algoritmo : ALGORITMOS) {
                        if (tamanho > algoritmo.tamanhoMaximo) {
                            continue;
                        }

                        aquecer(algoritmo, original);

                        for (int repeticao = 1; repeticao <= repeticoes; repeticao++) {
                            Integer[] copia = Arrays.copyOf(original, original.length);

                            long inicio = System.nanoTime();
                            algoritmo.ordenar.accept(copia);
                            long fim = System.nanoTime();

                            verificarOrdenacao(copia, algoritmo.nome);
                            escritor.write(String.format(
                                "%s,%d,%s,%d,%d,%d",
                                algoritmo.nome,
                                tamanho,
                                tipoEntrada.nomeCsv,
                                repeticao,
                                fim - inicio,
                                SEMENTE
                            ));
                            escritor.newLine();
                        }
                    }
                }
            }
        }

        System.out.println("Dados salvos em " + arquivoSaida.toAbsolutePath());
    }

    private static void aquecer(Algoritmo algoritmo, Integer[] original) {
        for (int i = 0; i < AQUECIMENTOS; i++) {
            Integer[] copia = Arrays.copyOf(original, original.length);
            algoritmo.ordenar.accept(copia);
        }
    }

    private static Integer[] gerarEntrada(int tamanho, TipoEntrada tipoEntrada, long semente) {
        Integer[] vetor = new Integer[tamanho];

        switch (tipoEntrada) {
            case CRESCENTE:
                for (int i = 0; i < tamanho; i++) {
                    vetor[i] = i;
                }
                break;
            case DECRESCENTE:
                for (int i = 0; i < tamanho; i++) {
                    vetor[i] = tamanho - i;
                }
                break;
            case ALEATORIA:
                Random gerador = new Random(semente);
                for (int i = 0; i < tamanho; i++) {
                    vetor[i] = gerador.nextInt(tamanho);
                }
                break;
            default:
                throw new IllegalStateException("Tipo de entrada desconhecido.");
        }

        return vetor;
    }

    private static void verificarOrdenacao(Integer[] vetor, String nomeAlgoritmo) {
        for (int i = 0; i < vetor.length - 1; i++) {
            if (vetor[i].compareTo(vetor[i + 1]) > 0) {
                throw new IllegalStateException(nomeAlgoritmo + " nao ordenou o vetor corretamente.");
            }
        }
    }

    private enum TipoEntrada {
        CRESCENTE("crescente"),
        DECRESCENTE("decrescente"),
        ALEATORIA("aleatoria");

        private final String nomeCsv;

        TipoEntrada(String nomeCsv) {
            this.nomeCsv = nomeCsv;
        }
    }

    private static final class Algoritmo {
        private final String nome;
        private final Consumer<Integer[]> ordenar;
        private final int tamanhoMaximo;

        private Algoritmo(String nome, Consumer<Integer[]> ordenar, int tamanhoMaximo) {
            this.nome = nome;
            this.ordenar = ordenar;
            this.tamanhoMaximo = tamanhoMaximo;
        }
    }
}
