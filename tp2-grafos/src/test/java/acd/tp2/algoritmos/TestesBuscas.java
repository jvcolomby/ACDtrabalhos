package acd.tp2.algoritmos;

import acd.tp2.grafos.AdjListGraph;
import acd.tp2.grafos.AdjMatrixGraph;
import acd.tp2.grafos.GraphType;
import acd.tp2.grafos.IGraph;
import java.util.List;

public class TestesBuscas {
    public static void main(String[] args) {
        verificar(new AdjListGraph(5, GraphType.DIRECTED));
        verificar(new AdjMatrixGraph(5, GraphType.DIRECTED));
        System.out.println("Buscas e ordenação topológica: OK");
    }

    private static void verificar(IGraph grafo) {
        grafo.addEdge(0, 1);
        grafo.addEdge(0, 2);
        grafo.addEdge(1, 3);
        grafo.addEdge(2, 3);
        grafo.addEdge(3, 4);
        exigir(BuscaEmLargura.executar(grafo, 0).equals(List.of(0, 1, 2, 3, 4)));
        exigir(BuscaEmProfundidade.executar(grafo, 0).size() == 5);
        List<Integer> ordem = OrdenacaoTopologica.executar(grafo);
        exigir(ordem.indexOf(0) < ordem.indexOf(1));
        exigir(ordem.indexOf(1) < ordem.indexOf(3));
        exigir(ordem.indexOf(3) < ordem.indexOf(4));
        grafo.addEdge(4, 0);
        try {
            OrdenacaoTopologica.executar(grafo);
            throw new AssertionError("Ciclo não detectado");
        } catch (IllegalArgumentException esperado) {
            exigir(esperado.getMessage().contains("ciclo"));
        }
    }

    private static void exigir(boolean condicao) {
        if (!condicao) throw new AssertionError("Resultado incorreto");
    }
}
