package com.tmansonetto.analisecredito.service.strategy;

import com.tmansonetto.analisecredito.domain.Proposta;

public interface CalculoPonto {
    int calcular(Proposta proposta);
}
