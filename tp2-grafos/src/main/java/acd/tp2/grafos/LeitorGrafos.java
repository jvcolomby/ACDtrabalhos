package acd.tp2.grafos;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.StringTokenizer;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class LeitorGrafos {
    public static IGraph lerZip(Path arquivo, String nomeEntrada, Representacao representacao)
            throws IOException {
        try (ZipFile zip = new ZipFile(arquivo.toFile())) {
            ZipEntry entrada = zip.getEntry(nomeEntrada);
            if (entrada == null) throw new IOException("Grafo não encontrado: " + nomeEntrada);
            try (BufferedReader leitor = new BufferedReader(
                    new InputStreamReader(zip.getInputStream(entrada), StandardCharsets.UTF_8))) {
                return ler(leitor, representacao);
            }
        }
    }

    private static IGraph ler(BufferedReader leitor, Representacao representacao) throws IOException {
        if (representacao == null) throw new IllegalArgumentException("Representação ausente");
        int vertices = -1;
        int arestasEsperadas = -1;
        int arestasLidas = 0;
        Map<Long, Arco> arcos = new LinkedHashMap<>();
        String linha;
        int numeroLinha = 0;
        while ((linha = leitor.readLine()) != null) {
            numeroLinha++;
            StringTokenizer campos = new StringTokenizer(linha);
            if (!campos.hasMoreTokens()) continue;
            String tipo = campos.nextToken();
            if (tipo.equals("c")) continue;
            try {
                if (tipo.equals("p")) {
                    if (vertices >= 0 || campos.countTokens() != 3 || !campos.nextToken().equals("sp")) {
                        throw new IOException("Cabeçalho inválido na linha " + numeroLinha);
                    }
                    vertices = Integer.parseInt(campos.nextToken());
                    arestasEsperadas = Integer.parseInt(campos.nextToken());
                    if (vertices < 0 || arestasEsperadas < 0) throw new IOException("Contagens negativas");
                } else if (tipo.equals("a")) {
                    if (vertices < 0 || campos.countTokens() != 3) {
                        throw new IOException("Aresta inválida na linha " + numeroLinha);
                    }
                    int origem = Integer.parseInt(campos.nextToken()) - 1;
                    int destino = Integer.parseInt(campos.nextToken()) - 1;
                    double peso = Double.parseDouble(campos.nextToken());
                    if (origem < 0 || origem >= vertices || destino < 0 || destino >= vertices
                            || !Double.isFinite(peso)) {
                        throw new IOException("Aresta fora dos limites na linha " + numeroLinha);
                    }
                    long chave = ((long) origem << 32) | (destino & 0xffffffffL);
                    Arco anterior = arcos.get(chave);
                    if (anterior == null || peso < anterior.peso()) {
                        arcos.put(chave, new Arco(origem, destino, peso));
                    }
                    arestasLidas++;
                } else {
                    throw new IOException("Registro desconhecido na linha " + numeroLinha);
                }
            } catch (IllegalArgumentException erro) {
                throw new IOException("Valor inválido na linha " + numeroLinha, erro);
            }
        }
        if (vertices < 0) throw new IOException("Cabeçalho do grafo ausente");
        if (arestasLidas != arestasEsperadas) {
            throw new IOException("Arestas lidas: " + arestasLidas + "; esperadas: " + arestasEsperadas);
        }
        IGraph grafo = representacao == Representacao.LISTA
                ? new AdjListGraph(vertices, GraphType.DIRECTED)
                : new AdjMatrixGraph(vertices, GraphType.DIRECTED);
        for (Arco arco : arcos.values()) grafo.addEdge(arco.origem(), arco.destino(), arco.peso());
        return grafo;
    }

    private record Arco(int origem, int destino, double peso) {}
}
