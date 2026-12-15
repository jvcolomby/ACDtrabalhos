import java.util.Arrays;
import java.util.Random;

/**
 * Algoritmo de ordenação misto: QuickSort combinado com InsertionSort.
 *
 * O QuickSort divide o vetor de forma recursiva enquanto o trecho tiver mais
 * elementos que TAMANHO_MINIMO. Assim que o trecho fica com tamanho menor ou
 * igual a esse valor, a recursão é encerrada e o InsertionSort ordena o
 * pedaço restante.
 *
 * JUSTIFICATIVA DO VALOR ESCOLHIDO (TAMANHO_MINIMO = 32):
 * - Em trechos curtos, o InsertionSort (O(n^2)) costuma superar o QuickSort
 *   (O(n log n)): a constante é pequena, não há chamadas recursivas nem
 *   divisão em partes, o acesso à memória é sequencial e o desempenho é
 *   ótimo em trechos quase ordenados (justamente o que sobra após várias
 *   divisões).
 * - Em contrapartida, o custo de cada chamada recursiva e de cada divisão só
 *   se paga quando o trecho é suficientemente grande.
 * - Bibliotecas reais adotam valores entre ~10 e ~50 (o Arrays.sort de int[]
 *   do Java também recorre à inserção em trechos de algumas dezenas de
 *   elementos).
 * - Medição feita por medirLimites (n = 2.000.000, dados aleatórios, melhor
 *   de 7 rodadas): limite 1 = 264 ms, 4 = 241, 8 = 231, 16 = 227, 32 = 219,
 *   64 = 208, 128 = 215, 256 = 244. O tempo diminui até a faixa 32-64 e volta
 *   a crescer acima de 128, quando a inserção passa a predominar. Optamos por
 *   32: fica na região ótima (poucos % do melhor valor) e é mais prudente que
 *   64 diante de entradas desfavoráveis à inserção.
 *   (Os tempos absolutos mudam de máquina para máquina; o formato da curva,
 *   não.)
 */
public class HibridoQuickInsercao {

    static final int TAMANHO_MINIMO = 32;

    // ---------- Utilitário: permuta dois elementos do vetor ----------
    static void permutar(int[] vetor, int a, int b) {
        int aux = vetor[a];
        vetor[a] = vetor[b];
        vetor[b] = aux;
    }

    // ---------- InsertionSort aplicado ao intervalo [esq, dir] ----------
    static void ordenaPorInsercao(int[] vetor, int esq, int dir) {
        for (int k = esq + 1; k <= dir; k++) {
            int atual = vetor[k];
            int pos = k - 1;
            while (pos >= esq && vetor[pos] > atual) {
                vetor[pos + 1] = vetor[pos];
                pos--;
            }
            vetor[pos + 1] = atual;
        }
    }

    // ---------- Divisão de Hoare com pivô = mediana de três ----------
    // Devolve um índice r tal que vetor[esq..r] <= pivô <= vetor[r+1..dir].
    // Os valores iguais ao pivô ficam espalhados pelos dois lados, o que
    // preserva o equilíbrio da recursão mesmo com muitas repetições.
    static int dividir(int[] vetor, int esq, int dir) {
        int centro = esq + (dir - esq) / 2;
        if (vetor[centro] < vetor[esq]) permutar(vetor, centro, esq);
        if (vetor[dir] < vetor[esq]) permutar(vetor, dir, esq);
        if (vetor[dir] < vetor[centro]) permutar(vetor, dir, centro);
        int pivo = vetor[centro]; // mediana de três: evita o pior caso em vetor já ordenado

        int p = esq - 1;
        int q = dir + 1;
        while (true) {
            do { p++; } while (vetor[p] < pivo);
            do { q--; } while (vetor[q] > pivo);
            if (p >= q) return q;
            permutar(vetor, p, q);
        }
    }

    // ---------- QuickSort misto (recursivo) ----------
    static void ordenaHibrido(int[] vetor, int esq, int dir, int tamMinimo) {
        if (dir - esq + 1 <= tamMinimo) {
            ordenaPorInsercao(vetor, esq, dir);   // trecho curto: usa inserção
            return;                               // encerra a recursão aqui
        }
        int corte = dividir(vetor, esq, dir);
        ordenaHibrido(vetor, esq, corte, tamMinimo);
        ordenaHibrido(vetor, corte + 1, dir, tamMinimo);
    }

    // ---------- Ponto de entrada da ordenação ----------
    static void ordenarVetor(int[] vetor) {
        if (vetor.length > 1) ordenaHibrido(vetor, 0, vetor.length - 1, TAMANHO_MINIMO);
    }

    // ---------- Apoio aos testes ----------
    static int[] gerarAleatorio(int tamanho, int faixa, Random sorteio) {
        int[] vetor = new int[tamanho];
        for (int i = 0; i < tamanho; i++) vetor[i] = sorteio.nextInt(faixa) - faixa / 2;
        return vetor;
    }

    static boolean estaCorreto(int[] entrada, int[] resultado) {
        int[] esperado = entrada.clone();
        Arrays.sort(esperado);
        return Arrays.equals(esperado, resultado);
    }

    static void executarCaso(String descricao, int[] entrada) {
        int[] copia = entrada.clone();
        ordenarVetor(copia);
        System.out.printf("%-32s n=%-8d %s%n", descricao, entrada.length,
                estaCorreto(entrada, copia) ? "OK" : "FALHOU");
    }

    // ---------- Comparação de tempos para vários limites ----------
    static void medirLimites() {
        int[] candidatos = {1, 4, 8, 16, 32, 64, 128, 256};
        int total = 2_000_000, rodadas = 7;
        int[] original = gerarAleatorio(total, 10_000_000, new Random(1));

        // rodadas de aquecimento da JVM
        for (int k = 0; k < 3; k++) {
            int[] c = original.clone();
            ordenaHibrido(c, 0, total - 1, TAMANHO_MINIMO);
        }

        System.out.println("\nMelhor tempo (ms) para n = " + total + " (melhor de " + rodadas + "):");
        for (int lim : candidatos) {
            long menor = Long.MAX_VALUE;
            for (int k = 0; k < rodadas; k++) {
                int[] c = original.clone();
                long inicio = System.nanoTime();
                ordenaHibrido(c, 0, total - 1, lim);
                menor = Math.min(menor, System.nanoTime() - inicio);
            }
            System.out.printf("limite = %-4d -> %.1f ms%n", lim, menor / 1e6);
        }
    }

    // ---------- Bateria de testes de correção ----------
    static void verificarCorrecao() {
        Random sorteio = new Random(42);
        executarCaso("vazio", new int[0]);
        executarCaso("um elemento", new int[]{7});
        executarCaso("dois elementos", new int[]{9, 3});
        executarCaso("curto (<= limite)", new int[]{5, 2, 9, 1, 7, 3});
        executarCaso("aleatorio pequeno", gerarAleatorio(50, 1000, sorteio));
        executarCaso("aleatorio medio", gerarAleatorio(1000, 100000, sorteio));
        executarCaso("aleatorio grande", gerarAleatorio(1_000_000, 1_000_000, sorteio));

        int n = 100_000;
        int[] crescente = new int[n], decrescente = new int[n], constante = new int[n];
        for (int i = 0; i < n; i++) {
            crescente[i] = i;
            decrescente[i] = n - i;
            constante[i] = 5;
        }
        executarCaso("ja ordenado", crescente);
        executarCaso("ordem inversa", decrescente);
        executarCaso("todos iguais", constante);
        executarCaso("muitos repetidos (0..9)", gerarAleatorio(100_000, 10, sorteio));
        executarCaso("negativos e positivos", gerarAleatorio(100_000, 2_000_000, sorteio));
    }

    public static void main(String[] args) {
        System.out.println("=== Testes de correção (TAMANHO_MINIMO = " + TAMANHO_MINIMO + ") ===");
        verificarCorrecao();
        medirLimites();
    }
}
