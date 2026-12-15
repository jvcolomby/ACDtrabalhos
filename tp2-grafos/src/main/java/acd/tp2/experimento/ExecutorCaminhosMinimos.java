package acd.tp2.experimento;

import acd.tp2.algoritmos.BellmanFord;
import acd.tp2.algoritmos.Dijkstra;
import acd.tp2.algoritmos.ResultadoCaminhos;
import acd.tp2.grafos.IGraph;
import acd.tp2.grafos.LeitorGrafos;
import acd.tp2.grafos.Representacao;
import com.sun.management.ThreadMXBean;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Mede Dijkstra e Bellman-Ford para todos os grafos fornecidos, nas representações
 * por lista de adjacência e por matriz. Execute a partir da raiz do projeto.
 */
public class ExecutorCaminhosMinimos {
    private static final Path ZIP = Path.of("dados/entradas/RandomGraphSamples.zip");
    private static final Path METADADOS = Path.of("dados/entradas/metadados.csv");
    private static final Path SAIDA_PADRAO = Path.of("dados/saidas/caminhos_minimos.csv");
    private static final int REPETICOES_PADRAO = 10;
    private static final int AQUECIMENTOS = 3;
    private static final int ORIGEM = 0;

    public static void main(String[] args) throws IOException {
        int repeticoes = lerRepeticoes(args);
        Path saida = args.length == 2 ? Path.of(args[1]) : SAIDA_PADRAO;
        if (args.length > 2) {
            throw new IllegalArgumentException("Uso: ExecutorCaminhosMinimos [repeticoes] [arquivoCsv]");
        }

        Path diretorioSaida = saida.toAbsolutePath().getParent();
        if (diretorioSaida != null) Files.createDirectories(diretorioSaida);
        List<Amostra> amostras = lerMetadados(METADADOS);
        ThreadMXBean memoria = medidorMemoria();

        try (BufferedWriter escritor = Files.newBufferedWriter(saida, StandardCharsets.UTF_8)) {
            escritor.write("arquivo,vertices,arestas_distintas,densidade_nominal,densidade_real,"
                    + "representacao,algoritmo,repeticao,origem,tempo_ns,memoria_bytes\n");
            for (Amostra amostra : amostras) {
                executar(amostra, repeticoes, memoria, escritor);
            }
        }
        System.out.println("Resultados salvos em " + saida + " (" + repeticoes + " repetições por combinação).");
    }

    private static int lerRepeticoes(String[] args) {
        if (args.length == 0) return REPETICOES_PADRAO;
        try {
            int repeticoes = Integer.parseInt(args[0]);
            if (repeticoes < REPETICOES_PADRAO) {
                throw new IllegalArgumentException("São necessárias ao menos " + REPETICOES_PADRAO + " repetições");
            }
            return repeticoes;
        } catch (NumberFormatException erro) {
            throw new IllegalArgumentException("Número de repetições inválido: " + args[0], erro);
        }
    }

    private static ThreadMXBean medidorMemoria() {
        if (!(ManagementFactory.getThreadMXBean() instanceof ThreadMXBean bean)
                || !bean.isThreadAllocatedMemorySupported()) {
            throw new IllegalStateException("A JVM não suporta medir bytes alocados por thread");
        }
        if (!bean.isThreadAllocatedMemoryEnabled()) bean.setThreadAllocatedMemoryEnabled(true);
        return bean;
    }

    private static void executar(Amostra amostra, int repeticoes, ThreadMXBean memoria,
            BufferedWriter escritor) throws IOException {
        IGraph lista = LeitorGrafos.lerZip(ZIP, amostra.arquivo(), Representacao.LISTA);
        IGraph matriz = LeitorGrafos.lerZip(ZIP, amostra.arquivo(), Representacao.MATRIZ);
        if (lista.numVertices() != matriz.numVertices() || lista.numEdges() != matriz.numEdges()
                || lista.numVertices() != amostra.vertices()) {
            throw new IllegalStateException("Representações divergentes: " + amostra.arquivo());
        }
        ResultadoCaminhos referencia = Dijkstra.calcular(lista, ORIGEM);
        conferirResultado(referencia, BellmanFord.calcular(lista, ORIGEM), amostra.arquivo());
        conferirResultado(referencia, Dijkstra.calcular(matriz, ORIGEM), amostra.arquivo());
        conferirResultado(referencia, BellmanFord.calcular(matriz, ORIGEM), amostra.arquivo());
        medir(amostra, lista, Representacao.LISTA, "Dijkstra", Dijkstra::calcular, referencia, repeticoes, memoria, escritor);
        medir(amostra, lista, Representacao.LISTA, "BellmanFord", BellmanFord::calcular, referencia, repeticoes, memoria, escritor);
        medir(amostra, matriz, Representacao.MATRIZ, "Dijkstra", Dijkstra::calcular, referencia, repeticoes, memoria, escritor);
        medir(amostra, matriz, Representacao.MATRIZ, "BellmanFord", BellmanFord::calcular, referencia, repeticoes, memoria, escritor);
    }

    private static void medir(Amostra amostra, IGraph grafo, Representacao representacao,
            String algoritmo, Calculador calculador, ResultadoCaminhos referencia, int repeticoes,
            ThreadMXBean memoria, BufferedWriter escritor) throws IOException {
        for (int i = 0; i < AQUECIMENTOS; i++) calculador.calcular(grafo, ORIGEM);
        long threadId = Thread.currentThread().threadId();
        for (int repeticao = 1; repeticao <= repeticoes; repeticao++) {
            long memoriaInicial = memoria.getThreadAllocatedBytes(threadId);
            long inicio = System.nanoTime();
            ResultadoCaminhos resultado = calculador.calcular(grafo, ORIGEM);
            long tempoNs = System.nanoTime() - inicio;
            long memoriaBytes = memoria.getThreadAllocatedBytes(threadId) - memoriaInicial;
            conferirResultado(referencia, resultado, amostra.arquivo() + " / " + representacao + " / " + algoritmo);
            escritor.write(String.join(",",
                    amostra.arquivo(),
                    String.valueOf(amostra.vertices()),
                    String.valueOf(grafo.numEdges()),
                    amostra.densidadeNominal(),
                    amostra.densidadeReal(),
                    representacao.name(),
                    algoritmo,
                    String.valueOf(repeticao),
                    String.valueOf(ORIGEM),
                    String.valueOf(tempoNs),
                    String.valueOf(memoriaBytes)));
            escritor.newLine();
        }
    }

    private static void conferirResultado(ResultadoCaminhos referencia, ResultadoCaminhos resultado, String contexto) {
        double[] esperado = referencia.distancias();
        double[] obtido = resultado.distancias();
        if (esperado.length != obtido.length) {
            throw new IllegalStateException("Número de distâncias divergente em " + contexto);
        }
        for (int v = 0; v < esperado.length; v++) {
            if (Double.compare(esperado[v], obtido[v]) != 0) {
                throw new IllegalStateException("Distância divergente em " + contexto + ", vértice " + v
                        + ": " + esperado[v] + " != " + obtido[v]);
            }
        }
    }

    private static List<Amostra> lerMetadados(Path arquivo) throws IOException {
        List<Amostra> amostras = new ArrayList<>();
        try (BufferedReader leitor = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            leitor.readLine();
            String linha;
            while ((linha = leitor.readLine()) != null) {
                String[] campos = linha.split(",", -1);
                if (campos.length != 6) throw new IOException("Metadado inválido: " + linha);
                amostras.add(new Amostra(campos[0], Integer.parseInt(campos[1]), campos[4], campos[5]));
            }
        }
        if (amostras.isEmpty()) throw new IOException("Nenhuma amostra encontrada em " + arquivo);
        return amostras;
    }

    @FunctionalInterface
    private interface Calculador {
        ResultadoCaminhos calcular(IGraph grafo, int origem);
    }

    private record Amostra(String arquivo, int vertices, String densidadeNominal, String densidadeReal) {}
}
