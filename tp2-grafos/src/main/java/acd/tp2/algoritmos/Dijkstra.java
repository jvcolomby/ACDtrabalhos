package acd.tp2.algoritmos;

import acd.tp2.grafos.Edge;
import acd.tp2.grafos.IGraph;
import java.util.Arrays;
import java.util.Comparator;
import java.util.PriorityQueue;

public class Dijkstra {
    private record Pendente(int vertice, double distancia) {}

    public static ResultadoCaminhos calcular(IGraph grafo, int origem) {
        if (grafo == null) throw new IllegalArgumentException("Grafo ausente");
        int tamanho = grafo.numVertices();
        if (origem < 0 || origem >= tamanho) throw new IndexOutOfBoundsException("Origem inválida");
        for (Edge aresta : grafo.edges()) {
            if (aresta.getWeight() < 0) {
                throw new IllegalArgumentException("Dijkstra não aceita pesos negativos");
            }
        }

        double[] distancias = new double[tamanho];
        int[] predecessores = new int[tamanho];
        Arrays.fill(distancias, Double.POSITIVE_INFINITY);
        Arrays.fill(predecessores, -1);
        distancias[origem] = 0;
        PriorityQueue<Pendente> fila = new PriorityQueue<>(
                Comparator.comparingDouble(Pendente::distancia));
        fila.add(new Pendente(origem, 0));

        while (!fila.isEmpty()) {
            Pendente atual = fila.remove();
            int u = atual.vertice();
            if (atual.distancia() > distancias[u]) continue;
            for (Edge aresta : grafo.adj(u)) {
                int v = aresta.getU().getId() == u
                        ? aresta.getV().getId() : aresta.getU().getId();
                double alternativa = distancias[u] + aresta.getWeight();
                if (alternativa < distancias[v]) {
                    distancias[v] = alternativa;
                    predecessores[v] = u;
                    fila.add(new Pendente(v, alternativa));
                }
            }
        }
        return new ResultadoCaminhos(origem, distancias, predecessores);
    }
}
