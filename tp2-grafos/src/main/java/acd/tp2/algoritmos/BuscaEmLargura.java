package acd.tp2.algoritmos;

import acd.tp2.grafos.Edge;
import acd.tp2.grafos.IGraph;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public class BuscaEmLargura {
    public static List<Integer> executar(IGraph grafo, int origem) {
        grafo.adj(origem);
        boolean[] visitado = new boolean[grafo.numVertices()];
        Queue<Integer> fila = new ArrayDeque<>();
        List<Integer> ordem = new ArrayList<>();
        visitado[origem] = true;
        fila.add(origem);
        while (!fila.isEmpty()) {
            int atual = fila.remove();
            ordem.add(atual);
            for (Edge aresta : grafo.adj(atual)) {
                int proximo = aresta.getU().getId() == atual
                        ? aresta.getV().getId() : aresta.getU().getId();
                if (!visitado[proximo]) {
                    visitado[proximo] = true;
                    fila.add(proximo);
                }
            }
        }
        return ordem;
    }
}
