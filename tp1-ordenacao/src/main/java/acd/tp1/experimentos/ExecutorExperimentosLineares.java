package acd.tp1.experimentos;

import acd.tp1.ordenacao.OrdenadoresLineares;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Random;

public final class ExecutorExperimentosLineares {
    private static final long SEMENTE = 20261027L;
    private static final int AQUECIMENTOS = 30;

    private ExecutorExperimentosLineares() {
    }

    public static void main(String[] args) throws IOException {
        boolean modoRapido = Arrays.asList(args).contains("--rapido");
        int[] tamanhos = modoRapido
            ? new int[] {100, 1_000}
            : new int[] {1_000, 10_000, 100_000, 1_000_000};
        int repeticoes = modoRapido ? 3 : 35;
        Path arquivoSaida = Path.of("dados", "brutos", "tempos-lineares.csv");

        Files.createDirectories(arquivoSaida.getParent());

        try (BufferedWriter escritor = Files.newBufferedWriter(arquivoSaida)) {
            escritor.write("algoritmo,tamanho,configuracao,repeticao,tempo_ns,semente");
            escritor.newLine();

            for (TipoEntrada tipo : TipoEntrada.values()) {
                for (int tamanho : tamanhos) {
                    int[] entradaInteira = gerarEntrada(tamanho, tipo);
                    double[] entradaBucket = normalizar(entradaInteira);

                    medirInteiros("counting_sort", entradaInteira, tipo, repeticoes, escritor,
                        OrdenadoresLineares::countingSort);
                    medirInteiros("radix_sort", entradaInteira, tipo, repeticoes, escritor,
                        OrdenadoresLineares::radixSort);
                    medirBucket(entradaBucket, tipo, repeticoes, escritor);
                }
            }
        }

        System.out.println("Dados salvos em " + arquivoSaida.toAbsolutePath());
    }

    private static void medirInteiros(
        String nome,
        int[] original,
        TipoEntrada tipo,
        int repeticoes,
        BufferedWriter escritor,
        AlgoritmoInteiro algoritmo
    ) throws IOException {
        for (int i = 0; i < AQUECIMENTOS; i++) {
            algoritmo.ordenar(Arrays.copyOf(original, original.length));
        }

        for (int repeticao = 1; repeticao <= repeticoes; repeticao++) {
            int[] copia = Arrays.copyOf(original, original.length);
            long inicio = System.nanoTime();
            algoritmo.ordenar(copia);
            long fim = System.nanoTime();
            verificarOrdenacao(copia, nome);
            registrar(escritor, nome, copia.length, tipo, repeticao, fim - inicio);
        }
    }

    private static void medirBucket(
        double[] original,
        TipoEntrada tipo,
        int repeticoes,
        BufferedWriter escritor
    ) throws IOException {
        for (int i = 0; i < AQUECIMENTOS; i++) {
            OrdenadoresLineares.bucketSort(Arrays.copyOf(original, original.length));
        }

        for (int repeticao = 1; repeticao <= repeticoes; repeticao++) {
            double[] copia = Arrays.copyOf(original, original.length);
            long inicio = System.nanoTime();
            OrdenadoresLineares.bucketSort(copia);
            long fim = System.nanoTime();
            verificarOrdenacao(copia, "bucket_sort");
            registrar(escritor, "bucket_sort", copia.length, tipo, repeticao, fim - inicio);
        }
    }

    private static int[] gerarEntrada(int tamanho, TipoEntrada tipo) {
        int[] vetor = new int[tamanho];

        switch (tipo) {
            case CRESCENTE:
                for (int i = 0; i < tamanho; i++) {
                    vetor[i] = i;
                }
                break;
            case DECRESCENTE:
                for (int i = 0; i < tamanho; i++) {
                    vetor[i] = tamanho - i - 1;
                }
                break;
            case ALEATORIA:
                Random gerador = new Random(SEMENTE);
                for (int i = 0; i < tamanho; i++) {
                    vetor[i] = gerador.nextInt(tamanho);
                }
                break;
            default:
                throw new IllegalStateException("Tipo de entrada desconhecido.");
        }

        return vetor;
    }

    private static double[] normalizar(int[] vetor) {
        double divisor = Math.max(1, vetor.length);
        double[] normalizado = new double[vetor.length];

        for (int i = 0; i < vetor.length; i++) {
            normalizado[i] = vetor[i] / divisor;
        }

        return normalizado;
    }

    private static void verificarOrdenacao(int[] vetor, String algoritmo) {
        for (int i = 0; i < vetor.length - 1; i++) {
            if (vetor[i] > vetor[i + 1]) {
                throw new IllegalStateException(algoritmo + " nao ordenou o vetor corretamente.");
            }
        }
    }

    private static void verificarOrdenacao(double[] vetor, String algoritmo) {
        for (int i = 0; i < vetor.length - 1; i++) {
            if (vetor[i] > vetor[i + 1]) {
                throw new IllegalStateException(algoritmo + " nao ordenou o vetor corretamente.");
            }
        }
    }

    private static void registrar(
        BufferedWriter escritor,
        String algoritmo,
        int tamanho,
        TipoEntrada tipo,
        int repeticao,
        long tempo
    ) throws IOException {
        escritor.write(String.format(
            "%s,%d,%s,%d,%d,%d",
            algoritmo,
            tamanho,
            tipo.nomeCsv,
            repeticao,
            tempo,
            SEMENTE
        ));
        escritor.newLine();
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

    @FunctionalInterface
    private interface AlgoritmoInteiro {
        void ordenar(int[] vetor);
    }
}
