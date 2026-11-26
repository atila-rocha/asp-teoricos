package com.br.unifor.simulador_maquina_turing.scanner.lexer;

import com.br.unifor.simulador_maquina_turing.nucleo.RegraToken;
import com.br.unifor.simulador_maquina_turing.nucleo.SimboloLido;
import com.br.unifor.simulador_maquina_turing.nucleo.Tokenizador;
import com.br.unifor.simulador_maquina_turing.scanner.alfabetos.Token;
import com.br.unifor.simulador_maquina_turing.scanner.enums.TokenType;

import java.util.List;

/**
 * Lexer da linguagem de atribuição aritmética.
 *
 * <p>O laço de leitura e o controle de posição vivem no núcleo
 * ({@link Tokenizador}); aqui ficam apenas as regras léxicas desta linguagem.
 * Trocar o alfabeto significa trocar a lista de regras, não reescrever o
 * scanner.</p>
 */
public class Lexer {

    private static final List<RegraToken> REGRAS = List.of(
            new RegraToken("ID",
                    Character::isLetter,
                    c -> Character.isLetterOrDigit(c) || c == '_'),
            new RegraToken("NUM",
                    Character::isDigit,
                    Character::isDigit),
            RegraToken.deUmCaractere("ASSIGN", c -> c == '='),
            RegraToken.deUmCaractere("PLUS", c -> c == '+'),
            RegraToken.deUmCaractere("MINUS", c -> c == '-'),
            RegraToken.deUmCaractere("MULTIPLY", c -> c == '*'),
            RegraToken.deUmCaractere("DIVIDE", c -> c == '/'),
            RegraToken.deUmCaractere("LPAREN", c -> c == '('),
            RegraToken.deUmCaractere("RPAREN", c -> c == ')')
    );

    private final Tokenizador tokenizador = new Tokenizador(REGRAS);

    public List<Token> tokenSize(String input) {
        return tokenizador.tokenizar(input).stream()
                .map(this::paraToken)
                .toList();
    }

    private Token paraToken(SimboloLido simbolo) {
        return new Token(
                TokenType.valueOf(simbolo.classe()),
                simbolo.lexema(),
                simbolo.posicao());
    }
}
