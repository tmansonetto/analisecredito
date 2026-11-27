package com.tmansonetto.analisecredito.service.strategy.impl;

import com.tmansonetto.analisecredito.constantes.MensagemConstante;
import com.tmansonetto.analisecredito.domain.Proposta;
import com.tmansonetto.analisecredito.exceptions.StrategyException;
import com.tmansonetto.analisecredito.service.strategy.CalculoPonto;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Random;

@Order(2)
@Component
public class PontuacaoScoreImpl implements CalculoPonto {

    @Override
    public int calcular(Proposta proposta) {
        int score = score();
        if (score <= 200) {
            throw new StrategyException(String.format(MensagemConstante.PONTUACAO_SERASA_BAIXA,proposta.getUsuario().getNome()));
        } else if (score <= 400) {
            return 150;
        } else if (score <= 600) {
            return 250;
        } else {
            return 300;
        }
    }

    private int score() {
        return new Random().nextInt(10, 1000);
    }
}
