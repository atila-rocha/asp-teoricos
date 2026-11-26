package com.br.unifor.simulador_maquina_turing.ap;

import java.util.List;

public class APResponse {
    private final boolean aceita;
    private final String mensagem;
    private final String estadoFinal;
    private final List<String> pilhaFinal;
    private final List<PassoAP> passos;

    public APResponse(boolean aceita, String mensagem, String estadoFinal,
                      List<String> pilhaFinal, List<PassoAP> passos) {
        this.aceita = aceita;
        this.mensagem = mensagem;
        this.estadoFinal = estadoFinal;
        this.pilhaFinal = pilhaFinal;
        this.passos = passos;
    }

    public boolean isAceita() { return aceita; }
    public String getMensagem() { return mensagem; }
    public String getEstadoFinal() { return estadoFinal; }
    public List<String> getPilhaFinal() { return pilhaFinal; }
    public List<PassoAP> getPassos() { return passos; }
}