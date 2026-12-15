package acd.tp2.algoritmos;

import acd.tp2.grafos.Edge;
import acd.tp2.grafos.IGraph;
import java.util.Arrays;

public class BellmanFord {
    public static ResultadoCaminhos calcular(IGraph grafo, int origem) {
        if (grafo == null) throw new IllegalArgumentException("Grafo ausente");
        int tamanho = grafo.numVertices();
        if (origem < 0 || origem >= tamanho) throw new IndexOutOfBoundsException("Origem inválida");

        double[] distancias = new double[tamanho];
        int[] predecessores = new int[tamanho];
        Arrays.fill(distancias, Double.POSITIVE_INFINITY);
        Arrays.fill(predecessores, -1);
        distancias[origem] = 0;

        for (int i = 1; i < tamanho; i++) {
            boolean mudou = false;
            for (int u = 0; u < tamanho; u++) {
                for (Edge aresta : grafo.adj(u)) {
                    int v = aresta.getU().getId() == u
                            ? aresta.getV().getId() : aresta.getU().getId();
                    mudou |= relaxar(u, v, aresta.getWeight(), distancias, predecessores);
                }
            }
            if (!mudou) break;
        }

        for (int u = 0; u < tamanho; u++) {
            for (Edge aresta : grafo.adj(u)) {
                int v = aresta.getU().getId() == u
                        ? aresta.getV().getId() : aresta.getU().getId();
                if (melhora(u, v, aresta.getWeight(), distancias)) {
                    throw new IllegalStateException("Ciclo de peso negativo alcançável pela origem");
                }
            }
        }
        return new ResultadoCaminhos(origem, distancias, predecessores);
    }

    private static boolean relaxar(int u, int v, double peso, double[] distancias, int[] predecessores) {
        if (!melhora(u, v, peso, distancias)) return false;
        distancias[v] = distancias[u] + peso;
        predecessores[v] = u;
        return true;
    }

    private static boolean melhora(int u, int v, double peso, double[] distancias) {
        return Double.isFinite(distancias[u]) && distancias[u] + peso < distancias[v];
    }
}
