package com.br.unifor.simulador_maquina_turing.nucleo;

import java.util.function.IntPredicate;

/**
 * Regra de reconhecimento de um símbolo dentro de {@link Tokenizador}.
 *
 * <p>Uma regra descreve "com que caractere o símbolo começa" e "quais caracteres
 * podem continuá-lo" (leitura gulosa, como no lexer). Regras de um caractere só
 * usam {@link #deUmCaractere(String, IntPredicate)}.</p>
 */
public final class RegraToken {

    private final String classe;
    private final IntPredicate inicio;
    private final IntPredicate continuacao;

    public RegraToken(String classe, IntPredicate inicio, IntPredicate continuacao) {
        this.classe = classe;
        this.inicio = inicio;
        this.continuacao = continuacao;
    }

    public static RegraToken deUmCaractere(String classe, IntPredicate pertence) {
        return new RegraToken(classe, pertence, c -> false);
    }

    public String classe() {
        return classe;
    }

    public boolean iniciaCom(char c) {
        return inicio.test(c);
    }

    public boolean continuaCom(char c) {
        return continuacao.test(c);
    }
}
