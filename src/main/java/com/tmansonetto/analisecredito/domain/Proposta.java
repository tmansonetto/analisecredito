package com.tmansonetto.analisecredito.domain;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Proposta {
    private long id;
    private Double valorSolicitado;
    private int prazoPagamento;
    private boolean aprovada;
    private boolean integrada;
    private String observacao;
    private Usuario usuario;
}
