package com.br.unifor.simulador_maquina_turing.scanner.alfabetos;

import com.br.unifor.simulador_maquina_turing.nucleo.Simbolo;
import com.br.unifor.simulador_maquina_turing.scanner.enums.TokenType;

/**
 * Token do scanner. Implementa {@link Simbolo}, o contrato genérico do núcleo,
 * para que o restante do sistema (e os demais modelos) possa consumir a entrada
 * sem depender de {@link TokenType}.
 */
public class Token implements Simbolo {
    private final TokenType type;
    private final String lexeme;
    private final int position;

    public Token(TokenType type, String lexeme, int position) {
        this.type = type;
        this.lexeme = lexeme;
        this.position = position;
    }

    public TokenType getType() {
        return type;
    }

    public String getLexeme() {
        return lexeme;
    }

    public int getPosition() {
        return position;
    }

    @Override
    public String lexema() {
        return lexeme;
    }

    @Override
    public int posicao() {
        return position;
    }

    @Override
    public String classe() {
        return type.name();
    }

    @Override
    public String toString() {
        return "Token{" +
                "type=" + type +
                ", lexeme='" + lexeme + '\'' +
                ", position=" + position +
                '}';
    }
}
