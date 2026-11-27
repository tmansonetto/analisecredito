package com.tmansonetto.analisecredito.service.strategy.impl;

import com.tmansonetto.analisecredito.constantes.MensagemConstante;
import com.tmansonetto.analisecredito.domain.Proposta;
import com.tmansonetto.analisecredito.exceptions.StrategyException;
import com.tmansonetto.analisecredito.service.strategy.CalculoPonto;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Random;

@Order(1)
@Component
public class NomeNegativadoImpl implements CalculoPonto {

    @Override
    public int calcular (Proposta proposta) {
        if (nomeNegativado()){
            throw new StrategyException(String.format(MensagemConstante.CLIENTE_NEGATIVADO, proposta.getUsuario().getNome()));
        }
        return 100;
    }

    private boolean nomeNegativado () {
        return new Random().nextBoolean();
    }
}
