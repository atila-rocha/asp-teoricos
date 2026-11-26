package com.br.unifor.simulador_maquina_turing.nucleo;

/**
 * Implementação genérica de {@link Simbolo}: serve para qualquer alfabeto, sem
 * depender do enum fixo do scanner.
 */
public record SimboloLido(String classe, String lexema, int posicao) implements Simbolo {
}
