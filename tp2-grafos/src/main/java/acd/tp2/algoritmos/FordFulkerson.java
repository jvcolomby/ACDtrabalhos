package acd.tp2.algoritmos;

import acd.tp2.grafos.Edge;
import acd.tp2.grafos.GraphType;
import acd.tp2.grafos.IGraph;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Queue;

public class FordFulkerson {
    private static final double EPSILON = 1e-9;

    public static double calcular(IGraph grafo, int origem, int destino) {
        if (grafo == null || grafo.type() != GraphType.DIRECTED) {
            throw new IllegalArgumentException("Fluxo máximo requer dígrafo");
        }
        int n = grafo.numVertices();
        if (origem < 0 || origem >= n || destino < 0 || destino >= n || origem == destino) {
            throw new IllegalArgumentException("Origem e destino inválidos");
        }
        double[][] residual = new double[n][n];
        for (Edge aresta : grafo.edges()) {
            if (aresta.getWeight() < 0) {
                throw new IllegalArgumentException("Capacidade negativa");
            }
            int u = aresta.getU().getId();
            int v = aresta.getV().getId();
            residual[u][v] += aresta.getWeight();
        }
        double fluxo = 0;
        int[] pai = new int[n];
        while (buscarCaminho(residual, origem, destino, pai)) {
            double aumento = Double.POSITIVE_INFINITY;
            for (int v = destino; v != origem; v = pai[v]) {
                aumento = Math.min(aumento, residual[pai[v]][v]);
            }
            for (int v = destino; v != origem; v = pai[v]) {
                residual[pai[v]][v] -= aumento;
                residual[v][pai[v]] += aumento;
            }
            fluxo += aumento;
        }
        return fluxo;
    }

    private static boolean buscarCaminho(double[][] residual, int origem, int destino, int[] pai) {
        Arrays.fill(pai, -1);
        pai[origem] = origem;
        Queue<Integer> fila = new ArrayDeque<>();
        fila.add(origem);
        while (!fila.isEmpty()) {
            int u = fila.remove();
            for (int v = 0; v < residual.length; v++) {
                if (pai[v] != -1 || residual[u][v] <= EPSILON) continue;
                pai[v] = u;
                if (v == destino) return true;
                fila.add(v);
            }
        }
        return false;
    }
}
