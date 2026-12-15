package acd.tp3.frete;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

public class CalculadoraFrete {
    public static Optional<CotacaoFrete> cotar(TrieCep trie, String cep, BigDecimal pesoKg) {
        if (trie == null) throw new IllegalArgumentException("A Trie não pode ser nula.");
        if (pesoKg == null || pesoKg.signum() <= 0) {
            throw new IllegalArgumentException("O peso deve ser maior que zero.");
        }
        String digitos = TrieCep.normalizarCep(cep);
        return trie.buscarMaisEspecifica(digitos).map(regra -> {
            BigDecimal total = regra.valorBase()
                    .add(regra.valorPorKg().multiply(pesoKg))
                    .setScale(2, RoundingMode.HALF_UP);
            return new CotacaoFrete(digitos, pesoKg, regra, total);
        });
    }
}
