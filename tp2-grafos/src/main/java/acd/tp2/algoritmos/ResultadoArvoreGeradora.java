package acd.tp2.algoritmos;

import acd.tp2.grafos.Edge;
import java.util.List;

public record ResultadoArvoreGeradora(List<Edge> arestas, double pesoTotal) {
    public ResultadoArvoreGeradora {
        arestas = List.copyOf(arestas);
    }
}
