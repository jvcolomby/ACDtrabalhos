package acd.tp1.ordenacao;

import java.util.Arrays;

/**
 * Testes de corretude para Counting, Radix e Bucket Sort.
 */
public final class TestesOrdenadoresLineares {
    private TestesOrdenadoresLineares() {
    }

    public static void main(String[] args) {
        testarInteiros("Counting Sort", OrdenadoresLineares::countingSort);
        testarInteiros("Radix Sort", OrdenadoresLineares::radixSort);
        testarBucketSort();
        testarEntradasInvalidas();

        System.out.println("Todos os testes dos algoritmos lineares passaram.");
    }

    private static void testarInteiros(String nome, AlgoritmoInteiro algoritmo) {
        int[][] casos = {
            {1, 2, 3, 4, 5, 6, 7, 8, 9, 10},
            {12, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1},
            {8, 2, 11, 4, 7, 1, 9, 3, 10, 6, 5},
            {4, 1, 4, 2, 4, 2, 1, 4, 3, 2, 3, 1},
            {802, 24, 2, 66, 170, 45, 75, 90, 100, 999},
            {42},
            {}
        };

        for (int[] caso : casos) {
            int[] entrada = Arrays.copyOf(caso, caso.length);
            int[] esperado = Arrays.copyOf(caso, caso.length);
            Arrays.sort(esperado);

            algoritmo.ordenar(entrada);

            if (!Arrays.equals(entrada, esperado)) {
                throw new AssertionError(nome + " falhou para a entrada " + Arrays.toString(caso));
            }
        }

        System.out.println(nome + ": OK");
    }

    private static void testarBucketSort() {
        double[][] casos = {
            {0.00, 0.08, 0.17, 0.26, 0.34, 0.45, 0.57, 0.68, 0.82, 0.99},
            {0.99, 0.90, 0.82, 0.71, 0.63, 0.55, 0.46, 0.34, 0.22, 0.10, 0.00},
            {0.78, 0.17, 0.39, 0.26, 0.72, 0.94, 0.21, 0.12, 0.23, 0.68, 0.04, 0.89, 0.55},
            {0.45, 0.12, 0.45, 0.89, 0.01, 0.32, 0.12, 0.70, 0.55, 0.22, 0.45, 0.01, 0.70, 0.32}
        };

        for (double[] caso : casos) {
            double[] entrada = Arrays.copyOf(caso, caso.length);
            double[] esperado = Arrays.copyOf(caso, caso.length);
            Arrays.sort(esperado);

            OrdenadoresLineares.bucketSort(entrada);

            if (!Arrays.equals(entrada, esperado)) {
                throw new AssertionError("Bucket Sort falhou para a entrada " + Arrays.toString(caso));
            }
        }

        System.out.println("Bucket Sort: OK");
    }

    private static void testarEntradasInvalidas() {
        esperarErro(() -> OrdenadoresLineares.countingSort(new int[] {4, 2, -1, 8, 3}));
        esperarErro(() -> OrdenadoresLineares.radixSort(new int[] {4, 2, -1, 8, 3}));
        esperarErro(() -> OrdenadoresLineares.bucketSort(new double[] {0.2, 1.0, 0.7}));

        System.out.println("Entradas invalidas: OK");
    }

    private static void esperarErro(Execucao execucao) {
        try {
            execucao.executar();
            throw new AssertionError("Era esperada uma IllegalArgumentException.");
        } catch (IllegalArgumentException esperado) {
        }
    }

    @FunctionalInterface
    private interface AlgoritmoInteiro {
        void ordenar(int[] vetor);
    }

    @FunctionalInterface
    private interface Execucao {
        void executar();
    }
}
