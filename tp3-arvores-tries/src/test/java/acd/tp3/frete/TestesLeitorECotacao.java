package acd.tp3.frete;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class TestesLeitorECotacao {
    public static void main(String[] args) throws Exception {
        Path arquivo = Files.createTempFile("tp3-regras-", ".csv");
        try {
            Files.writeString(arquivo,
                    "prefixo,zona,valor_base,valor_por_kg,prazo_dias\n" +
                    "9,Geral,18.00,4.00,7\n" +
                    "96,Intermediária,12.00,3.00,4\n" +
                    "960,Local,8.00,2.50,2\n" +
                    "96,Duplicada,99.00,9.00,9\n" +
                    "\n" +
                    "abc,Inválida,1.00,1.00,1\n" +
                    "linha incompleta\n", StandardCharsets.UTF_8);
            TrieCep trie = new TrieCep();
            LeitorRegras.ResultadoCarga carga = LeitorRegras.carregar(arquivo, trie);
            conferir(carga.inseridas() == 3, "Quantidade inserida incorreta");
            conferir(carga.repetidas() == 1, "Duplicata não contabilizada");
            conferir(carga.ignoradas() == 3, "Linhas inválidas não contabilizadas");

            CotacaoFrete cotacao = CalculadoraFrete.cotar(trie, "96012345",
                    new BigDecimal("2.25")).orElseThrow();
            conferir(cotacao.regra().prefixo().equals("960"), "Regra errada na cotação");
            conferir(cotacao.valorTotal().compareTo(new BigDecimal("13.63")) == 0,
                    "Valor calculado ou arredondamento incorreto");
            conferir(trie.buscarMaisEspecifica("96300000").orElseThrow().zona().equals("Intermediária"),
                    "A regra duplicada substituiu a primeira");
            conferir(CalculadoraFrete.cotar(trie, "80000000", BigDecimal.ONE).isEmpty(),
                    "CEP sem regra deveria ficar sem cotação");
            rejeitar(() -> CalculadoraFrete.cotar(trie, "96012345", BigDecimal.ZERO));
            rejeitar(() -> CalculadoraFrete.cotar(trie, "96012345", new BigDecimal("-1")));
            System.out.println("Testes da leitura e da cotação: OK");
        } finally {
            Files.deleteIfExists(arquivo);
        }
    }

    private static void conferir(boolean condicao, String mensagem) {
        if (!condicao) throw new AssertionError(mensagem);
    }

    private static void rejeitar(Runnable acao) {
        try {
            acao.run();
            throw new AssertionError("Entrada inválida deveria ser rejeitada");
        } catch (IllegalArgumentException esperado) {
        }
    }
}
