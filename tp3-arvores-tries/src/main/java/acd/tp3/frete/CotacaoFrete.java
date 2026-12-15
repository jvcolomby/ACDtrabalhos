package acd.tp3.frete;

import java.math.BigDecimal;

public record CotacaoFrete(String cep, BigDecimal pesoKg, RegraFrete regra,
                           BigDecimal valorTotal) {}
