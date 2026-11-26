package com.br.unifor.simulador_maquina_turing.ap;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class AutomatoPilha {
    private static final int MAX_PASSOS = 2000;

    private final String estadoInicial;
    private final Set<String> estadosFinais;
    private final String simboloInicialPilha;
    private final Map<String, TransicaoAP> tabelaTransicoes = new HashMap<>();

    public AutomatoPilha(String estadoInicial, List<String> estadosFinais,
                         String simboloInicialPilha, List<TransicaoAP> transicoes) {
        this.estadoInicial = estadoInicial;
        this.estadosFinais = new HashSet<>(estadosFinais);
        this.simboloInicialPilha = simboloInicialPilha;

        for (TransicaoAP t : transicoes) {
            String chave = gerarChave(t.getEstadoAtual(), normalizarEpsilon(t.getSimboloLido()),
                    normalizarEpsilon(t.getSimboloTopo()));
            tabelaTransicoes.put(chave, t);
        }
    }

    public static String normalizarEpsilon(String s) {
        if (s == null) return "";
        String limpo = s.trim();
        if (limpo.isEmpty() || limpo.equals("ε") || limpo.equals("λ") || limpo.equalsIgnoreCase("epsilon")) {
            return "";
        }
        return limpo;
    }

    private String gerarChave(String estado, String leitura, String topo) {
        return estado + "|" + leitura + "|" + topo;
    }

    private TransicaoAP buscarTransicao(String estado, String simboloEntrada, String topo) {
        String topoNorm = topo == null ? "" : topo;

        // 1. Tenta consumir o símbolo atual da entrada
        if (simboloEntrada != null) {
            TransicaoAP t = tabelaTransicoes.get(gerarChave(estado, simboloEntrada, topoNorm));
            if (t != null) return t;
            t = tabelaTransicoes.get(gerarChave(estado, simboloEntrada, ""));
            if (t != null) return t;
        }

        // 2. Tenta transição vazia (ε)
        TransicaoAP t = tabelaTransicoes.get(gerarChave(estado, "", topoNorm));
        if (t != null) return t;
        return tabelaTransicoes.get(gerarChave(estado, "", ""));
    }

    public APResponse simular(String cadeiaEntrada) {
        String cadeia = cadeiaEntrada == null ? "" : cadeiaEntrada;
        Pilha pilha = new Pilha();
        pilha.empilhar(simboloInicialPilha);

        List<PassoAP> passos = new ArrayList<>();
        String estadoAtual = estadoInicial;
        int pos = 0;
        int passo = 0;

        passos.add(new PassoAP(
                0,
                estadoAtual,
                "-",
                cadeia.isEmpty() ? "ε" : cadeia,
                "Início",
                "Empilhou " + simboloInicialPilha,
                pilha.copiarElementos()
        ));

        while (passo < MAX_PASSOS) {
            if (pos == cadeia.length() && estadosFinais.contains(estadoAtual)) {
                return new APResponse(
                        true,
                        "Cadeia aceita em " + passo + " passo(s).",
                        estadoAtual,
                        pilha.copiarElementos(),
                        passos
                );
            }

            String simboloEntrada = pos < cadeia.length() ? String.valueOf(cadeia.charAt(pos)) : null;
            String topoAtual = pilha.topo();

            TransicaoAP t = buscarTransicao(estadoAtual, simboloEntrada, topoAtual);
            if (t == null) {
                String motivo;
                if (pos == cadeia.length()) {
                    motivo = "Cadeia consumida no estado '" + estadoAtual
                            + "' (não é final) com topo '" + (topoAtual == null ? "vazia" : topoAtual)
                            + "', sem transição ε aplicável.";
                } else {
                    motivo = "Nenhuma transição definida para (" + estadoAtual
                            + ", '" + simboloEntrada + "', topo='"
                            + (topoAtual == null ? "vazia" : topoAtual) + "').";
                }
                return new APResponse(false, motivo, estadoAtual, pilha.copiarElementos(), passos);
            }

            String leituraNorm = normalizarEpsilon(t.getSimboloLido());
            String topoNorm = normalizarEpsilon(t.getSimboloTopo());
            String empilharNorm = normalizarEpsilon(t.getSimbolosEmpilhar());

            // Consome entrada se não for transição ε
            if (!leituraNorm.isEmpty()) {
                pos++;
            }

            StringBuilder operacao = new StringBuilder();

            // Desempilha se a transição exigir topo
            if (!topoNorm.isEmpty()) {
                String removido = pilha.desempilhar();
                operacao.append("Desempilhou ").append(removido);
            }

            // Empilha da direita para a esquerda (o símbolo mais à esquerda fica no topo)
            if (!empilharNorm.isEmpty()) {
                if (operacao.length() > 0) operacao.append("; ");
                operacao.append("Empilhou ");
                for (int i = empilharNorm.length() - 1; i >= 0; i--) {
                    pilha.empilhar(String.valueOf(empilharNorm.charAt(i)));
                }
                operacao.append(empilharNorm);
            }

            if (operacao.length() == 0) {
                operacao.append("Sem alteração");
            }

            estadoAtual = t.getNovoEstado();
            passo++;

            String restante = pos < cadeia.length() ? cadeia.substring(pos) : "ε";
            passos.add(new PassoAP(
                    passo,
                    estadoAtual,
                    leituraNorm.isEmpty() ? "ε" : leituraNorm,
                    restante,
                    t.formatar(),
                    operacao.toString(),
                    pilha.copiarElementos()
            ));
        }

        return new APResponse(
                false,
                "Limite máximo de " + MAX_PASSOS + " passos atingido (possível loop em transições ε).",
                estadoAtual,
                pilha.copiarElementos(),
                passos
        );
    }
}