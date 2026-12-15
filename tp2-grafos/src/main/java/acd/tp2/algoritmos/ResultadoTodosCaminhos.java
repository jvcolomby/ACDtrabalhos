package acd.tp2.algoritmos;

import java.util.ArrayList;
import java.util.List;

public class ResultadoTodosCaminhos {
    private final double[][] distancias;
    private final int[][] proximo;

    public ResultadoTodosCaminhos(double[][] distancias, int[][] proximo) {
        this.distancias = copiar(distancias);
        this.proximo = new int[proximo.length][];
        for (int i = 0; i < proximo.length; i++) this.proximo[i] = proximo[i].clone();
    }

    public double distancia(int origem, int destino) {
        validar(origem, destino);
        return distancias[origem][destino];
    }

    public double[][] distancias() { return copiar(distancias); }

    public List<Integer> caminho(int origem, int destino) {
        validar(origem, destino);
        if (proximo[origem][destino] == -1) return List.of();
        List<Integer> caminho = new ArrayList<>();
        int atual = origem;
        caminho.add(atual);
        while (atual != destino) {
            atual = proximo[atual][destino];
            caminho.add(atual);
        }
        return List.copyOf(caminho);
    }

    private void validar(int origem, int destino) {
        if (origem < 0 || origem >= distancias.length
                || destino < 0 || destino >= distancias.length) {
            throw new IndexOutOfBoundsException("Vértice inválido");
        }
    }

    private static double[][] copiar(double[][] matriz) {
        double[][] copia = new double[matriz.length][];
        for (int i = 0; i < matriz.length; i++) copia[i] = matriz[i].clone();
        return copia;
    }
}
