package acd.tp3.aplicacao;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

public class TestesMenuFrete {
    public static void main(String[] args) throws Exception {
        Path arquivo = Files.createTempFile("tp3-menu-", ".csv");
        try {
            Files.writeString(arquivo,
                    "prefixo,zona,valor_base,valor_por_kg,prazo_dias\n" +
                    "9,Geral,18.00,4.00,7\n" +
                    "96,Intermediária,12.00,3.00,4\n" +
                    "960,Local,8.00,2.50,2\n", StandardCharsets.UTF_8);
            String comandos = "2\n1\n96012345\n2\n1\n96300000\n2\n1\n98123456\n2\n1\n80000000\n2\n1\nCEP\n2\n0\n";
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            MenuFrete.executar(arquivo, new Scanner(comandos),
                    new PrintStream(buffer, true, StandardCharsets.UTF_8));
            String saida = buffer.toString(StandardCharsets.UTF_8);
            conferir(saida.contains("Regra aplicada: 960 (Local)"), "Regra específica não apareceu");
            conferir(saida.contains("Prefixos cadastrados na Trie:") &&
                    saida.contains("└── 0  [regra para 960]"), "Estrutura da Trie não apareceu");
            conferir(saida.contains("9: R$ 18 + R$ 4/kg | 7 dias") &&
                    saida.contains("960: R$ 8 + R$ 2,50/kg | 2 dias"),
                    "Descrição das regras não apareceu");
            conferir(!saida.contains("Percurso da busca na Trie:"),
                    "A cotação não deveria mostrar o percurso da Trie");
            conferir(saida.contains("Frete estimado: R$ 13,00"), "Valor da regra específica não apareceu");
            conferir(saida.contains("Prazo estimado: 2 dias"), "Prazo não apareceu");
            conferir(saida.contains("Regra aplicada: 96 (Intermediária)"), "Regra geral não apareceu");
            conferir(saida.contains("Regra aplicada: 9 (Geral)"), "Regra 9 não apareceu");
            conferir(saida.contains("Frete estimado: R$ 26,00"), "Total da regra 9 não apareceu");
            conferir(saida.contains("Não há regra de entrega cadastrada"), "Ausência de regra não apareceu");
            conferir(saida.contains("Entrada inválida:"), "CEP inválido não foi informado");
            System.out.println("Testes do menu de frete: OK");
        } finally {
            Files.deleteIfExists(arquivo);
        }
    }

    private static void conferir(boolean condicao, String mensagem) {
        if (!condicao) throw new AssertionError(mensagem);
    }
}
