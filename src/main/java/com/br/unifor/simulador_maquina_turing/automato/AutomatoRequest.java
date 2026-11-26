package com.br.unifor.simulador_maquina_turing.automato;

/**
 * Requisição do Módulo 2 — Autômato Finito (AFD/AFN).
 *
 * <p>Campos públicos — sem uso de Lombok.</p>
 */
public class AutomatoRequest {

    /** Alfabeto Σ, ex.: "a,b" ou "ab" */
    public String sigma;

    /** Conjunto de estados, ex.: "q0,q1,q2" */
    public String estados;

    /** Estado inicial, ex.: "q0" */
    public String estadoInicial;

    /** Estados finais, ex.: "q2" (único) ou "q2,q3" (múltiplos) */
    public String estadosFinais;

    /** Transições no formato AFD ou AFN.
     *  AFD: linhas "estado:simbolo->novoEstado"
     *  AFN: linhas "estado:simbolo->novoEstado1,novoEstado2"
     */
    public String transicoes;

    /** false = AFD, true = AFN */
    public boolean afn;

    /** Cadeia de entrada a ser testada */
    public String cadeia;
}