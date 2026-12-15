package acd.tp3.frete;

import java.math.BigDecimal;

public record RegraFrete(String prefixo, String zona, BigDecimal valorBase,
                         BigDecimal valorPorKg, int prazoDias) {
    public RegraFrete {
        if (prefixo == null || !prefixo.matches("[0-9]{1,8}")) {
            throw new IllegalArgumentException("O prefixo deve ter de 1 a 8 dígitos.");
        }
        if (zona == null || zona.isBlank()) {
            throw new IllegalArgumentException("A zona de entrega é obrigatória.");
        }
        if (valorBase == null || valorBase.signum() < 0 ||
                valorPorKg == null || valorPorKg.signum() < 0) {
            throw new IllegalArgumentException("Os valores da regra não podem ser negativos.");
        }
        if (prazoDias < 1) {
            throw new IllegalArgumentException("O prazo deve ser de pelo menos um dia.");
        }
        zona = zona.trim();
    }
}
