package com.br.unifor.simulador_maquina_turing.nucleo;

/**
 * Unidade de entrada lida de uma cadeia: um símbolo de Σ, um token do lexer ou
 * uma célula da fita de uma Máquina de Turing.
 *
 * <p>Todos os modelos (linguagens formais, autômatos, AP, MT e GLC) percorrem a
 * entrada símbolo a símbolo. Esta interface é o contrato mínimo que eles
 * compartilham, e é o que permite reaproveitar o {@link Tokenizador} em vez de
 * reescrever o laço de leitura em cada módulo.</p>
 *
 * <p>Os métodos não seguem o padrão JavaBean ({@code getXxx}) de propósito:
 * assim o Jackson não adiciona campos novos ao JSON do scanner, que já é
 * consumido pela interface.</p>
 */
public interface Simbolo {

    /** Texto lido da entrada (pode ser vazio no marcador de fim). */
    String lexema();

    /** Índice do primeiro caractere do símbolo na entrada original. */
    int posicao();

    /** Classe do símbolo: {@code ID}, {@code NUM}, {@code SIMBOLO}, {@code EOF}... */
    String classe();
}
