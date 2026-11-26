package com.br.unifor.simulador_maquina_turing.scanner.alfabetos;

import com.br.unifor.simulador_maquina_turing.scanner.enums.TokenType;
import com.br.unifor.simulador_maquina_turing.scanner.exceptions.ParseException;

import java.util.List;

public class Parser {
    private final List<Token> tokens;
    private int current = 0;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    public void parser() {
        statement();
        if (!isAtEnd()) {
            Token token = peek();
            throw new ParseException("Token inesperado após o fim da instrução: " + token);
        }
    }

    private Token peek() {
        return tokens.get(current);
    }

    private boolean isAtEnd() {
        return current >= tokens.size() || peek().getType() == TokenType.EOF;
    }

    // S -> ID = E
    private void statement() {
        consume(TokenType.ID, "Era esperado o identificador no início da atribuição.");
        consume(TokenType.ASSIGN, "Era esperado '=' após o identificador.");
        expression();
    }

    // E -> T ((+ | -) T)*
    private void expression() {
        term();
        while (match(TokenType.PLUS, TokenType.MINUS)) {
            term();
        }
    }

    // T -> F ((* | /) F)*
    private void term() {
        factor();
        while (match(TokenType.MULTIPLY, TokenType.DIVIDE)) {
            factor();
        }
    }

    private void factor() {
        if (match(TokenType.NUM)) {
            return;
        }

        if (match(TokenType.ID)) {
            return;
        }

        if (match(TokenType.LPAREN)) {
            Token open = previous();
            expression();
            consume(TokenType.RPAREN,
                    "Era esperado ')' para fechar o '(' da posição " + open.getPosition() + ".");
            return;
        }

        throw new ParseException("Era esperado número, identificador ou '(' na posição " + peek().getPosition());
    }

    private boolean match(TokenType... types) {
        for (TokenType type : types) {
            if (check(type)) {
                advance();
                return true;
            }
        }
        return false;
    }

    private Token advance() {
        if (!isAtEnd()) {
            current++;
        }
        return previous();
    }

    private boolean check(TokenType type) {
        if (isAtEnd()) {
            return type == TokenType.EOF;
        }
        return peek().getType() == type;
    }

    private Token previous() {
        return tokens.get(current - 1);
    }

    private Token consume(TokenType tokenType, String s) {
        if (check(tokenType)) {
            return advance();
        }
        throw new ParseException(s + " Encontrado " + peek());
    }
}