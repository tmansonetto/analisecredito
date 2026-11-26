package com.tmansonetto.analisecredito.listener;

import com.tmansonetto.analisecredito.domain.Proposta;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PropostaEmAnaliseListener {

    @RabbitListener (queues = "${rabbitmq.queue.proposta.pendente}")
    public void propostaEmAnaliseListener (Proposta proposta) {}


}
