package com.br.unifor.simulador_maquina_turing;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

/**
 * Resposta da simulação: se a cadeia foi aceita, o estado final,
 * a fita final e todos os passos executados.
 */
@Getter
@Setter
public class SimulacaoResponse {
    private boolean aceita;
    private String estadoFinal;
    private String fitaFinal;
    private List<Passo> passos;
}
