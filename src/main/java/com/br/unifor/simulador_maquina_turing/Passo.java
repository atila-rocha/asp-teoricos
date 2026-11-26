package com.br.unifor.simulador_maquina_turing;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/**
 * Representa um passo da simulação da Máquina de Turing,
 * usado para expor o resultado via REST.
 */
@Getter
@Setter
@AllArgsConstructor
public class Passo {
    private int passo;
    private String estadoAtual;
    private char simboloLido;
    private String fita;
    private int cabecote;
    private Transicao transicao;
}
