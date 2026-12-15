package acd.tp2.algoritmos;

import acd.tp2.grafos.Edge;
import acd.tp2.grafos.GraphType;
import acd.tp2.grafos.IGraph;
import java.util.Arrays;

public class FloydWarshall {
    public static ResultadoTodosCaminhos calcular(IGraph grafo) {
        if (grafo == null) throw new IllegalArgumentException("Grafo ausente");
        int n = grafo.numVertices();
        double[][] distancias = new double[n][n];
        int[][] proximo = new int[n][n];
        for (int i = 0; i < n; i++) {
            Arrays.fill(distancias[i], Double.POSITIVE_INFINITY);
            Arrays.fill(proximo[i], -1);
            distancias[i][i] = 0;
            proximo[i][i] = i;
        }
        for (Edge aresta : grafo.edges()) {
            int u = aresta.getU().getId();
            int v = aresta.getV().getId();
            if (aresta.getWeight() < distancias[u][v]) {
                distancias[u][v] = aresta.getWeight();
                proximo[u][v] = v;
            }
            if (grafo.type() == GraphType.UNDIRECTED && aresta.getWeight() < distancias[v][u]) {
                distancias[v][u] = aresta.getWeight();
                proximo[v][u] = u;
            }
        }
        for (int k = 0; k < n; k++) {
            for (int u = 0; u < n; u++) {
                if (Double.isInfinite(distancias[u][k])) continue;
                for (int v = 0; v < n; v++) {
                    double alternativa = distancias[u][k] + distancias[k][v];
                    if (alternativa < distancias[u][v]) {
                        distancias[u][v] = alternativa;
                        proximo[u][v] = proximo[u][k];
                    }
                }
            }
        }
        for (int i = 0; i < n; i++) {
            if (distancias[i][i] < 0) {
                throw new IllegalStateException("Ciclo de peso negativo");
            }
        }
        return new ResultadoTodosCaminhos(distancias, proximo);
    }
}
