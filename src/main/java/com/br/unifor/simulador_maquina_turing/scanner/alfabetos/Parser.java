package com.br.unifor.simulador_maquina_turing.scanner.alfabetos;

import com.br.unifor.simulador_maquina_turing.scanner.enums.TokenType;
import com.br.unifor.simulador_maquina_turing.scanner.exceptions.ParseException;

import java.util.List;
import java.util.Stack;

public class Parser {
    private final List<Token> tokens;
    private int current=0;
    private final Stack<Token> parentheseStack = new Stack<>();


    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    public void parser(){
        statement();
        if(!isAtEnd()){
            Token token = peek();
            throw new ParseException("Token inesperado apos fim da instrução: "+ token);
        }

        if (!parentheseStack.isEmpty()){
            Token token = parentheseStack.peek();
            throw new ParseException("Parentese aberto sem fechamento na posição :" +token.getPosition());
        }

    }

    private Token peek() {
        return  tokens.get(current);
    }

    private boolean isAtEnd() {
        return peek().getType()==TokenType.EOF;
    }

    //S->ID = E
    private void statement() {
        consume(TokenType.ID, "Era esperado o identificador no inicio da atribuição.");
        consume(TokenType.ASSIGN, "Era esperado '=' apois identificador" );
        expression();
    }

    //T->F ((* |/) F)*
    private void term() {
        factor();
        while (match(TokenType.MULTIPLY,TokenType.DIVIDE)){
            factor();
        }
    }

    private boolean match(TokenType... types) {
        for (TokenType type: types){
            if (check(type)){
                advance();
                return true;
            }

        }
        return false;
    }

    private Token advance() {
        if (!isAtEnd()){
            current++;
        }
        return previous();
    }

    private boolean check(TokenType type) {
        if (isAtEnd()){
            return type == TokenType.EOF;
        }
        return peek().getType()==type;
    }

    private void factor() {

        if (match(TokenType.NUM)){
            return;
        }

        if(match(TokenType.ID)){
            return;
        }

        if (match(TokenType.LPAREN)){
            Token open = previous();
            parentheseStack.push(open);

            expression();

            consume(TokenType.RPAREN, "Era esperado ')' para fechar a expressão");
            parentheseStack.pop();
            return;
        }

        throw new ParseException("Era esperado numero, identificador ou '(' na posição "+peek().getPosition());
    }

    private Token previous() {
        return tokens.get(current-1);
    }

    //E->T((+|-) t)*
    private void expression() {
        term();
        while (match(TokenType.PLUS,TokenType.MINUS)){
            term();
        }

    }

    private Token consume(TokenType tokenType, String s) {
        if (check(tokenType)){
           return advance();
        }
        throw new ParseException(s + " Encontrado "+peek());
    }

}
