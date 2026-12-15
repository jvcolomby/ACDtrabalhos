package acd.tp2.algoritmos;

import acd.tp2.grafos.Edge;
import acd.tp2.grafos.GraphType;
import acd.tp2.grafos.IGraph;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public class Prim {
    public static ResultadoArvoreGeradora calcular(IGraph grafo, int origem) {
        if (grafo == null || grafo.type() != GraphType.UNDIRECTED) {
            throw new IllegalArgumentException("Prim requer grafo não dirigido");
        }
        int n = grafo.numVertices();
        if (origem < 0 || origem >= n) throw new IndexOutOfBoundsException("Origem inválida");
        boolean[] visitado = new boolean[n];
        PriorityQueue<Edge> fila = new PriorityQueue<>(Comparator.comparingDouble(Edge::getWeight));
        List<Edge> escolhidas = new ArrayList<>();
        double peso = 0;
        visitado[origem] = true;
        fila.addAll(grafo.adj(origem));
        while (!fila.isEmpty() && escolhidas.size() < n - 1) {
            Edge aresta = fila.remove();
            int u = aresta.getU().getId();
            int v = aresta.getV().getId();
            if (visitado[u] && visitado[v]) continue;
            int novo = visitado[u] ? v : u;
            visitado[novo] = true;
            escolhidas.add(aresta);
            peso += aresta.getWeight();
            for (Edge proxima : grafo.adj(novo)) {
                if (!visitado[proxima.getU().getId()] || !visitado[proxima.getV().getId()]) {
                    fila.add(proxima);
                }
            }
        }
        if (escolhidas.size() != n - 1) {
            throw new IllegalArgumentException("Grafo desconexo: não existe árvore geradora");
        }
        return new ResultadoArvoreGeradora(escolhidas, peso);
    }
}
