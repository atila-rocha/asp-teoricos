package com.br.unifor.simulador_maquina_turing;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

/**
 * Requisição da simulação: configuração completa da Máquina de Turing
 * (cadeia de entrada, estados e lista de transições).
 */
@Getter
@Setter
public class SimulacaoRequest {
    private String estadoInicial;
    private String estadoFinal;
    private String cadeia;
    private List<TransicaoRequest> transicoes;
}
