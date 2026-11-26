package com.br.unifor.simulador_maquina_turing.automato;

import com.br.unifor.simulador_maquina_turing.nucleo.Alfabeto;
import com.br.unifor.simulador_maquina_turing.nucleo.RegraToken;
import com.br.unifor.simulador_maquina_turing.nucleo.SimboloLido;
import com.br.unifor.simulador_maquina_turing.nucleo.Tokenizador;
import java.util.*;

/**
 * Módulo 2 — Autômato Finito Determinístico (AFD) ou Não Determinístico (AFN).
 *
 * <p>Usa o núcleo compartilhado ({@link Tokenizador}, {@link Alfabeto}) para
 * ler a entrada e validar os símbolos contra Σ. O foco está no percurso de
 * estados: dado o estado atual e o símbolo lido, qual o próximo estado (AFD)
 * ou quais os possíveis próximos estados (AFN).</p>
 */
public final class AutomatoFormal {

    private final Alfabeto alfabeto;
    private final Set<String> estados;
    private final String estadoInicial;
    private final Set<String> estadosFinais;
    private final Map<String, String> transicaoAFD; // "estado:simbolo" -> novoEstado
    private final Map<String, List<String>> transicaoAFN; // "estado:simbolo" -> List<novoEstado>
    private final boolean afn;

    public AutomatoFormal(Alfabeto alfabeto,
                          Set<String> estados,
                          String estadoInicial,
                          Set<String> estadosFinais,
                          Map<String, String> transicaoAFD,
                          Map<String, List<String>> transicaoAFN,
                          boolean afn) {
        this.alfabeto = alfabeto;
        this.estados = Collections.unmodifiableSet(Objects.requireNonNull(estados));
        this.estadoInicial = Objects.requireNonNull(estadoInicial);
        this.estadosFinais = Collections.unmodifiableSet(Objects.requireNonNull(estadosFinais));
        this.transicaoAFD = Collections.unmodifiableMap(Objects.requireNonNullElse(transicaoAFD, Collections.emptyMap()));
        this.transicaoAFN = Collections.unmodifiableMap(Objects.requireNonNullElse(transicaoAFN, Collections.emptyMap()));
        this.afn = afn;
    }

    public Alfabeto alfabeto() {
        return alfabeto;
    }

    /** Separa a entrada em símbolos (um por caractere de Σ). */
    public List<SimboloLido> simbolos(String cadeia) {
        Tokenizador leitor = new Tokenizador(
                List.of(RegraToken.deUmCaractere("SIMBOLO", c -> alfabeto.pertence((char) c))),
                false, false);
        return leitor.tokenizar(cadeia);
    }

    /** Testa se a cadeia é aceita pelo autômato e retorna trace detalhado. */
    public Result analisar(String cadeia) {
        List<SimboloLido> simbolos = simbolos(cadeia);

        // 1. Validação: todos os símbolos devem pertencer a Σ
        for (SimboloLido s : simbolos) {
            if (!alfabeto.pertence(s.lexema())) {
                return new Result(false,
                        "Símbolo '" + s.lexema() + "' na posição " + s.posicao()
                                + " não pertence a Σ = " + alfabeto.formatar() + ".",
                        "");
            }
        }

        // 2. Percurso pelos símbolos da cadeia
        if (afn) {
            return analisarAFN(simbolos);
        } else {
            return analisarAFD(simbolos);
        }
    }

    /** AFD: determina única próximo estado a partir de δ determinística. */
    private Result analisarAFD(List<SimboloLido> simbolos) {
        String estadoAtual = estadoInicial;
        StringBuilder trace = new StringBuilder();

        for (int i = 0; i < simbolos.size(); i++) {
            SimboloLido simbolo = simbolos.get(i);
            String chave = estadoAtual + ":" + simbolo.lexema();
            String prox = transicaoAFD.get(chave);
            if (prox == null) {
                return new Result(false,
                        "Transição indefinida: δ(" + estadoAtual + ", " + simbolo.lexema() + ")",
                        trace.toString());
            }
            // Registro do passo
            trace.append("passo ").append(i).append(": δ(").append(estadoAtual).append(", ")
                    .append(simbolo.lexema()).append(") = ").append(prox).append("\n");
            estadoAtual = prox;
        }

        boolean aceita = estadosFinais.contains(estadoAtual);
        String status = aceita ? "aceita" : "rejeitada (estado final não atingido)";
        return new Result(aceita, "Cadeia " + status + ".", trace.toString());
    }

    /** AFN: busca não-determinística — conjunto de estados corrente evolui por cada símbolo. */
    private Result analisarAFN(List<SimboloLido> simbolos) {
        Set<String> corrente = new HashSet<>();
        corrente.add(estadoInicial);

        StringBuilder trace = new StringBuilder();

        for (int i = 0; i < simbolos.size(); i++) {
            SimboloLido simbolo = simbolos.get(i);
            Set<String> proximos = new HashSet<>();
            for (String estadoAtual : corrente) {
                List<String> possiveis = transicaoAFN.get(estadoAtual + ":" + simbolo.lexema());
                if (possiveis != null) {
                    proximos.addAll(possiveis);
                }
            }
            if (proximos.isEmpty()) {
                return new Result(false,
                        "Nenhuma transição possível para o símbolo " + simbolo.lexema()
                                + " a partir do conjunto " + corrente,
                        trace.toString());
            }
            corrente = proximos;
            trace.append("passo ").append(i).append(": conjunto atual=")
                    .append(new ArrayList<>(corrente)).append(" symbol=").append(simbolo.lexema())
                    .append(" -> proximos=").append(new ArrayList<>(corrente)).append("\n");
        }

        boolean aceita = corrente.stream().anyMatch(estadosFinais::contains);
        String status = aceita ? "aceita (pelo menos um estado final no conjunto)"
                : "rejeitada (nenhum estado final atingido)";
        return new Result(aceita, "Cadeia " + status + ".", trace.toString());
    }

    /** Resultado da análise do autômato. */
    public static class Result {
        private final boolean aceita;
        private final String mensagem;
        private final String trace;

        public Result(boolean aceita, String mensagem, String trace) {
            this.aceita = aceita;
            this.mensagem = mensagem;
            this.trace = trace;
        }

        public boolean isAceita() {
            return aceita;
        }

        public String getMensagem() {
            return mensagem;
        }

        public String getTrace() {
            return trace;
        }
    }
}