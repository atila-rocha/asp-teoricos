package com.br.unifor.simulador_maquina_turing.glic;

/**
 * Requisição do Módulo 3 — Gramática Livre de Contexto (GLC).
 *
 * <p>Campos públicos — sem uso de Lombok (seguindo o mesmo padrão do AutomatoRequest do Módulo 2).</p>
 */
public class GlicRequest {

    /** Alfabeto Σ (símbolos terminais), ex.: "a,b" ou "ab" */
    public String sigma;

    /** Conjunto de variáveis não-terminais, ex.: "S,A,B" */
    public String variaveis;

    /** Simbolo inicial, ex.: "S" */
    public String simboloInicial;

    /** Produções da gramática no formato: A->aB|b|ε  (separadas por ; ou newline).
     *  Formato: variavel->sequencia|sequencia|...  */
    public String transicoes;

    /** Cadeia de entrada a ser testada para pertinência na linguagem */
    public String cadeia;
}