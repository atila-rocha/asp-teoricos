package com.br.unifor.simulador_maquina_turing.ap;

import java.util.List;

public class APRequest {
    private String cadeia;
    private String estadoInicial;
    private List<String> estadosFinais;
    private String simboloInicialPilha;
    private List<TransicaoAP> transicoes;

    public String getCadeia() { return cadeia; }
    public void setCadeia(String cadeia) { this.cadeia = cadeia; }

    public String getEstadoInicial() { return estadoInicial; }
    public void setEstadoInicial(String estadoInicial) { this.estadoInicial = estadoInicial; }

    public List<String> getEstadosFinais() { return estadosFinais; }
    public void setEstadosFinais(List<String> estadosFinais) { this.estadosFinais = estadosFinais; }

    public String getSimboloInicialPilha() { return simboloInicialPilha; }
    public void setSimboloInicialPilha(String simboloInicialPilha) { this.simboloInicialPilha = simboloInicialPilha; }

    public List<TransicaoAP> getTransicoes() { return transicoes; }
    public void setTransicoes(List<TransicaoAP> transicoes) { this.transicoes = transicoes; }
}