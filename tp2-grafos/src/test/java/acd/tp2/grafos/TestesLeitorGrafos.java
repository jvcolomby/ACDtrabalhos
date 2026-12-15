package acd.tp2.grafos;

import java.io.IOException;
import java.nio.file.Path;

public class TestesLeitorGrafos {
    public static void main(String[] args) throws IOException {
        Path arquivo = Path.of("dados/entradas/RandomGraphSamples.zip");
        comparar(
                LeitorGrafos.lerZip(arquivo, "sample100-1980.gr", Representacao.LISTA),
                LeitorGrafos.lerZip(arquivo, "sample100-1980.gr", Representacao.MATRIZ),
                100, 1773);
        comparar(
                LeitorGrafos.lerZip(arquivo, "sample500-249500.gr", Representacao.LISTA),
                LeitorGrafos.lerZip(arquivo, "sample500-249500.gr", Representacao.MATRIZ),
                500, 157800);
        System.out.println("Leitura dos grafos: OK");
    }

    private static void comparar(IGraph lista, IGraph matriz, int vertices, int arestas) {
        if (lista.numVertices() != vertices || matriz.numVertices() != vertices
                || lista.numEdges() != arestas || matriz.numEdges() != arestas) {
            throw new AssertionError("Contagem incorreta");
        }
        if (lista.type() != GraphType.DIRECTED || matriz.type() != GraphType.DIRECTED) {
            throw new AssertionError("Tipo incorreto");
        }
        for (Edge arco : lista.edges()) {
            Edge correspondente = matriz.getEdge(arco.getU().getId(), arco.getV().getId());
            if (correspondente == null || correspondente.getWeight() != arco.getWeight()) {
                throw new AssertionError("Representações diferentes");
            }
        }
        if (vertices == 100 && lista.getEdge(63, 72).getWeight() != 66.0) {
            throw new AssertionError("Identificação dos vértices incorreta");
        }
    }
}
