package com.br.unifor.simulador_maquina_turing;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SimulacaoResponse {
    private boolean aceita;
    private String estadoFinal;
    private String fitaFinal;
    private String mensagem;
    private List<Passo> passos;
}