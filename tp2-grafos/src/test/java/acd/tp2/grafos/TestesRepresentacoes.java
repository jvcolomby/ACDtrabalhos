package acd.tp2.grafos;

public class TestesRepresentacoes {
    public static void main(String[] args) {
        verificar(new AdjListGraph(3, GraphType.DIRECTED));
        verificar(new AdjMatrixGraph(3, GraphType.DIRECTED));
        verificarNaoDirigido(new AdjListGraph(3, GraphType.UNDIRECTED));
        verificarNaoDirigido(new AdjMatrixGraph(3, GraphType.UNDIRECTED));
        System.out.println("Representações: OK");
    }

    private static void verificar(IGraph grafo) {
        grafo.addEdge(0, 1, 2.5);
        grafo.addEdge(1, 2);
        exigir(grafo.numVertices() == 3 && grafo.numEdges() == 2);
        exigir(grafo.getEdge(0, 1).getWeight() == 2.5);
        exigir(grafo.getEdge(1, 0) == null);
        exigir(grafo.adj(1).size() == 1);
        exigir(grafo.getEdge(1, 2).getWeight() == 1.0);
        esperarErro(() -> grafo.addEdge(0, 1));
        esperarErro(() -> grafo.adj(3));
    }

    private static void verificarNaoDirigido(IGraph grafo) {
        grafo.addEdge(0, 2, 4.0);
        exigir(grafo.numEdges() == 1);
        exigir(grafo.getEdge(0, 2) == grafo.getEdge(2, 0));
        exigir(grafo.adj(0).size() == 1 && grafo.adj(2).size() == 1);
        esperarErro(() -> grafo.addEdge(2, 0));
    }

    private static void exigir(boolean condicao) {
        if (!condicao) throw new AssertionError("Representação incorreta");
    }

    private static void esperarErro(Runnable acao) {
        try {
            acao.run();
            throw new AssertionError("Era esperada uma exceção");
        } catch (IllegalArgumentException | IndexOutOfBoundsException esperado) {
            // Entrada inválida rejeitada.
        }
    }
}
