package com.br.unifor.simulador_maquina_turing.nucleo;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * Linguagem L sobre um alfabeto Σ.
 *
 * <p>Atende ao requisito "definir uma linguagem L" do Módulo 1 em duas formas:</p>
 *
 * <ul>
 *   <li><b>finita</b> — o usuário lista as cadeias, por exemplo {@code ab, ba, abba};</li>
 *   <li><b>regular</b> — o usuário descreve L por expressão regular sobre Σ,
 *       por exemplo {@code a*b*} ou {@code (a|b)*abb}.</li>
 * </ul>
 *
 * <p>A pertinência é sempre uma comparação da cadeia inteira (não de um trecho),
 * então {@code a*} aceita λ, {@code a}, {@code aa} e rejeita {@code ab}.</p>
 */
public final class Linguagem {

    /** Operadores aceitos na forma regular. */
    private static final String OPERADORES = "*+?|()";

    private final String descricao;
    private final Predicate<String> pertinencia;

    private Linguagem(String descricao, Predicate<String> pertinencia) {
        this.descricao = descricao;
        this.pertinencia = pertinencia;
    }

    /**
     * Cria L a partir do tipo informado ({@code FINITA} ou {@code REGEX}).
     * Sem tipo, infere: presença de operador indica expressão regular.
     */
    public static Linguagem de(Alfabeto alfabeto, String tipo, String definicao) {
        if (definicao == null || definicao.isBlank()) {
            throw new EntradaInvalidaException("Informe a definição da linguagem L.");
        }

        String modo = tipo == null ? "" : tipo.trim().toUpperCase();

        if (modo.isEmpty()) {
            boolean temOperador = definicao.chars()
                    .anyMatch(c -> OPERADORES.indexOf(c) >= 0);
            modo = temOperador ? "REGEX" : "FINITA";
        }

        return switch (modo) {
            case "FINITA", "FINITO", "CONJUNTO" -> finita(alfabeto, definicao);
            case "REGEX", "REGULAR", "PADRAO", "PADRÃO" -> regular(alfabeto, definicao);
            default -> throw new EntradaInvalidaException(
                    "Tipo de linguagem inválido: use FINITA ou REGEX.");
        };
    }

    /** L = conjunto finito de cadeias. Use λ para a palavra vazia. */
    public static Linguagem finita(Alfabeto alfabeto, String lista) {
        Set<String> palavras = new LinkedHashSet<>();

        for (String parte : lista.split("[,\\s]+")) {
            if (parte.isEmpty()) {
                continue;
            }
            String palavra = parte.equals("λ") ? "" : parte;
            alfabeto.validarCadeia(palavra);
            palavras.add(palavra);
        }

        if (palavras.isEmpty()) {
            throw new EntradaInvalidaException("A linguagem L não pode ser vazia.");
        }

        StringBuilder descricao = new StringBuilder("L = {");
        boolean primeiro = true;
        for (String palavra : palavras) {
            if (!primeiro) {
                descricao.append(", ");
            }
            descricao.append(palavra.isEmpty() ? "λ" : palavra);
            primeiro = false;
        }
        descricao.append('}');

        return new Linguagem(descricao.toString(), palavras::contains);
    }

    /** L = cadeias que casam com uma expressão regular sobre Σ. */
    public static Linguagem regular(Alfabeto alfabeto, String expressao) {
        for (char simbolo : alfabeto.simbolos()) {
            if (OPERADORES.indexOf(simbolo) >= 0) {
                throw new EntradaInvalidaException(
                        "Para usar expressão regular, Σ não pode conter os operadores "
                                + OPERADORES + " (encontrado '" + simbolo + "').");
            }
        }

        StringBuilder regex = new StringBuilder();
        for (char c : expressao.toCharArray()) {
            if (Character.isWhitespace(c)) {
                continue;
            }
            if (OPERADORES.indexOf(c) >= 0) {
                regex.append(c);
            } else if (alfabeto.pertence(c)) {
                // símbolo literal: protegido contra metacaracteres do Java
                regex.append(Pattern.quote(String.valueOf(c)));
            } else {
                throw new EntradaInvalidaException(
                        "O símbolo '" + c + "' da expressão não pertence a Σ = "
                                + alfabeto.formatar() + ".");
            }
        }

        if (regex.isEmpty()) {
            throw new EntradaInvalidaException("A expressão regular de L está vazia.");
        }

        Pattern compilado;
        try {
            compilado = Pattern.compile(regex.toString());
        } catch (PatternSyntaxException e) {
            throw new EntradaInvalidaException(
                    "Expressão regular inválida: " + e.getDescription());
        }

        String descricao = "L = { w ∈ Σ* | w casa com \"" + expressao.trim() + "\" }";
        return new Linguagem(descricao, cadeia -> compilado.matcher(cadeia).matches());
    }

    public boolean pertence(String cadeia) {
        return pertinencia.test(cadeia == null ? "" : cadeia);
    }

    public String descricao() {
        return descricao;
    }
}
