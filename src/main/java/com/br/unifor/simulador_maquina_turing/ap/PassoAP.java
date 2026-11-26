package com.br.unifor.simulador_maquina_turing.ap;

import java.util.List;

public class PassoAP {
    private final int passo;
    private final String estadoAtual;
    private final String simboloLido;
    private final String cadeiaRestante;
    private final String transicao;
    private final String operacaoPilha;
    private final List<String> pilha;

    public PassoAP(int passo, String estadoAtual, String simboloLido, String cadeiaRestante,
                   String transicao, String operacaoPilha, List<String> pilha) {
        this.passo = passo;
        this.estadoAtual = estadoAtual;
        this.simboloLido = simboloLido;
        this.cadeiaRestante = cadeiaRestante;
        this.transicao = transicao;
        this.operacaoPilha = operacaoPilha;
        this.pilha = pilha;
    }

    public int getPasso() { return passo; }
    public String getEstadoAtual() { return estadoAtual; }
    public String getSimboloLido() { return simboloLido; }
    public String getCadeiaRestante() { return cadeiaRestante; }
    public String getTransicao() { return transicao; }
    public String getOperacaoPilha() { return operacaoPilha; }
    public List<String> getPilha() { return pilha; }
}