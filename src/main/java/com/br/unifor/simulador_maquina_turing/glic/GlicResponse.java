package com.br.unifor.simulador_maquina_turing.glic;

import lombok.Getter;
import lombok.Setter;

/**
 * Resposta do Módulo 3 — Gramática Livre de Contexto (GLC).
 */
@Getter
@Setter
public class GlicResponse {

    /** true se a cadeia pertence à linguagem da gramática, false se rejeitada */
    private boolean pertence;

    /** Mensagem explicativa */
    private String mensagem;

    /** Trace detalhado da derivação */
    private String trace;

    /** Resumo da gramática processada */
    private String resumoGramatica;

    /** Alfabeto utilizado */
    private String alfabeto;
}