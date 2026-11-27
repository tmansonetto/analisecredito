package com.tmansonetto.analisecredito.service;

import com.tmansonetto.analisecredito.domain.Proposta;
import com.tmansonetto.analisecredito.exceptions.StrategyException;
import com.tmansonetto.analisecredito.listener.PropostaEmAnaliseListener;
import com.tmansonetto.analisecredito.service.strategy.CalculoPonto;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class AnaliseCreditoService {
    @Autowired
    private List<CalculoPonto> calculoPontolist;

    @Autowired
    private NotificacaoRabbitMQService notificacaoRabbitMQService;

    @Value("${rabbitmq.propostaconcluida.exchange}")
    private String exchangePropostaComcluida;

    public AnaliseCreditoService(List<CalculoPonto> calculoPontolist) {
        this.calculoPontolist = calculoPontolist;
    }


    public void analisar(Proposta proposta) {
        try {
            int pontos = calculoPontolist.stream().mapToInt(impl -> impl.calcular(proposta)).sum();
            proposta.setAprovada(pontos > 350);
        }catch (StrategyException e) {
            proposta.setAprovada(false);
            proposta.setObservacao(e.getMessage());
        }
        notificacaoRabbitMQService.notificar(exchangePropostaComcluida, proposta);

    }
}
