package acd.tp3.frete;

import java.math.BigDecimal;

public class TestesTrieCep {
    public static void main(String[] args) {
        TrieCep trie = new TrieCep();
        conferir(trie.inserir(regra("9", "Geral", "18.00", "4.00", 7)), "Regra 9 não inserida");
        conferir(trie.inserir(regra("96", "Intermediária", "12.00", "3.00", 4)), "Regra 96 não inserida");
        conferir(trie.inserir(regra("960", "Local", "8.00", "2.50", 2)), "Regra 960 não inserida");
        conferir(trie.inserir(regra("01", "Outra", "20.00", "4.00", 5)), "Regra 01 não inserida");
        conferir(!trie.inserir(regra("96", "Duplicada", "99.00", "9.00", 9)), "Duplicata aceita");
        conferir(trie.quantidadeRegras() == 4, "Contagem de regras incorreta");
        conferir(prefixo(trie, "96012345").equals("960"), "Não escolheu a regra mais específica");
        conferir(prefixo(trie, "96012-345").equals("960"), "CEP com hífen não funcionou");
        conferir(prefixo(trie, "96300000").equals("96"), "Não aplicou a regra intermediária");
        conferir(prefixo(trie, "98123456").equals("9"), "Não aplicou a regra geral");
        conferir(prefixo(trie, "01012345").equals("01"), "Perdeu o zero inicial");
        conferir(trie.buscarMaisEspecifica("80000000").isEmpty(), "Encontrou regra inexistente");
        rejeitar(() -> trie.buscarMaisEspecifica("96012"));
        rejeitar(() -> trie.buscarMaisEspecifica("96012A45"));
        rejeitar(() -> regra("96A", "Inválida", "1.00", "1.00", 1));
        System.out.println("Testes da Trie de CEP: OK");
    }

    private static RegraFrete regra(String prefixo, String zona, String base, String porKg, int prazo) {
        return new RegraFrete(prefixo, zona, new BigDecimal(base), new BigDecimal(porKg), prazo);
    }

    private static String prefixo(TrieCep trie, String cep) {
        return trie.buscarMaisEspecifica(cep).orElseThrow().prefixo();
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
