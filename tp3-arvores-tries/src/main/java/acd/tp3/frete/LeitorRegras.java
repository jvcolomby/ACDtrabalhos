package acd.tp3.frete;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class LeitorRegras {
    public record ResultadoCarga(int inseridas, int repetidas, int ignoradas) {}

    public static ResultadoCarga carregar(Path arquivo, TrieCep trie) throws IOException {
        int inseridas = 0;
        int repetidas = 0;
        int ignoradas = 0;
        try (BufferedReader leitor = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            String linha;
            int numeroLinha = 0;
            while ((linha = leitor.readLine()) != null) {
                numeroLinha++;
                if (numeroLinha == 1 && linha.trim().equalsIgnoreCase(
                        "prefixo,zona,valor_base,valor_por_kg,prazo_dias")) continue;
                if (linha.isBlank()) {
                    ignoradas++;
                    continue;
                }
                String[] partes = linha.split(",", -1);
                if (partes.length != 5) {
                    ignoradas++;
                    continue;
                }
                try {
                    RegraFrete regra = new RegraFrete(partes[0].trim(), partes[1].trim(),
                            new BigDecimal(partes[2].trim()), new BigDecimal(partes[3].trim()),
                            Integer.parseInt(partes[4].trim()));
                    if (trie.inserir(regra)) inseridas++;
                    else repetidas++;
                } catch (IllegalArgumentException erro) {
                    ignoradas++;
                }
            }
        }
        return new ResultadoCarga(inseridas, repetidas, ignoradas);
    }
}
