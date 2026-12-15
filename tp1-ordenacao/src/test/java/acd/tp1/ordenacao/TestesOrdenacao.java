package acd.tp1.ordenacao;

import java.util.Arrays;

public final class TestesOrdenacao {
    private static final Integer[][] CASOS_DE_TESTE = {
        {1, 2, 3, 4, 5, 6, 7, 8, 9, 10},
        {12, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1},
        {8, 2, 11, 4, 7, 1, 9, 3, 10, 6, 5},
        {4, 1, 4, 2, 4, 2, 1, 4, 3, 2, 3, 1, 4, 2},
        {42},
        {}
    };

    private TestesOrdenacao() {
    }

    public static void main(String[] args) {
        testar("Bubble Sort", Ordenadores::bubbleSort);
        testar("Insertion Sort", Ordenadores::insertionSort);
        testar("Selection Sort", Ordenadores::selectionSort);
        testar("Shell Sort", Ordenadores::shellSort);
        testar("Heap Sort", Ordenadores::heapSort);
        testar("Merge Sort", Ordenadores::mergeSort);
        testar("Quick Sort", Ordenadores::quickSort);

        System.out.println("Todos os testes de corretude passaram.");
    }

    private static void testar(String nome, Algoritmo algoritmo) {
        for (Integer[] caso : CASOS_DE_TESTE) {
            Integer[] entrada = Arrays.copyOf(caso, caso.length);
            Integer[] esperado = Arrays.copyOf(caso, caso.length);
            Arrays.sort(esperado);

            algoritmo.ordenar(entrada);

            if (!Arrays.equals(entrada, esperado)) {
                throw new AssertionError(
                    nome + " falhou para a entrada " + Arrays.toString(caso)
                );
            }
        }

        System.out.println(nome + ": OK");
    }

    @FunctionalInterface
    private interface Algoritmo {
        void ordenar(Integer[] vetor);
    }
}
