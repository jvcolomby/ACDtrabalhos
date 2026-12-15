package acd.tp3.frete;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TrieCep {
    public record PassoBusca(String prefixo, boolean existe, Optional<RegraFrete> regra) {}

    private static class No {
        private final No[] filhos = new No[10];
        private RegraFrete regra;
    }

    private final No raiz = new No();
    private int quantidadeRegras;

    public boolean inserir(RegraFrete regra) {
        if (regra == null) throw new IllegalArgumentException("A regra não pode ser nula.");
        No atual = raiz;
        for (int i = 0; i < regra.prefixo().length(); i++) {
            int indice = regra.prefixo().charAt(i) - '0';
            if (atual.filhos[indice] == null) atual.filhos[indice] = new No();
            atual = atual.filhos[indice];
        }
        if (atual.regra != null) return false;
        atual.regra = regra;
        quantidadeRegras++;
        return true;
    }

    public Optional<RegraFrete> buscarMaisEspecifica(String cep) {
        RegraFrete melhorRegra = null;
        for (PassoBusca passo : rastrearBusca(cep)) {
            if (passo.regra().isPresent()) melhorRegra = passo.regra().get();
        }
        return Optional.ofNullable(melhorRegra);
    }

    public List<PassoBusca> rastrearBusca(String cep) {
        String digitos = normalizarCep(cep);
        List<PassoBusca> passos = new ArrayList<>();
        No atual = raiz;
        for (int i = 0; i < digitos.length(); i++) {
            String prefixo = digitos.substring(0, i + 1);
            atual = atual.filhos[digitos.charAt(i) - '0'];
            if (atual == null) {
                passos.add(new PassoBusca(prefixo, false, Optional.empty()));
                break;
            }
            passos.add(new PassoBusca(prefixo, true, Optional.ofNullable(atual.regra)));
        }
        return passos;
    }

    public String visualizar() {
        StringBuilder desenho = new StringBuilder("raiz\n");
        desenhar(raiz, "", "", desenho);
        return desenho.toString();
    }

    public List<RegraFrete> regrasCadastradas() {
        List<RegraFrete> regras = new ArrayList<>();
        coletarRegras(raiz, regras);
        return List.copyOf(regras);
    }

    private void coletarRegras(No no, List<RegraFrete> regras) {
        if (no.regra != null) regras.add(no.regra);
        for (No filho : no.filhos) {
            if (filho != null) coletarRegras(filho, regras);
        }
    }

    private void desenhar(No no, String prefixo, String recuo, StringBuilder desenho) {
        int ultimoFilho = -1;
        for (int digito = 0; digito < 10; digito++) {
            if (no.filhos[digito] != null) ultimoFilho = digito;
        }
        for (int digito = 0; digito < 10; digito++) {
            No filho = no.filhos[digito];
            if (filho == null) continue;
            String proximo = prefixo + digito;
            boolean ultimo = digito == ultimoFilho;
            desenho.append(recuo).append(ultimo ? "└── " : "├── ").append(digito);
            if (filho.regra != null) {
                desenho.append("  [regra para ").append(proximo).append(']');
            }
            desenho.append('\n');
            desenhar(filho, proximo, recuo + (ultimo ? "    " : "│   "), desenho);
        }
    }

    public int quantidadeRegras() {
        return quantidadeRegras;
    }

    public static String normalizarCep(String cep) {
        if (cep == null || !cep.trim().matches("[0-9]{5}-?[0-9]{3}")) {
            throw new IllegalArgumentException("Informe um CEP com 8 dígitos, com ou sem hífen.");
        }
        return cep.trim().replace("-", "");
    }
}
