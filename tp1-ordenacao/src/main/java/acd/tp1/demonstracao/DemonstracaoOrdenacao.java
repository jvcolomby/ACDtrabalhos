package acd.tp1.demonstracao;

import java.util.Arrays;

public final class DemonstracaoOrdenacao {
    private DemonstracaoOrdenacao() {
    }

    public static void main(String[] args) {
        Integer[] entrada = {7, 3, 9, 1, 3};

        demonstrarBubbleSort(Arrays.copyOf(entrada, entrada.length));
        demonstrarInsertionSort(Arrays.copyOf(entrada, entrada.length));
        demonstrarSelectionSort(Arrays.copyOf(entrada, entrada.length));
    }

    private static void demonstrarBubbleSort(Integer[] vetor) {
        System.out.println("\n=== Bubble Sort ===");
        System.out.println("Entrada: " + Arrays.toString(vetor));

        int passo = 1;
        for (int ultimo = vetor.length - 1; ultimo > 0; ultimo--) {
            for (int i = 0; i < ultimo; i++) {
                if (vetor[i] > vetor[i + 1]) {
                    trocar(vetor, i, i + 1);
                    System.out.println("Passo " + passo++ + ": " + Arrays.toString(vetor));
                }
            }
        }

        System.out.println("Resultado: " + Arrays.toString(vetor));
    }

    private static void demonstrarInsertionSort(Integer[] vetor) {
        System.out.println("\n=== Insertion Sort ===");
        System.out.println("Entrada: " + Arrays.toString(vetor));

        for (int i = 1; i < vetor.length; i++) {
            int atual = vetor[i];
            int j = i - 1;

            while (j >= 0 && vetor[j] > atual) {
                vetor[j + 1] = vetor[j];
                j--;
            }

            vetor[j + 1] = atual;
            System.out.println("Insere " + atual + ": " + Arrays.toString(vetor));
        }

        System.out.println("Resultado: " + Arrays.toString(vetor));
    }

    private static void demonstrarSelectionSort(Integer[] vetor) {
        System.out.println("\n=== Selection Sort ===");
        System.out.println("Entrada: " + Arrays.toString(vetor));

        for (int inicio = 0; inicio < vetor.length - 1; inicio++) {
            int menorIndice = inicio;

            for (int i = inicio + 1; i < vetor.length; i++) {
                if (vetor[i] < vetor[menorIndice]) {
                    menorIndice = i;
                }
            }

            trocar(vetor, inicio, menorIndice);
            System.out.println("Posicao " + inicio + ": " + Arrays.toString(vetor));
        }

        System.out.println("Resultado: " + Arrays.toString(vetor));
    }

    private static void trocar(Integer[] vetor, int primeiro, int segundo) {
        int auxiliar = vetor[primeiro];
        vetor[primeiro] = vetor[segundo];
        vetor[segundo] = auxiliar;
    }
}
