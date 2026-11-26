package com.tmansonetto.analisecredito.listener;

import com.tmansonetto.analisecredito.domain.Proposta;
import com.tmansonetto.analisecredito.service.AnaliseCreditoService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PropostaEmAnaliseListener {

    private final AnaliseCreditoService analiseCreditoService;

    public PropostaEmAnaliseListener(AnaliseCreditoService analiseCreditoService) {
        this.analiseCreditoService = analiseCreditoService;
    }

    @RabbitListener(queues = "${rabbitmq.queue.proposta.pendente}")
    public void propostaEmAnaliseListener(Proposta proposta) {
        analiseCreditoService.analisar(proposta);
    }

}
