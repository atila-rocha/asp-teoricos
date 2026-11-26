package com.br.unifor.simulador_maquina_turing;

import lombok.Getter;
import lombok.Setter;

/**
 * Requisição do scanner/lexer: a expressão de atribuição a ser analisada.
 */
@Getter
@Setter
public class ScannerRequest {
    private String entrada;
}
