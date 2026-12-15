package acd.tp2.algoritmos;

import acd.tp2.grafos.AdjListGraph;
import acd.tp2.grafos.AdjMatrixGraph;
import acd.tp2.grafos.GraphType;
import acd.tp2.grafos.IGraph;
import java.util.List;

public class TestesAlgoritmosRestantes {
    public static void main(String[] args) {
        testarArvore(new AdjListGraph(4, GraphType.UNDIRECTED));
        testarArvore(new AdjMatrixGraph(4, GraphType.UNDIRECTED));
        testarFloyd(new AdjListGraph(4, GraphType.DIRECTED));
        testarFloyd(new AdjMatrixGraph(4, GraphType.DIRECTED));
        testarFluxo(new AdjListGraph(4, GraphType.DIRECTED));
        testarFluxo(new AdjMatrixGraph(4, GraphType.DIRECTED));
        testarRestricoes();
        System.out.println("Prim, Kruskal, Floyd-Warshall e Ford-Fulkerson: OK");
    }

    private static void testarArvore(IGraph grafo) {
        grafo.addEdge(0, 1, 1);
        grafo.addEdge(0, 2, 4);
        grafo.addEdge(1, 2, 2);
        grafo.addEdge(1, 3, 5);
        grafo.addEdge(2, 3, 3);
        ResultadoArvoreGeradora prim = Prim.calcular(grafo, 0);
        ResultadoArvoreGeradora kruskal = Kruskal.calcular(grafo);
        exigir(prim.pesoTotal() == 6 && prim.arestas().size() == 3);
        exigir(kruskal.pesoTotal() == 6 && kruskal.arestas().size() == 3);
    }

    private static void testarFloyd(IGraph grafo) {
        grafo.addEdge(0, 1, 3);
        grafo.addEdge(0, 2, 10);
        grafo.addEdge(1, 2, -2);
        grafo.addEdge(2, 3, 5);
        ResultadoTodosCaminhos resultado = FloydWarshall.calcular(grafo);
        exigir(resultado.distancia(0, 3) == 6);
        exigir(resultado.caminho(0, 3).equals(List.of(0, 1, 2, 3)));
        exigir(Double.isInfinite(resultado.distancia(3, 0)));
        exigir(resultado.caminho(3, 0).isEmpty());
    }

    private static void testarFluxo(IGraph grafo) {
        grafo.addEdge(0, 1, 3);
        grafo.addEdge(0, 2, 2);
        grafo.addEdge(1, 2, 1);
        grafo.addEdge(1, 3, 2);
        grafo.addEdge(2, 3, 3);
        exigir(FordFulkerson.calcular(grafo, 0, 3) == 5);
    }

    private static void testarRestricoes() {
        IGraph desconexo = new AdjListGraph(3, GraphType.UNDIRECTED);
        desconexo.addEdge(0, 1, 2);
        esperarFalha(() -> Prim.calcular(desconexo, 0));
        esperarFalha(() -> Kruskal.calcular(desconexo));

        IGraph ciclo = new AdjListGraph(2, GraphType.DIRECTED);
        ciclo.addEdge(0, 1, -1);
        ciclo.addEdge(1, 0, -1);
        esperarFalha(() -> FloydWarshall.calcular(ciclo));
        esperarFalha(() -> FordFulkerson.calcular(ciclo, 0, 1));
    }

    private static void esperarFalha(Runnable operacao) {
        try {
            operacao.run();
            throw new AssertionError("Era esperada uma falha");
        } catch (IllegalArgumentException | IllegalStateException esperado) {
        }
    }

    private static void exigir(boolean condicao) {
        if (!condicao) throw new AssertionError("Resultado incorreto");
    }
}
