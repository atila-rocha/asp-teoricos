package com.br.unifor.simulador_maquina_turing.automato;

import lombok.Getter;
import lombok.Setter;

/**
 * Resposta do Módulo 2 — Autômato Finito.
 */
@Getter
@Setter
public class AutomatoResponse {

    /** true se a cadeia foi aceita, false se rejeitada */
    private boolean aceita;

    /** Mensagem explicativa */
    private String mensagem;

    /** Trace detalhado dos passos da execução */
    private String trace;

    /** Informações sobre o autômato processado */
    private String resumoAutomato;

    /** Alfabeto utilizado */
    private String alfabeto;
}