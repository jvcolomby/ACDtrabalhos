package acd.tp2.algoritmos;

import acd.tp2.grafos.AdjListGraph;
import acd.tp2.grafos.AdjMatrixGraph;
import acd.tp2.grafos.GraphType;
import acd.tp2.grafos.IGraph;
import acd.tp2.grafos.LeitorGrafos;
import acd.tp2.grafos.Representacao;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class TestesCaminhosMinimos {
    public static void main(String[] args) throws IOException {
        exemploPequeno(new AdjListGraph(5, GraphType.DIRECTED));
        exemploPequeno(new AdjMatrixGraph(5, GraphType.DIRECTED));
        exemploNaoDirigido(new AdjListGraph(3, GraphType.UNDIRECTED));
        exemploNaoDirigido(new AdjMatrixGraph(3, GraphType.UNDIRECTED));
        pesosNegativos();
        compararAmostra("sample100-1980.gr");
        compararAmostra("sample500-249500.gr");
        System.out.println("Dijkstra e Bellman-Ford: OK");
    }

    private static void exemploPequeno(IGraph grafo) {
        grafo.addEdge(0, 1, 10);
        grafo.addEdge(0, 2, 3);
        grafo.addEdge(2, 1, 1);
        grafo.addEdge(1, 3, 2);
        grafo.addEdge(2, 3, 8);
        conferir(Dijkstra.calcular(grafo, 0), 0, 4, 3, 6, Double.POSITIVE_INFINITY);
        conferir(BellmanFord.calcular(grafo, 0), 0, 4, 3, 6, Double.POSITIVE_INFINITY);
        exigir(Dijkstra.calcular(grafo, 0).caminhoAte(3).equals(List.of(0, 2, 1, 3)));
        exigir(BellmanFord.calcular(grafo, 0).caminhoAte(4).isEmpty());
    }

    private static void exemploNaoDirigido(IGraph grafo) {
        grafo.addEdge(0, 1, 4);
        grafo.addEdge(1, 2, 2);
        grafo.addEdge(0, 2, 9);
        conferir(Dijkstra.calcular(grafo, 0), 0, 4, 6);
        conferir(BellmanFord.calcular(grafo, 0), 0, 4, 6);
    }

    private static void pesosNegativos() {
        IGraph grafo = new AdjListGraph(3, GraphType.DIRECTED);
        grafo.addEdge(0, 1, 4);
        grafo.addEdge(0, 2, 5);
        grafo.addEdge(1, 2, -2);
        conferir(BellmanFord.calcular(grafo, 0), 0, 4, 2);
        try {
            Dijkstra.calcular(grafo, 0);
            throw new AssertionError("Peso negativo aceito pelo Dijkstra");
        } catch (IllegalArgumentException esperado) {
            exigir(esperado.getMessage().contains("negativos"));
        }
        grafo.addEdge(2, 1, -3);
        try {
            BellmanFord.calcular(grafo, 0);
            throw new AssertionError("Ciclo negativo não detectado");
        } catch (IllegalStateException esperado) {
            exigir(esperado.getMessage().contains("negativo"));
        }
    }

    private static void compararAmostra(String nome) throws IOException {
        Path arquivo = Path.of("dados/entradas/RandomGraphSamples.zip");
        IGraph lista = LeitorGrafos.lerZip(arquivo, nome, Representacao.LISTA);
        IGraph matriz = LeitorGrafos.lerZip(arquivo, nome, Representacao.MATRIZ);
        ResultadoCaminhos dijkstraLista = Dijkstra.calcular(lista, 0);
        ResultadoCaminhos dijkstraMatriz = Dijkstra.calcular(matriz, 0);
        ResultadoCaminhos bellmanLista = BellmanFord.calcular(lista, 0);
        ResultadoCaminhos bellmanMatriz = BellmanFord.calcular(matriz, 0);
        for (int v = 0; v < lista.numVertices(); v++) {
            double distancia = dijkstraLista.distanciaAte(v);
            exigir(distancia == dijkstraMatriz.distanciaAte(v));
            exigir(distancia == bellmanLista.distanciaAte(v));
            exigir(distancia == bellmanMatriz.distanciaAte(v));
        }
    }

    private static void conferir(ResultadoCaminhos resultado, double... esperado) {
        exigir(resultado.distancias().length == esperado.length);
        for (int v = 0; v < esperado.length; v++) {
            exigir(resultado.distanciaAte(v) == esperado[v]);
        }
    }

    private static void exigir(boolean condicao) {
        if (!condicao) throw new AssertionError("Resultado incorreto");
    }
}
