package com.br.unifor.simulador_maquina_turing.glic;

import com.br.unifor.simulador_maquina_turing.nucleo.Alfabeto;
import com.br.unifor.simulador_maquina_turing.nucleo.EntradaInvalidaException;
import java.util.*;

/**
 * Motor de análise de Gramática Livre de Contexto (GLC).
 *
 * <p>Suporta gramáticas no formato:
 *   G = (V, Σ, P, S) onde:
 *   V = variáveis não-terminais
 *   Σ = alfabeto de terminais
 *   P = produções (A -> α | β | ...)
 *   S = símbolo inicial</p>
 *
 * <p>Suporta derivação esquerda e verificação de pertinência de cadeia.</p>
 */
public final class GlicFormal {

    private final Alfabeto alfabeto;
    private final Set<String> variaveis;
    private final Map<String, List<String>> producoes; // variavel -> [sequencias]
    private final String simboloInicial;

    /**
     * Construtor interno. Use o factory {@link #de(String, String, String, String)}.
     */
    GlicFormal(Alfabeto alfabeto, Set<String> variaveis,
                       Map<String, List<String>> producoes, String simboloInicial) {
        this.alfabeto = alfabeto;
        this.variaveis = variaveis;
        this.producoes = producoes;
        this.simboloInicial = simboloInicial;
    }

    /**
     * Fábrica para criar um GlicFormal a partir da descrição textual.
     *
     * @param sigma       Alfabeto Σ, ex.: "a,b"
     * @param variaveis   Variáveis não-terminais, ex.: "S,A,B"
     * @param transicoes  Produções, ex.: "S->aA|b; A->a|ε"
     * @param simboloInicial  Simbolo inicial, ex.: "S"
     * @throws EntradaInvalidaException se a configuração for inválida
     */
    public static GlicFormal de(String sigma, String variaveis,
                                String transicoes, String simboloInicial) {
        Alfabeto alfabeto = Alfabeto.de(sigma);

        Set<String> vars = new LinkedHashSet<>();
        if (variaveis != null && !variaveis.isBlank()) {
            for (String v : variaveis.split("[,\\s]+")) {
                if (!v.trim().isEmpty()) {
                    vars.add(v.trim());
                }
            }
        }
        if (vars.isEmpty()) {
            throw new EntradaInvalidaException("É necessário informar pelo menos uma variável não-terminal.");
        }

        // Verificar se símbolo inicial está nas variáveis
        if (!vars.contains(simboloInicial.trim())) {
            throw new EntradaInvalidaException(
                    "O símbolo inicial '" + simboloInicial.trim() + "' não está nas variáveis informadas.");
        }

        // Parsear produções: "A->aB|b|ε; B->a|ε"
        Map<String, List<String>> producoes = new LinkedHashMap<>();
        String[] blocos = transicoes.split("[;]");
        for (String bloco : blocos) {
            bloco = bloco.trim();
            if (bloco.isEmpty()) {
                continue;
            }
            String[] partes = bloco.split("->");
            if (partes.length < 2) {
                continue; // formato inválido, ignora
            }
            String variavel = partes[0].trim();
            String[] sequencias = partes[1].split("[|]");
            List<String> lista = new ArrayList<>();
            for (String seq : sequencias) {
                seq = seq.trim();
                if (!seq.isEmpty()) {
                    // Validar que todos os símbolos da sequência pertencem a Σ ∪ V
                    boolean valida = true;
                    for (char c : seq.toCharArray()) {
                        if (!alfabeto.pertence(c) && !vars.contains(Character.toString(c))) {
                            valida = false;
                            break;
                        }
                    }
                    if (valida) {
                        lista.add(seq);
                    }
                }
            }
            if (!lista.isEmpty()) {
                producoes.computeIfAbsent(variavel, k -> new ArrayList<>()).addAll(lista);
            }
        }

        if (producoes.isEmpty()) {
            throw new EntradaInvalidaException("É necessário informar pelo menos uma produção (transição).");
        }

        return new GlicFormal(alfabeto, vars, producoes, simboloInicial.trim());
    }

    /**
     * Verifica se a cadeia pertence à linguagem da gramática (derivação esquerda).
     * <p>
     * Algoritmo: simulação iterativa de derivação esquerda.
     * A cada etapa, o non-terminal da esquerda é expandido usando as produções.
     * O processo continua até que apenas terminais restem ou se atinja um limite de passos.
     * </p>
     *
     * @param cadeia Cadeia de entrada a ser testada
     * @return par (aceita, trace da derivação)
     */
    public Result analisar(String cadeia) {
        String cadeiaValidada = cadeia == null ? "" : cadeia;

        // Validar que todos os símbolos da cadeia pertencem a Σ
        try {
            alfabeto.validarCadeia(cadeiaValidada);
        } catch (EntradaInvalidaException e) {
            return new Result(false, "Símbolo fora de Σ: " + e.getMessage(), "", alfabeto.formatar(),
                    "GLC Σ=" + alfabeto.formatar() + " V=" + variaveis + " S=" + simboloInicial + " P=" + formatarProducoes());
        }

        // Se cadeia vazia (λ), verificar se S derives λ
        if (cadeiaValidada.isEmpty()) {
            // Verificar se existe produção S -> λ ou derivação para λ
            boolean derivaLambda = derivaLambda(simboloInicial);
            if (derivaLambda) {
                String trace = "passo 0: δ(λ, ε) = aceita (λ derivado de S)\n";
                return new Result(true, "Cadeia λ aceita.", trace,
                        alfabeto.formatar(),
                        "GLC Σ=" + alfabeto.formatar() + " V=" + variaveis + " S=" + simboloInicial);
            } else {
                return new Result(false, "Cadeia λ rejeitada: λ não deriva de S.", "",
                        alfabeto.formatar(),
                        "GLC Σ=" + alfabeto.formatar() + " V=" + variaveis + " S=" + simboloInicial);
            }
        }

        // Derivação esquerda iterativa
        String trace = derivarEsquerdaIterativo(cadeiaValidada);

        boolean aceita = trace != null && !trace.isEmpty() && trace.contains("ACEITA");
        String mensagem = aceita ? "Cadeia aceita." : "Cadeia rejeitada (não há derivação).";

        return new Result(aceita, mensagem, trace, alfabeto.formatar(),
                "GLC Σ=" + alfabeto.formatar() + " V=" + variaveis + " S=" + simboloInicial);
    }

    /**
     * Derivação esquerda iterativa: simula o processo de expandir o non-terminal da
     * esquerda para a direita, passo a passo, até obter apenas terminais.
     */
    private String derivarEsquerdaIterativo(String cadeiaObjetivo) {
        String sentencial = simboloInicial;
        StringBuilder traceBuilder = new StringBuilder();
        int maxPassos = Math.max(cadeiaObjetivo.length() + 5, 20);

        for (int passo = 0; passo < maxPassos; passo++) {
            // Construir trace deste passo
            String passoStr = (passo > 0 ? "passo " + passo + ": " : "");
            
            // Verificar se sentencial contém apenas terminais (não está em variaveis)
            boolean soTerminais = true;
            for (int i = 0; i < sentencial.length(); i++) {
                char c = sentencial.charAt(i);
                if (variaveis.contains(Character.toString(c))) {
                    soTerminais = false;
                    break;
                }
            }

            if (soTerminais) {
                // Todos terminais: verificar se corresponde à cadeia objetivo
                if (sentencial.equals(cadeiaObjetivo)) {
                    traceBuilder.append(passoStr).append("DERIVACAO CONCLUIDA - cadeias iguais: ")
                            .append(sentencial).append("\n");
                    return traceBuilder.toString() + "ACEITA";
                } else {
                    traceBuilder.append(passoStr).append("DERIVACAO CONCLUIDA - cadeias diferentes: ")
                            .append(sentencial).append(" vs ").append(cadeiaObjetivo).append("\n");
                    return traceBuilder.toString() + "REJEITA (cadeias diferentes)";
                }
            }

            // Encontrar o leftmost non-terminal (primeiro character que é uma variável)
            int idxNT = -1;
            for (int i = 0; i < sentencial.length(); i++) {
                if (variaveis.contains(Character.toString(sentencial.charAt(i)))) {
                    idxNT = i;
                    break;
                }
            }

            if (idxNT == -1) {
                // Nenhum non-terminal encontrado inesperadamente
                traceBuilder.append(passoStr).append("ERRO: nao encontrou non-terminal em ").append(sentencial).append("\n");
                return traceBuilder.toString() + "REJEITA (erro na derivada)";
            }

            // Pegar o non-terminal da esquerda
            String nt = sentencial.substring(idxNT, idxNT + 1);

            // Tentar todas as produções para este non-terminal
            List<String> sequencias = producoes.get(nt);
            if (sequencias == null) {
                traceBuilder.append(passoStr).append("Nenhuma producao para ").append(nt).append("\n");
                return traceBuilder.toString() + "REJEITA (nenhuma producao)";
            }

            boolean aplicou = false;
            for (String seq : sequencias) {
                // Substituir o non-terminal pelo RHS da produção
                String novoSentencial = sentencial.substring(0, idxNT) + seq + sentencial.substring(idxNT + 1);
                
                traceBuilder.append(passoStr).append("Aplicou producao S->").append(seq)
                        .append(" sentencial=").append(novoSentencial).append("\n");

                sentencial = novoSentencial;
                aplicou = true;
                break; // Aplica a primeira produção que funcionar (estratégia greedy)
            }

            if (!aplicou) {
                traceBuilder.append(passoStr).append("Nao conseguiu aplicar nenhuma producao\n");
                return traceBuilder.toString() + "REJEITA (dead end)";
            }
        }

        // Excedeu máximo de passos
        traceBuilder.append("Excedeu limite de passos ").append(maxPassos).append("\n");
        return traceBuilder.toString() + "REJEITA (limite de passos excedido)";
    }

    /**
     * Verifica se uma variável deriva diretamente ou indiretamente a cadeia vazia (λ).
     */
    private boolean derivaLambda(String variavel) {
        if (!variaveis.contains(variavel)) {
            return false;
        }
        List<String> seqs = producoes.get(variavel);
        if (seqs == null) {
            return false;
        }
        for (String seq : seqs) {
            if (seq.isEmpty() || seq.equals("ε")) {
                return true;
            }
            boolean todosLambda = true;
            for (char c : seq.toCharArray()) {
                String simbolo = Character.toString(c);
                if (!variaveis.contains(simbolo) || !derivaLambda(simbolo)) {
                    todosLambda = false;
                    break;
                }
            }
            if (todosLambda) {
                return true;
            }
        }
        return false;
    }

    String formatarProducoes() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, List<String>> e : producoes.entrySet()) {
            if (sb.length() > 0) {
                sb.append("; ");
            }
            sb.append(e.getKey()).append("->");
            for (int i = 0; i < e.getValue().size(); i++) {
                if (i > 0) {
                    sb.append("|");
                }
                sb.append(e.getValue().get(i));
            }
        }
        return sb.toString();
    }

    /** Resultado da análise da cadeia. */
    public static class Result {
        private final boolean aceita;
        private final String mensagem;
        private final String trace;
        private final String alfabeto;
        private final String resumo;

        public Result(boolean aceita, String mensagem, String trace, String alfabeto, String resumo) {
            this.aceita = aceita;
            this.mensagem = mensagem;
            this.trace = trace;
            this.alfabeto = alfabeto;
            this.resumo = resumo;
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

        public String getAlfabeto() {
            return alfabeto;
        }

        public String getResumo() {
            return resumo;
        }
    }
}