package com.br.unifor.simulador_maquina_turing;

import lombok.Getter;
import lombok.Setter;

/**
 * Requisição do Módulo 1 — Linguagens Formais.
 */
@Getter
@Setter
public class LinguagemRequest {

    /** Alfabeto Σ, por exemplo "a,b" ou "ab". */
    private String sigma;

    /** Cadeia a validar. */
    private String cadeia;

    /** Segunda cadeia, usada no cálculo de concatenação (opcional). */
    private String outraCadeia;

    /** Comprimento máximo exibido em Σ* e Σ+ (padrão 3). */
    private Integer comprimentoMaximo;

    /** Tipo da linguagem L: "FINITA" ou "REGEX" (opcional). */
    private String tipoLinguagem;

    /** Definição de L: lista de cadeias ou expressão regular (opcional). */
    private String linguagem;
}
