package acd.tp2.algoritmos;

import acd.tp2.grafos.Edge;
import acd.tp2.grafos.IGraph;
import java.util.ArrayList;
import java.util.List;

public class BuscaEmProfundidade {
    public static List<Integer> executar(IGraph grafo, int origem) {
        grafo.adj(origem);
        boolean[] visitado = new boolean[grafo.numVertices()];
        List<Integer> ordem = new ArrayList<>();
        visitar(grafo, origem, visitado, ordem);
        return ordem;
    }

    private static void visitar(IGraph grafo, int atual, boolean[] visitado, List<Integer> ordem) {
        visitado[atual] = true;
        ordem.add(atual);
        for (Edge aresta : grafo.adj(atual)) {
            int proximo = aresta.getU().getId() == atual
                    ? aresta.getV().getId() : aresta.getU().getId();
            if (!visitado[proximo]) visitar(grafo, proximo, visitado, ordem);
        }
    }
}
