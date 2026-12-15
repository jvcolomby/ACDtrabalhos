package acd.tp2.algoritmos;

import acd.tp2.grafos.Edge;
import acd.tp2.grafos.GraphType;
import acd.tp2.grafos.IGraph;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Kruskal {
    public static ResultadoArvoreGeradora calcular(IGraph grafo) {
        if (grafo == null || grafo.type() != GraphType.UNDIRECTED) {
            throw new IllegalArgumentException("Kruskal requer grafo não dirigido");
        }
        int n = grafo.numVertices();
        int[] pai = new int[n];
        int[] tamanho = new int[n];
        for (int i = 0; i < n; i++) {
            pai[i] = i;
            tamanho[i] = 1;
        }
        List<Edge> ordenadas = new ArrayList<>(grafo.edges());
        ordenadas.sort(Comparator.comparingDouble(Edge::getWeight));
        List<Edge> escolhidas = new ArrayList<>();
        double peso = 0;
        for (Edge aresta : ordenadas) {
            int u = aresta.getU().getId();
            int v = aresta.getV().getId();
            int raizU = encontrar(pai, u);
            int raizV = encontrar(pai, v);
            if (raizU == raizV) continue;
            if (tamanho[raizU] < tamanho[raizV]) {
                int temporario = raizU;
                raizU = raizV;
                raizV = temporario;
            }
            pai[raizV] = raizU;
            tamanho[raizU] += tamanho[raizV];
            escolhidas.add(aresta);
            peso += aresta.getWeight();
            if (escolhidas.size() == n - 1) break;
        }
        if (n > 0 && escolhidas.size() != n - 1) {
            throw new IllegalArgumentException("Grafo desconexo: não existe árvore geradora");
        }
        return new ResultadoArvoreGeradora(escolhidas, peso);
    }

    private static int encontrar(int[] pai, int vertice) {
        if (pai[vertice] != vertice) pai[vertice] = encontrar(pai, pai[vertice]);
        return pai[vertice];
    }
}
