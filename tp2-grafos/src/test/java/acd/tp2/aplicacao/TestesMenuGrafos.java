package acd.tp2.aplicacao;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class TestesMenuGrafos {
    public static void main(String[] args) {
        StringBuilder comandos = new StringBuilder();
        for (int opcao = 1; opcao <= 9; opcao++) {
            comandos.append(opcao).append("\nL\n");
            comandos.append(opcao).append("\nM\n");
        }
        comandos.append("0\n");
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        MenuGrafos.executar(new Scanner(comandos.toString()),
                new PrintStream(buffer, true, StandardCharsets.UTF_8));
        String saida = buffer.toString(StandardCharsets.UTF_8);
        exigir(contar(saida, "Grafo de entrada:") == 18);
        exigir(contar(saida, "Tempo:") == 18);
        exigir(saida.contains("Peso total: 6.0"));
        exigir(saida.contains("Fluxo máximo de 0 até 3: 5.0"));
        exigir(saida.contains("Distâncias entre todos os pares:"));
        System.out.println("Menu de demonstração: OK");
    }

    private static int contar(String texto, String trecho) {
        return (texto.length() - texto.replace(trecho, "").length()) / trecho.length();
    }

    private static void exigir(boolean condicao) {
        if (!condicao) throw new AssertionError("Saída do menu incorreta");
    }
}
