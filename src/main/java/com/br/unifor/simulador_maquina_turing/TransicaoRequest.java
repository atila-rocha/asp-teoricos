package com.br.unifor.simulador_maquina_turing;

import lombok.Getter;
import lombok.Setter;

/**
 * Transição recebida via JSON na requisição da simulação.
 * Os símbolos e a direção são recebidos como String para facilitar o uso pela página web.
 */
@Getter
@Setter
public class TransicaoRequest {
    private String estadoAtual;
    private String simboloLido;
    private String novoEstado;
    private String simboloEscrito;
    private String movimento; // R (direita), L (esquerda), S (parado)
}
