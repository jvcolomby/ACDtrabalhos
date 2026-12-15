package acd.tp2.algoritmos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ResultadoCaminhos {
    private final int origem;
    private final double[] distancias;
    private final int[] predecessores;

    public ResultadoCaminhos(int origem, double[] distancias, int[] predecessores) {
        if (distancias == null || predecessores == null || distancias.length != predecessores.length
                || origem < 0 || origem >= distancias.length) {
            throw new IllegalArgumentException("Resultado inválido");
        }
        this.origem = origem;
        this.distancias = distancias.clone();
        this.predecessores = predecessores.clone();
    }

    public int origem() { return origem; }
    public double[] distancias() { return distancias.clone(); }
    public int[] predecessores() { return predecessores.clone(); }

    public double distanciaAte(int destino) {
        validarDestino(destino);
        return distancias[destino];
    }

    public List<Integer> caminhoAte(int destino) {
        validarDestino(destino);
        if (Double.isInfinite(distancias[destino])) return List.of();
        List<Integer> caminho = new ArrayList<>();
        for (int atual = destino; atual != -1; atual = predecessores[atual]) {
            caminho.add(atual);
        }
        Collections.reverse(caminho);
        return List.copyOf(caminho);
    }

    private void validarDestino(int destino) {
        if (destino < 0 || destino >= distancias.length) {
            throw new IndexOutOfBoundsException("Vértice inválido: " + destino);
        }
    }
}
