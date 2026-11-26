package com.br.unifor.simulador_maquina_turing.nucleo;

/**
 * Cursor sobre a cadeia de entrada.
 *
 * <p>Foi extraído do laço que existia dentro de {@code Lexer}: controlar índice,
 * espiar o caractere atual e avançar é a parte comum a qualquer leitura de
 * fita/cadeia. Cada módulo pode montar seu próprio tokenizador em cima deste
 * cursor sem reimplementar controle de posição.</p>
 */
public final class LeitorCaracteres {

    private final String entrada;
    private int posicao;

    public LeitorCaracteres(String entrada) {
        this.entrada = entrada == null ? "" : entrada;
    }

    public boolean temMais() {
        return posicao < entrada.length();
    }

    public char atual() {
        if (!temMais()) {
            throw new EntradaInvalidaException("Fim inesperado da entrada na posição " + posicao);
        }
        return entrada.charAt(posicao);
    }

    /** Devolve o caractere atual e avança o cursor. */
    public char avancar() {
        char atual = atual();
        posicao++;
        return atual;
    }

    public int posicao() {
        return posicao;
    }

    public int comprimento() {
        return entrada.length();
    }

    /** Pula espaços em branco, se houver. */
    public void ignorarEspacos() {
        while (temMais() && Character.isWhitespace(atual())) {
            posicao++;
        }
    }
}
