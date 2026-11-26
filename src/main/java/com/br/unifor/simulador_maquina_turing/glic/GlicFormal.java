package com.br.unifor.simulador_maquina_turing.glic;

import com.br.unifor.simulador_maquina_turing.nucleo.Alfabeto;
import com.br.unifor.simulador_maquina_turing.nucleo.EntradaInvalidaException;
import java.util.*;

/**
 * Motor de análise de Gramática Livre de Contexto (GLC): G = (V, Σ, P, S).
 * Realiza busca em largura (BFS) por derivação mais à esquerda com poda
 * por prefixo/sufixo terminal e proteção contra ciclos.
 */
public final class GlicFormal {

    private static final int MAX_ESTADOS_EXPLORADOS = 25_000;

    private final Alfabeto alfabeto;
    private final Set<String> variaveis;
    private final Map<String, List<String>> producoes; // variavel -> produções ("" representa ε)
    private final String simboloInicial;

    GlicFormal(Alfabeto alfabeto, Set<String> variaveis,
               Map<String, List<String>> producoes, String simboloInicial) {
        this.alfabeto = alfabeto;
        this.variaveis = variaveis;
        this.producoes = producoes;
        this.simboloInicial = simboloInicial;
    }

    /**
     * Fábrica para criar e validar uma GLC a partir da descrição textual.
     * Aceita produções separadas por ';' ou quebra de linha, usando '->' ou '→',
     * e cadeia vazia representada por 'ε' ou 'λ'.
     */
    public static GlicFormal de(String sigma, String variaveisTexto,
                                String producoesTexto, String simboloInicial) {
        Alfabeto alfabeto = Alfabeto.de(sigma);

        Set<String> vars = new LinkedHashSet<>();
        if (variaveisTexto != null && !variaveisTexto.isBlank()) {
            for (String v : variaveisTexto.split("[,\\s]+")) {
                String limpo = v.trim();
                if (!limpo.isEmpty()) {
                    if (limpo.length() != 1) {
                        throw new EntradaInvalidaException(
                                "Cada variável não-terminal deve ter exatamente 1 caractere (encontrado: '" + limpo + "').");
                    }
                    if (alfabeto.pertence(limpo.charAt(0))) {
                        throw new EntradaInvalidaException(
                                "O símbolo '" + limpo + "' não pode pertencer simultaneamente a V e a Σ.");
                    }
                    vars.add(limpo);
                }
            }
        }
        if (vars.isEmpty()) {
            throw new EntradaInvalidaException("É necessário informar pelo menos uma variável não-terminal.");
        }

        if (simboloInicial == null || simboloInicial.isBlank()) {
            throw new EntradaInvalidaException("É necessário informar o símbolo inicial.");
        }
        String inicial = simboloInicial.trim();
        if (!vars.contains(inicial)) {
            throw new EntradaInvalidaException(
                    "O símbolo inicial '" + inicial + "' não está nas variáveis informadas " + vars + ".");
        }

        if (producoesTexto == null || producoesTexto.isBlank()) {
            throw new EntradaInvalidaException("É necessário informar pelo menos uma produção.");
        }

        Map<String, List<String>> producoes = new LinkedHashMap<>();
        String[] blocos = producoesTexto.split("[;\\r\\n]+");
        for (String blocoBruto : blocos) {
            String bloco = blocoBruto.trim();
            if (bloco.isEmpty()) {
                continue;
            }
            String[] partes = bloco.split("->|→");
            if (partes.length != 2) {
                throw new EntradaInvalidaException(
                        "Produção malformada: '" + bloco + "'. Use o formato 'A -> α | β'.");
            }

            String variavel = partes[0].trim();
            if (!vars.contains(variavel)) {
                throw new EntradaInvalidaException(
                        "Lado esquerdo '" + variavel + "' em '" + bloco + "' não pertence às variáveis V = " + vars + ".");
            }

            String[] alternativas = partes[1].split("\\|", -1);
            List<String> lista = producoes.computeIfAbsent(variavel, k -> new ArrayList<>());

            for (String altBruta : alternativas) {
                String alt = altBruta.trim();
                if (alt.isEmpty()) {
                    throw new EntradaInvalidaException(
                            "Alternativa vazia em '" + bloco + "'. Use 'ε' ou 'λ' para produção vazia.");
                }

                String normalizada;
                if (alt.equals("ε") || alt.equals("λ")) {
                    normalizada = "";
                } else {
                    for (char c : alt.toCharArray()) {
                        if (!alfabeto.pertence(c) && !vars.contains(Character.toString(c))) {
                            throw new EntradaInvalidaException(
                                    "Símbolo '" + c + "' na produção '" + variavel + " -> " + alt
                                            + "' não pertence a V ∪ Σ.");
                        }
                    }
                    normalizada = alt;
                }

                if (!lista.contains(normalizada)) {
                    lista.add(normalizada);
                }
            }
        }

        if (producoes.isEmpty()) {
            throw new EntradaInvalidaException("É necessário informar pelo menos uma produção.");
        }

        return new GlicFormal(alfabeto, vars, producoes, inicial);
    }

    /**
     * Verifica se a cadeia pertence à linguagem L(G) usando derivação mais à esquerda (BFS).
     */
    public Result analisar(String cadeia) {
        String cadeiaValidada = cadeia == null ? "" : cadeia.trim();
        if (cadeiaValidada.equals("ε") || cadeiaValidada.equals("λ")) {
            cadeiaValidada = "";
        }

        String resumo = "GLC Σ=" + alfabeto.formatar()
                + " V=" + variaveis
                + " S=" + simboloInicial
                + " P={" + formatarProducoes() + "}";

        try {
            alfabeto.validarCadeia(cadeiaValidada);
        } catch (EntradaInvalidaException e) {
            return new Result(false, "Símbolo fora de Σ: " + e.getMessage(), "", alfabeto.formatar(), resumo);
        }

        return derivarEsquerdaBFS(cadeiaValidada, resumo);
    }

    private Result derivarEsquerdaBFS(String cadeiaObjetivo, String resumo) {
        record NoDerivacao(String forma, List<String> passos) {}

        Queue<NoDerivacao> fila = new ArrayDeque<>();
        Set<String> visitados = new HashSet<>();

        fila.add(new NoDerivacao(simboloInicial, List.of()));
        visitados.add(simboloInicial);

        int maxComprimento = Math.max(cadeiaObjetivo.length() * 2 + 4, 14);
        int explorados = 0;

        while (!fila.isEmpty() && explorados < MAX_ESTADOS_EXPLORADOS) {
            NoDerivacao atual = fila.poll();
            explorados++;

            String forma = atual.forma();
            int idxPrimeiroNT = encontrarPrimeiroNaoTerminal(forma);

            // Forma composta apenas por terminais
            if (idxPrimeiroNT == -1) {
                if (forma.equals(cadeiaObjetivo)) {
                    String trace = montarTraceSucesso(atual.passos(), cadeiaObjetivo);
                    String exibicao = cadeiaObjetivo.isEmpty() ? "ε" : cadeiaObjetivo;
                    return new Result(true, "Cadeia \"" + exibicao + "\" aceita pela GLC.",
                            trace, alfabeto.formatar(), resumo);
                }
                continue;
            }

            // Poda 1: prefixo terminal já fixado precisa casar com o início da cadeia
            String prefixo = forma.substring(0, idxPrimeiroNT);
            if (!cadeiaObjetivo.startsWith(prefixo)) {
                continue;
            }

            // Poda 2: sufixo terminal já fixado precisa casar com o fim da cadeia
            int idxUltimoNT = encontrarUltimoNaoTerminal(forma);
            String sufixo = forma.substring(idxUltimoNT + 1);
            if (!cadeiaObjetivo.endsWith(sufixo)) {
                continue;
            }

            // Poda 3: quantidade de terminais nunca diminui em uma GLC
            if (contarTerminais(forma) > cadeiaObjetivo.length()) {
                continue;
            }

            // Expande o não-terminal mais à esquerda
            String nt = forma.substring(idxPrimeiroNT, idxPrimeiroNT + 1);
            List<String> regras = producoes.getOrDefault(nt, List.of());

            for (String rhs : regras) {
                String novaForma = forma.substring(0, idxPrimeiroNT) + rhs + forma.substring(idxPrimeiroNT + 1);

                if (novaForma.length() > maxComprimento) {
                    continue;
                }
                if (!visitados.add(novaForma)) {
                    continue;
                }

                String deStr = forma.isEmpty() ? "ε" : forma;
                String paraStr = novaForma.isEmpty() ? "ε" : novaForma;
                String rhsStr = rhs.isEmpty() ? "ε" : rhs;

                List<String> novosPassos = new ArrayList<>(atual.passos().size() + 1);
                novosPassos.addAll(atual.passos());
                novosPassos.add("Passo " + (atual.passos().size() + 1) + ": "
                        + deStr + " ⇒ " + paraStr + "   [regra: " + nt + " -> " + rhsStr + "]");

                fila.add(new NoDerivacao(novaForma, novosPassos));
            }
        }

        String exibicao = cadeiaObjetivo.isEmpty() ? "ε" : cadeiaObjetivo;
        boolean atingiuLimite = explorados >= MAX_ESTADOS_EXPLORADOS;
        String motivo = atingiuLimite
                ? "Limite de busca atingido (" + MAX_ESTADOS_EXPLORADOS + " formas sentenciais exploradas) sem encontrar derivação."
                : "Não existe derivação mais à esquerda a partir de " + simboloInicial + " para \"" + exibicao + "\".";

        String traceRejeicao = "Forma inicial: " + simboloInicial + "\n"
                + motivo + "\n"
                + "Formas sentenciais exploradas: " + explorados;

        return new Result(false, "Cadeia \"" + exibicao + "\" rejeitada.", traceRejeicao, alfabeto.formatar(), resumo);
    }

    private String montarTraceSucesso(List<String> passos, String cadeiaObjetivo) {
        StringBuilder sb = new StringBuilder();
        sb.append("Forma inicial: ").append(simboloInicial).append("\n");
        for (String passo : passos) {
            sb.append(passo).append("\n");
        }
        String exibicao = cadeiaObjetivo.isEmpty() ? "ε" : cadeiaObjetivo;
        sb.append("Derivação concluída em ").append(passos.size())
                .append(" passo(s) para \"").append(exibicao).append("\".");
        return sb.toString();
    }

    private int encontrarPrimeiroNaoTerminal(String forma) {
        for (int i = 0; i < forma.length(); i++) {
            if (variaveis.contains(Character.toString(forma.charAt(i)))) {
                return i;
            }
        }
        return -1;
    }

    private int encontrarUltimoNaoTerminal(String forma) {
        for (int i = forma.length() - 1; i >= 0; i--) {
            if (variaveis.contains(Character.toString(forma.charAt(i)))) {
                return i;
            }
        }
        return -1;
    }

    private int contarTerminais(String forma) {
        int count = 0;
        for (int i = 0; i < forma.length(); i++) {
            if (!variaveis.contains(Character.toString(forma.charAt(i)))) {
                count++;
            }
        }
        return count;
    }

    String formatarProducoes() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, List<String>> e : producoes.entrySet()) {
            if (sb.length() > 0) {
                sb.append("; ");
            }
            sb.append(e.getKey()).append(" -> ");
            for (int i = 0; i < e.getValue().size(); i++) {
                if (i > 0) {
                    sb.append(" | ");
                }
                String rhs = e.getValue().get(i);
                sb.append(rhs.isEmpty() ? "ε" : rhs);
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