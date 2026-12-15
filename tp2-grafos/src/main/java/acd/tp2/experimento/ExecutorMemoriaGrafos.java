package acd.tp2.experimento;

import acd.tp2.grafos.IGraph;
import acd.tp2.grafos.LeitorGrafos;
import acd.tp2.grafos.Representacao;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ExecutorMemoriaGrafos {
    private static final Path ZIP = Path.of("dados/entradas/RandomGraphSamples.zip");
    private static final Path METADADOS = Path.of("dados/entradas/metadados.csv");
    private static final Path SAIDA = Path.of("dados/saidas/memoria_grafos.csv");
    private static final int REPETICOES = 10;
    private static volatile IGraph referencia;

    public static void main(String[] args) throws IOException {
        if (args.length != 0) throw new IllegalArgumentException("Uso: ExecutorMemoriaGrafos");
        List<String> linhas = new ArrayList<>();
        linhas.add("arquivo,vertices,arestas_distintas,densidade_nominal,densidade_real,representacao,repeticao,memoria_retida_bytes");
        try (BufferedReader leitor = Files.newBufferedReader(METADADOS, StandardCharsets.UTF_8)) {
            leitor.readLine();
            String linha;
            while ((linha = leitor.readLine()) != null) {
                String[] campos = linha.split(",", -1);
                if (campos.length != 6) throw new IOException("Metadado inválido: " + linha);
                for (Representacao representacao : Representacao.values()) {
                    for (int repeticao = 1; repeticao <= REPETICOES; repeticao++) {
                        long bytes = medir(campos[0], representacao, Integer.parseInt(campos[1]),
                                Integer.parseInt(campos[3]));
                        linhas.add(String.join(",", campos[0], campos[1], campos[3], campos[4], campos[5],
                                representacao.name(), String.valueOf(repeticao), String.valueOf(bytes)));
                    }
                    System.out.println(campos[0] + " / " + representacao + ": " + REPETICOES + " medições");
                }
            }
        }
        Files.createDirectories(SAIDA.toAbsolutePath().getParent());
        try (BufferedWriter escritor = Files.newBufferedWriter(SAIDA, StandardCharsets.UTF_8)) {
            for (String linha : linhas) {
                escritor.write(linha);
                escritor.newLine();
            }
        }
        System.out.println("Resultados salvos em " + SAIDA + " (" + (linhas.size() - 1) + " medições).");
    }

    private static long medir(String arquivo, Representacao representacao, int vertices, int arestas)
            throws IOException {
        referencia = null;
        coletarLixo();
        long antes = memoriaUsada();
        referencia = LeitorGrafos.lerZip(ZIP, arquivo, representacao);
        if (referencia.numVertices() != vertices || referencia.numEdges() != arestas) {
            throw new IllegalStateException("Grafo divergente em " + arquivo);
        }
        coletarLixo();
        long depois = memoriaUsada();
        long diferenca = depois - antes;
        if (diferenca <= 0) {
            throw new IllegalStateException("Medição de memória não positiva em " + arquivo
                    + " / " + representacao + ": " + diferenca);
        }
        return diferenca;
    }

    private static void coletarLixo() {
        System.gc();
        System.runFinalization();
        System.gc();
    }

    private static long memoriaUsada() {
        Runtime runtime = Runtime.getRuntime();
        return runtime.totalMemory() - runtime.freeMemory();
    }
}
