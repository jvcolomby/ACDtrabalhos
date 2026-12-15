package acd.tp3.aplicacao;

import acd.tp3.frete.CalculadoraFrete;
import acd.tp3.frete.CotacaoFrete;
import acd.tp3.frete.LeitorRegras;
import acd.tp3.frete.TrieCep;
import java.io.IOException;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Scanner;

public class MenuFrete {
    private static final Path ARQUIVO_PADRAO = Path.of("dados", "regras-exemplo.csv");

    public static void main(String[] args) {
        if (args.length > 1) {
            System.err.println("Uso: java acd.tp3.aplicacao.MenuFrete [arquivo-de-regras.csv]");
            return;
        }
        Path arquivo = args.length == 1 ? Path.of(args[0]) : ARQUIVO_PADRAO;
        try {
            executar(arquivo, new Scanner(System.in), System.out);
        } catch (IOException erro) {
            System.err.println("Não foi possível ler as regras: " + erro.getMessage());
        }
    }

    public static void executar(Path arquivo, Scanner entrada, PrintStream saida) throws IOException {
        TrieCep trie = new TrieCep();
        LeitorRegras.ResultadoCarga carga = LeitorRegras.carregar(arquivo, trie);
        saida.println("\nSimulador de frete por CEP");
        saida.printf("Regras carregadas: %d (%d repetidas, %d linhas ignoradas).%n",
                carga.inseridas(), carga.repetidas(), carga.ignoradas());

        while (true) {
            saida.println("\n1 - Calcular frete");
            saida.println("2 - Mostrar a Trie de regras");
            saida.println("0 - Sair");
            saida.print("Escolha: ");
            if (!entrada.hasNextLine()) return;
            String opcao = entrada.nextLine().trim();
            if (opcao.equals("0")) return;
            if (opcao.equals("2")) {
                saida.println("Prefixos cadastrados na Trie:");
                saida.println("Cada ramo acrescenta um dígito ao prefixo.");
                saida.print(trie.visualizar());
                saida.println("\nRegras:");
                for (var regra : trie.regrasCadastradas()) {
                    saida.printf("%s: R$ %s + R$ %s/kg | %d dia%s%n",
                            regra.prefixo(), formatarValorRegra(regra.valorBase()),
                            formatarValorRegra(regra.valorPorKg()), regra.prazoDias(),
                            regra.prazoDias() == 1 ? "" : "s");
                }
                continue;
            }
            if (!opcao.equals("1")) {
                saida.println("Opção inválida.");
                continue;
            }

            saida.print("CEP: ");
            if (!entrada.hasNextLine()) return;
            String cep = entrada.nextLine();
            saida.print("Peso (kg): ");
            if (!entrada.hasNextLine()) return;
            String pesoTexto = entrada.nextLine().trim().replace(',', '.');
            try {
                BigDecimal pesoKg = new BigDecimal(pesoTexto);
                Optional<CotacaoFrete> resultado = CalculadoraFrete.cotar(trie, cep, pesoKg);
                if (resultado.isEmpty()) {
                    saida.println("Não há regra de entrega cadastrada para esse CEP.");
                    continue;
                }
                CotacaoFrete cotacao = resultado.get();
                saida.println("Regra aplicada: " + cotacao.regra().prefixo() +
                        " (" + cotacao.regra().zona() + ")");
                saida.println("Frete estimado: R$ " + cotacao.valorTotal().toPlainString().replace('.', ','));
                saida.println("Prazo estimado: " + cotacao.regra().prazoDias() + " dias");
            } catch (IllegalArgumentException erro) {
                saida.println("Entrada inválida: " + erro.getMessage());
            }
        }
    }

    private static String formatarMoeda(BigDecimal valor) {
        return valor.setScale(Math.max(2, valor.scale())).toPlainString().replace('.', ',');
    }

    private static String formatarValorRegra(BigDecimal valor) {
        return valor.stripTrailingZeros().scale() <= 0
                ? valor.toBigIntegerExact().toString() : formatarMoeda(valor);
    }
}
