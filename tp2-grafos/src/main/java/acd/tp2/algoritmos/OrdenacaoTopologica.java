package acd.tp2.algoritmos;

import acd.tp2.grafos.Edge;
import acd.tp2.grafos.GraphType;
import acd.tp2.grafos.IGraph;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public class OrdenacaoTopologica {
    public static List<Integer> executar(IGraph grafo) {
        if (grafo.type() != GraphType.DIRECTED) {
            throw new IllegalArgumentException("Ordenação topológica exige dígrafo");
        }
        int n = grafo.numVertices();
        int[] entradas = new int[n];
        for (Edge aresta : grafo.edges()) entradas[aresta.getV().getId()]++;
        Queue<Integer> fila = new ArrayDeque<>();
        for (int i = 0; i < n; i++) if (entradas[i] == 0) fila.add(i);
        List<Integer> ordem = new ArrayList<>();
        while (!fila.isEmpty()) {
            int atual = fila.remove();
            ordem.add(atual);
            for (Edge aresta : grafo.adj(atual)) {
                int destino = aresta.getV().getId();
                if (--entradas[destino] == 0) fila.add(destino);
            }
        }
        if (ordem.size() != n) throw new IllegalArgumentException("O dígrafo contém ciclo");
        return ordem;
    }
}
