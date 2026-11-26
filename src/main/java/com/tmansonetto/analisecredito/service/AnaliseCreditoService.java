package com.tmansonetto.analisecredito.service;

import com.tmansonetto.analisecredito.domain.Proposta;
import com.tmansonetto.analisecredito.service.strategy.CalculoPonto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class AnaliseCreditoService {
    @Autowired
    private List<CalculoPonto> calculoPontolist;

    public AnaliseCreditoService(List<CalculoPonto> calculoPontolist) {
        this.calculoPontolist = calculoPontolist;
    }

    public void analisar(Proposta proposta){
        int pontuacao = calculoPontolist.stream().mapToInt(impl -> impl.calcular(proposta)).sum();
    }
}
