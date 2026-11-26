package com.br.unifor.simulador_maquina_turing;

import java.util.*;

public class MaquinaTuring {
    public static final int MAX_PASSOS = 2000;

    private String estadoAtual;
    private final Set<String> estadosFinais;
    private final Fita fita;
    private final Map<String, Transicao> transicoes = new HashMap<>();
    private boolean aceita = false;
    private String mensagem = "";

    public MaquinaTuring(String estadoInicial, String estadoFinal, Fita fita) {
        this(estadoInicial, parseEstadosFinais(estadoFinal), fita);
    }

    public MaquinaTuring(String estadoInicial, Set<String> estadosFinais, Fita fita) {
        this.estadoAtual = estadoInicial;
        this.estadosFinais = estadosFinais;
        this.fita = fita;
    }

    public void adicionarTransicao(Transicao transicao) {
        transicoes.put(chave(transicao.getEstadoAtual(), transicao.getSimboloLido()), transicao);
    }

    public List<Passo> executar() {
        int passo = 0;
        List<Passo> passos = new ArrayList<>();
        aceita = false;

        while (!estadosFinais.contains(estadoAtual)) {
            if (passo >= MAX_PASSOS) {
                aceita = false;
                mensagem = "Execução interrompida: limite de " + MAX_PASSOS
                        + " passos atingido (possível loop infinito).";
                return passos;
            }

            char simbolo = fita.ler();
            Transicao t = transicoes.get(chave(estadoAtual, simbolo));

            if (t == null) {
                aceita = false;
                mensagem = "Cadeia rejeitada: nenhuma transição definida para ("
                        + estadoAtual + ", '" + simbolo + "').";
                return passos;
            }

            passos.add(new Passo(passo, estadoAtual, simbolo, fita.conteudo(), fita.getCabecote(), t));

            fita.escrever(t.getSimboloEscrito());
            fita.mover(t.getMovimento());
            estadoAtual = t.getNovoEstado();
            passo++;
        }

        aceita = true;
        mensagem = "Cadeia aceita no estado final '" + estadoAtual + "' em " + passo + " passo(s).";
        return passos;
    }

    private String chave(String estado, char simbolo) {
        return estado + "\0" + simbolo;
    }

    private static Set<String> parseEstadosFinais(String estadoFinal) {
        Set<String> finais = new LinkedHashSet<>();
        if (estadoFinal != null && !estadoFinal.isBlank()) {
            for (String s : estadoFinal.split("[,\\s]+")) {
                String limpo = s.trim();
                if (!limpo.isEmpty()) {
                    finais.add(limpo);
                }
            }
        }
        return finais;
    }

    public String getEstadoAtual() {
        return estadoAtual;
    }

    public Set<String> getEstadosFinais() {
        return estadosFinais;
    }

    public Fita getFita() {
        return fita;
    }

    public boolean isAceita() {
        return aceita;
    }

    public String getMensagem() {
        return mensagem;
    }
}