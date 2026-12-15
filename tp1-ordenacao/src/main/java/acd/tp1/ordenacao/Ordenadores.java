package acd.tp1.ordenacao;

import java.util.Arrays;

public final class Ordenadores {
    private Ordenadores() {
    }

    public static <T extends Comparable<? super T>> void bubbleSort(T[] vetor) {
        validarVetor(vetor);

        for (int ultimo = vetor.length - 1; ultimo > 0; ultimo--) {
            boolean houveTroca = false;

            for (int i = 0; i < ultimo; i++) {
                if (vetor[i].compareTo(vetor[i + 1]) > 0) {
                    trocar(vetor, i, i + 1);
                    houveTroca = true;
                }
            }

            if (!houveTroca) {
                return;
            }
        }
    }

    public static <T extends Comparable<? super T>> void insertionSort(T[] vetor) {
        validarVetor(vetor);

        for (int i = 1; i < vetor.length; i++) {
            T atual = vetor[i];
            int j = i - 1;

            while (j >= 0 && vetor[j].compareTo(atual) > 0) {
                vetor[j + 1] = vetor[j];
                j--;
            }

            vetor[j + 1] = atual;
        }
    }

    public static <T extends Comparable<? super T>> void selectionSort(T[] vetor) {
        validarVetor(vetor);

        for (int inicio = 0; inicio < vetor.length - 1; inicio++) {
            int menorIndice = inicio;

            for (int i = inicio + 1; i < vetor.length; i++) {
                if (vetor[i].compareTo(vetor[menorIndice]) < 0) {
                    menorIndice = i;
                }
            }

            trocar(vetor, inicio, menorIndice);
        }
    }

    public static <T extends Comparable<? super T>> void shellSort(T[] vetor) {
        validarVetor(vetor);

        for (int intervalo = vetor.length / 2; intervalo > 0; intervalo /= 2) {
            for (int i = intervalo; i < vetor.length; i++) {
                T atual = vetor[i];
                int j = i;

                while (j >= intervalo && vetor[j - intervalo].compareTo(atual) > 0) {
                    vetor[j] = vetor[j - intervalo];
                    j -= intervalo;
                }

                vetor[j] = atual;
            }
        }
    }

    public static <T extends Comparable<? super T>> void heapSort(T[] vetor) {
        validarVetor(vetor);

        for (int pai = vetor.length / 2 - 1; pai >= 0; pai--) {
            ajustarHeap(vetor, vetor.length, pai);
        }

        for (int ultimo = vetor.length - 1; ultimo > 0; ultimo--) {
            trocar(vetor, 0, ultimo);
            ajustarHeap(vetor, ultimo, 0);
        }
    }

    public static <T extends Comparable<? super T>> void mergeSort(T[] vetor) {
        validarVetor(vetor);

        if (vetor.length < 2) {
            return;
        }

        T[] auxiliar = Arrays.copyOf(vetor, vetor.length);
        mergeSort(vetor, auxiliar, 0, vetor.length - 1);
    }

    public static <T extends Comparable<? super T>> void quickSort(T[] vetor) {
        validarVetor(vetor);
        quickSort(vetor, 0, vetor.length - 1);
    }

    private static <T extends Comparable<? super T>> void ajustarHeap(T[] vetor, int tamanho, int raiz) {
        int maior = raiz;
        int filhoEsquerdo = 2 * raiz + 1;
        int filhoDireito = 2 * raiz + 2;

        if (filhoEsquerdo < tamanho && vetor[filhoEsquerdo].compareTo(vetor[maior]) > 0) {
            maior = filhoEsquerdo;
        }

        if (filhoDireito < tamanho && vetor[filhoDireito].compareTo(vetor[maior]) > 0) {
            maior = filhoDireito;
        }

        if (maior != raiz) {
            trocar(vetor, raiz, maior);
            ajustarHeap(vetor, tamanho, maior);
        }
    }

    private static <T extends Comparable<? super T>> void mergeSort(
        T[] vetor,
        T[] auxiliar,
        int inicio,
        int fim
    ) {
        if (inicio >= fim) {
            return;
        }

        int meio = inicio + (fim - inicio) / 2;
        mergeSort(vetor, auxiliar, inicio, meio);
        mergeSort(vetor, auxiliar, meio + 1, fim);
        mesclar(vetor, auxiliar, inicio, meio, fim);
    }

    private static <T extends Comparable<? super T>> void mesclar(
        T[] vetor,
        T[] auxiliar,
        int inicio,
        int meio,
        int fim
    ) {
        System.arraycopy(vetor, inicio, auxiliar, inicio, fim - inicio + 1);

        int esquerda = inicio;
        int direita = meio + 1;
        int atual = inicio;

        while (esquerda <= meio && direita <= fim) {
            if (auxiliar[esquerda].compareTo(auxiliar[direita]) <= 0) {
                vetor[atual++] = auxiliar[esquerda++];
            } else {
                vetor[atual++] = auxiliar[direita++];
            }
        }

        while (esquerda <= meio) {
            vetor[atual++] = auxiliar[esquerda++];
        }
    }

    private static <T extends Comparable<? super T>> void quickSort(T[] vetor, int inicio, int fim) {
        while (inicio < fim) {
            int pivo = particionar(vetor, inicio, fim);

            if (pivo - inicio < fim - pivo) {
                quickSort(vetor, inicio, pivo - 1);
                inicio = pivo + 1;
            } else {
                quickSort(vetor, pivo + 1, fim);
                fim = pivo - 1;
            }
        }
    }

    private static <T extends Comparable<? super T>> int particionar(T[] vetor, int inicio, int fim) {
        int meio = inicio + (fim - inicio) / 2;

        if (vetor[inicio].compareTo(vetor[meio]) > 0) {
            trocar(vetor, inicio, meio);
        }
        if (vetor[inicio].compareTo(vetor[fim]) > 0) {
            trocar(vetor, inicio, fim);
        }
        if (vetor[meio].compareTo(vetor[fim]) > 0) {
            trocar(vetor, meio, fim);
        }

        trocar(vetor, meio, fim);
        T pivo = vetor[fim];
        int menor = inicio;

        for (int atual = inicio; atual < fim; atual++) {
            if (vetor[atual].compareTo(pivo) <= 0) {
                trocar(vetor, menor, atual);
                menor++;
            }
        }

        trocar(vetor, menor, fim);
        return menor;
    }

    private static <T> void trocar(T[] vetor, int primeiro, int segundo) {
        T auxiliar = vetor[primeiro];
        vetor[primeiro] = vetor[segundo];
        vetor[segundo] = auxiliar;
    }

    private static void validarVetor(Object[] vetor) {
        if (vetor == null) {
            throw new IllegalArgumentException("O vetor nao pode ser nulo.");
        }
    }
}
