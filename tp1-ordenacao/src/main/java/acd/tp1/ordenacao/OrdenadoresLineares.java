package acd.tp1.ordenacao;

import java.util.ArrayList;
import java.util.List;

/**
 * Algoritmos de ordenacao que dependem de propriedades especificas da entrada.
 */
public final class OrdenadoresLineares {
    private OrdenadoresLineares() {
    }

    /**
     * Ordena inteiros nao negativos. O custo depende do maior valor presente no vetor.
     */
    public static void countingSort(int[] vetor) {
        validarVetor(vetor);

        if (vetor.length < 2) {
            return;
        }

        int maior = 0;
        for (int valor : vetor) {
            if (valor < 0) {
                throw new IllegalArgumentException("Counting Sort aceita apenas inteiros nao negativos.");
            }
            maior = Math.max(maior, valor);
        }

        int[] contagens = new int[maior + 1];
        for (int valor : vetor) {
            contagens[valor]++;
        }

        int indice = 0;
        for (int valor = 0; valor < contagens.length; valor++) {
            while (contagens[valor] > 0) {
                vetor[indice++] = valor;
                contagens[valor]--;
            }
        }
    }

    /**
     * Ordena inteiros nao negativos usando a base decimal.
     */
    public static void radixSort(int[] vetor) {
        validarVetor(vetor);

        if (vetor.length < 2) {
            return;
        }

        int maior = 0;
        for (int valor : vetor) {
            if (valor < 0) {
                throw new IllegalArgumentException("Radix Sort aceita apenas inteiros nao negativos.");
            }
            maior = Math.max(maior, valor);
        }

        int[] auxiliar = new int[vetor.length];
        for (long expoente = 1; maior / expoente > 0; expoente *= 10) {
            ordenarPorDigito(vetor, auxiliar, (int) expoente);
        }
    }

    /**
     * Ordena valores no intervalo [0, 1). A distribuicao dos valores influencia o desempenho.
     */
    public static void bucketSort(double[] vetor) {
        validarVetor(vetor);

        if (vetor.length < 2) {
            return;
        }

        List<List<Double>> baldes = new ArrayList<>(vetor.length);
        for (int i = 0; i < vetor.length; i++) {
            baldes.add(new ArrayList<>());
        }

        for (double valor : vetor) {
            if (Double.isNaN(valor) || valor < 0.0 || valor >= 1.0) {
                throw new IllegalArgumentException("Bucket Sort aceita apenas valores no intervalo [0, 1).");
            }
            baldes.get((int) (valor * vetor.length)).add(valor);
        }

        int indice = 0;
        for (List<Double> balde : baldes) {
            insertionSort(balde);
            for (double valor : balde) {
                vetor[indice++] = valor;
            }
        }
    }

    private static void ordenarPorDigito(int[] vetor, int[] auxiliar, int expoente) {
        int[] contagens = new int[10];

        for (int valor : vetor) {
            contagens[(valor / expoente) % 10]++;
        }

        for (int i = 1; i < contagens.length; i++) {
            contagens[i] += contagens[i - 1];
        }

        for (int i = vetor.length - 1; i >= 0; i--) {
            int valor = vetor[i];
            int digito = (valor / expoente) % 10;
            auxiliar[--contagens[digito]] = valor;
        }

        System.arraycopy(auxiliar, 0, vetor, 0, vetor.length);
    }

    private static void insertionSort(List<Double> valores) {
        for (int i = 1; i < valores.size(); i++) {
            double atual = valores.get(i);
            int j = i - 1;

            while (j >= 0 && valores.get(j) > atual) {
                valores.set(j + 1, valores.get(j));
                j--;
            }

            valores.set(j + 1, atual);
        }
    }

    private static void validarVetor(Object vetor) {
        if (vetor == null) {
            throw new IllegalArgumentException("O vetor nao pode ser nulo.");
        }
    }
}
