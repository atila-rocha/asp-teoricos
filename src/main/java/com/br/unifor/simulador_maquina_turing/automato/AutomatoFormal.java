package com.br.unifor.simulador_maquina_turing.automato;

import com.br.unifor.simulador_maquina_turing.nucleo.Alfabeto;
import com.br.unifor.simulador_maquina_turing.nucleo.RegraToken;
import com.br.unifor.simulador_maquina_turing.nucleo.SimboloLido;
import com.br.unifor.simulador_maquina_turing.nucleo.Tokenizador;
import java.util.*;

/**
 * Módulo 2 — Autômato Finito Determinístico (AFD) ou Não Determinístico (AFN / AFN-ε).
 */
public final class AutomatoFormal {

    private static final List<String> SIMBOLOS_EPSILON = List.of("ε", "λ", "eps");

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
        this.alfabeto = Objects.requireNonNull(alfabeto, "Alfabeto Σ não pode ser nulo.");
        this.estados = Collections.unmodifiableSet(new LinkedHashSet<>(Objects.requireNonNull(estados)));
        this.estadoInicial = Objects.requireNonNull(estadoInicial);
        this.estadosFinais = Collections.unmodifiableSet(new LinkedHashSet<>(Objects.requireNonNull(estadosFinais)));
        this.transicaoAFD = Collections.unmodifiableMap(
                new LinkedHashMap<>(Objects.requireNonNullElse(transicaoAFD, Collections.emptyMap())));

        Map<String, List<String>> copiaAfn = new LinkedHashMap<>();
        if (transicaoAFN != null) {
            for (Map.Entry<String, List<String>> entry : transicaoAFN.entrySet()) {
                List<String> destinos = entry.getValue() == null
                        ? Collections.emptyList()
                        : List.copyOf(entry.getValue());
                copiaAfn.put(entry.getKey(), destinos);
            }
        }
        this.transicaoAFN = Collections.unmodifiableMap(copiaAfn);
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
        String erroDefinicao = validarDefinicao();
        if (erroDefinicao != null) {
            return new Result(false, erroDefinicao, "");
        }

        String entrada = cadeia == null ? "" : cadeia;

        // 1. Validação direta dos caracteres antes de tokenizar (evita descarte ou exceção no Tokenizador)
        for (int i = 0; i < entrada.length(); i++) {
            char c = entrada.charAt(i);
            if (!alfabeto.pertence(c)) {
                return new Result(false,
                        "Símbolo '" + c + "' na posição " + i
                                + " não pertence a Σ = " + alfabeto.formatar() + ".",
                        "");
            }
        }

        List<SimboloLido> simbolos = simbolos(entrada);

        // 2. Percurso pelos símbolos da cadeia
        return afn ? analisarAFN(simbolos) : analisarAFD(simbolos);
    }

    /** Valida formalmente Q, Σ, δ, q0 e F. Retorna mensagem de erro ou null se válido. */
    private String validarDefinicao() {
        if (estados.isEmpty()) {
            return "O conjunto de estados Q não pode ser vazio.";
        }
        if (!estados.contains(estadoInicial)) {
            return "Estado inicial '" + estadoInicial + "' não pertence ao conjunto de estados Q.";
        }
        for (String estadoFinal : estadosFinais) {
            if (!estados.contains(estadoFinal)) {
                return "Estado final '" + estadoFinal + "' não pertence ao conjunto de estados Q.";
            }
        }

        if (afn) {
            for (Map.Entry<String, List<String>> entry : transicaoAFN.entrySet()) {
                String[] partes = separarChave(entry.getKey());
                if (partes == null) {
                    return "Chave de transição inválida: '" + entry.getKey() + "'.";
                }
                String origem = partes[0];
                String simbolo = partes[1];

                if (!estados.contains(origem)) {
                    return "Estado de origem '" + origem + "' na transição δ(" + origem + ", " + simbolo
                            + ") não pertence a Q.";
                }
                if (!ehEpsilon(simbolo) && !alfabeto.pertence(simbolo)) {
                    return "Símbolo '" + simbolo + "' na transição δ(" + origem + ", " + simbolo
                            + ") não pertence a Σ = " + alfabeto.formatar() + " nem é ε/λ/eps.";
                }
                if (entry.getValue().isEmpty()) {
                    return "Transição δ(" + origem + ", " + simbolo + ") não possui estado de destino.";
                }
                for (String destino : entry.getValue()) {
                    if (!estados.contains(destino)) {
                        return "Estado de destino '" + destino + "' na transição δ(" + origem + ", " + simbolo
                                + ") não pertence a Q.";
                    }
                }
            }
        } else {
            for (Map.Entry<String, String> entry : transicaoAFD.entrySet()) {
                String[] partes = separarChave(entry.getKey());
                if (partes == null) {
                    return "Chave de transição inválida: '" + entry.getKey() + "'.";
                }
                String origem = partes[0];
                String simbolo = partes[1];
                String destino = entry.getValue();

                if (!estados.contains(origem)) {
                    return "Estado de origem '" + origem + "' na transição δ(" + origem + ", " + simbolo
                            + ") não pertence a Q.";
                }
                if (ehEpsilon(simbolo)) {
                    return "Transição vazia δ(" + origem + ", " + simbolo
                            + ") não é permitida em um AFD. Altere o tipo para AFN.";
                }
                if (!alfabeto.pertence(simbolo)) {
                    return "Símbolo '" + simbolo + "' na transição δ(" + origem + ", " + simbolo
                            + ") não pertence a Σ = " + alfabeto.formatar() + ".";
                }
                if (destino == null || !estados.contains(destino)) {
                    return "Estado de destino '" + destino + "' na transição δ(" + origem + ", " + simbolo
                            + ") não pertence a Q.";
                }
            }
        }

        return null;
    }

    private static String[] separarChave(String chave) {
        if (chave == null) {
            return null;
        }
        int sep = chave.indexOf(':');
        if (sep <= 0 || sep == chave.length() - 1) {
            return null;
        }
        return new String[] { chave.substring(0, sep), chave.substring(sep + 1) };
    }

    private static boolean ehEpsilon(String simbolo) {
        return SIMBOLOS_EPSILON.stream().anyMatch(eps -> eps.equalsIgnoreCase(simbolo));
    }

    /** AFD: determina único próximo estado a partir de δ determinística. */
    private Result analisarAFD(List<SimboloLido> simbolos) {
        String estadoAtual = estadoInicial;
        StringBuilder trace = new StringBuilder();
        trace.append("Início: estado = ").append(estadoAtual).append("\n");

        for (int i = 0; i < simbolos.size(); i++) {
            SimboloLido simbolo = simbolos.get(i);
            String chave = estadoAtual + ":" + simbolo.lexema();
            String prox = transicaoAFD.get(chave);
            if (prox == null) {
                trace.append("Passo ").append(i + 1).append(": δ(").append(estadoAtual)
                        .append(", ").append(simbolo.lexema()).append(") = ∅ (indefinida)\n");
                return new Result(false,
                        "Transição indefinida: δ(" + estadoAtual + ", " + simbolo.lexema() + ").",
                        trace.toString());
            }
            trace.append("Passo ").append(i + 1).append(": δ(").append(estadoAtual)
                    .append(", ").append(simbolo.lexema()).append(") = ").append(prox).append("\n");
            estadoAtual = prox;
        }

        boolean aceita = estadosFinais.contains(estadoAtual);
        String status = aceita
                ? "aceita (estado final '" + estadoAtual + "' atingido)"
                : "rejeitada (parou em '" + estadoAtual + "', que não é final)";
        return new Result(aceita, "Cadeia " + status + ".", trace.toString());
    }

    /** AFN / AFN-ε: conjunto de estados corrente evolui a cada símbolo com ε-fecho. */
    private Result analisarAFN(List<SimboloLido> simbolos) {
        Set<String> corrente = fechoEpsilon(Set.of(estadoInicial));
        StringBuilder trace = new StringBuilder();
        trace.append("Início (ε-fecho): ").append(corrente).append("\n");

        for (int i = 0; i < simbolos.size(); i++) {
            SimboloLido simbolo = simbolos.get(i);
            Set<String> alcancados = new LinkedHashSet<>();

            for (String estadoAtual : corrente) {
                List<String> possiveis = transicaoAFN.get(estadoAtual + ":" + simbolo.lexema());
                if (possiveis != null) {
                    alcancados.addAll(possiveis);
                }
            }

            Set<String> proximos = fechoEpsilon(alcancados);
            trace.append("Passo ").append(i + 1).append(": ")
                    .append(corrente).append(" --(").append(simbolo.lexema()).append(")--> ")
                    .append(proximos.isEmpty() ? "∅" : proximos).append("\n");

            if (proximos.isEmpty()) {
                return new Result(false,
                        "Nenhuma transição possível para o símbolo '" + simbolo.lexema()
                                + "' a partir de " + corrente + ".",
                        trace.toString());
            }
            corrente = proximos;
        }

        boolean aceita = corrente.stream().anyMatch(estadosFinais::contains);
        String status = aceita
                ? "aceita (conjunto final " + corrente + " contém estado de aceitação)"
                : "rejeitada (nenhum estado final em " + corrente + ")";
        return new Result(aceita, "Cadeia " + status + ".", trace.toString());
    }

    /** Calcula o ε-fecho de um conjunto de estados (suporta ε, λ ou eps). */
    private Set<String> fechoEpsilon(Set<String> origem) {
        Set<String> fecho = new LinkedHashSet<>(origem);
        Deque<String> fila = new ArrayDeque<>(origem);

        while (!fila.isEmpty()) {
            String atual = fila.poll();
            for (String eps : SIMBOLOS_EPSILON) {
                List<String> destinos = transicaoAFN.get(atual + ":" + eps);
                if (destinos != null) {
                    for (String destino : destinos) {
                        if (fecho.add(destino)) {
                            fila.add(destino);
                        }
                    }
                }
            }
        }
        return fecho;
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

        public boolean isAceita() { return aceita; }
        public String getMensagem() { return mensagem; }
        public String getTrace() { return trace; }
    }
}