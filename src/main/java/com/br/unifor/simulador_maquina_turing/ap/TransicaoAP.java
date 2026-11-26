package com.br.unifor.simulador_maquina_turing.ap;

public class TransicaoAP {
    private String estadoAtual;
    private String simboloLido;
    private String simboloTopo;
    private String novoEstado;
    private String simbolosEmpilhar;

    public TransicaoAP() {}

    public TransicaoAP(String estadoAtual, String simboloLido, String simboloTopo,
                       String novoEstado, String simbolosEmpilhar) {
        this.estadoAtual = estadoAtual;
        this.simboloLido = simboloLido;
        this.simboloTopo = simboloTopo;
        this.novoEstado = novoEstado;
        this.simbolosEmpilhar = simbolosEmpilhar;
    }

    public String getEstadoAtual() { return estadoAtual; }
    public void setEstadoAtual(String estadoAtual) { this.estadoAtual = estadoAtual; }

    public String getSimboloLido() { return simboloLido; }
    public void setSimboloLido(String simboloLido) { this.simboloLido = simboloLido; }

    public String getSimboloTopo() { return simboloTopo; }
    public void setSimboloTopo(String simboloTopo) { this.simboloTopo = simboloTopo; }

    public String getNovoEstado() { return novoEstado; }
    public void setNovoEstado(String novoEstado) { this.novoEstado = novoEstado; }

    public String getSimbolosEmpilhar() { return simbolosEmpilhar; }
    public void setSimbolosEmpilhar(String simbolosEmpilhar) { this.simbolosEmpilhar = simbolosEmpilhar; }

    public String formatar() {
        String leitura = (simboloLido == null || simboloLido.isEmpty()) ? "ε" : simboloLido;
        String topo = (simboloTopo == null || simboloTopo.isEmpty()) ? "ε" : simboloTopo;
        String empilhar = (simbolosEmpilhar == null || simbolosEmpilhar.isEmpty()) ? "ε" : simbolosEmpilhar;
        return String.format("δ(%s, %s, %s) → (%s, %s)", estadoAtual, leitura, topo, novoEstado, empilhar);
    }
}