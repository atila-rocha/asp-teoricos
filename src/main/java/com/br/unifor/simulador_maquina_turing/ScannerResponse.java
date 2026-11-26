package com.br.unifor.simulador_maquina_turing;

import java.util.List;

import com.br.unifor.simulador_maquina_turing.scanner.alfabetos.Token;

import lombok.Getter;
import lombok.Setter;

/**
 * Resposta do scanner/lexer: se a expressão é válida (lexer + parser),
 * a lista de tokens gerados pelo lexer e a mensagem de erro, quando houver.
 */
@Getter
@Setter
public class ScannerResponse {
    private boolean valida;
    private String mensagem;
    private List<Token> tokens;
}
