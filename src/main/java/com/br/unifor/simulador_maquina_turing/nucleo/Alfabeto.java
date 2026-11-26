package com.br.unifor.simulador_maquina_turing.nucleo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Alfabeto finito Σ e as operações do Módulo 1 (Linguagens Formais):
 * pertinência, Σ*, Σ+, tamanho e concatenação.
 *
 * <p>Σ* e Σ+ são conjuntos infinitos. Para exibição, a enumeração recebe um
 * comprimento máximo e é limitada a {@value #LIMITE_ENUMERACAO} cadeias, para
 * não estourar a memória nem a resposta HTTP.</p>
 */
public final class Alfabeto {

    /** Teto de cadeias devolvidas em Σ* / Σ+. */
    public static final int LIMITE_ENUMERACAO = 500;

    /** Teto do comprimento pedido pelo usuário. */
    public static final int COMPRIMENTO_MAXIMO = 12;

    private final Set<Character> simbolos;

    private Alfabeto(Set<Character> simbolos) {
        this.simbolos = Collections.unmodifiableSet(simbolos);
    }

    /**
     * Lê Σ de uma descrição textual. Aceita {@code "a,b"}, {@code "a, b"} ou
     * {@code "ab"}; sem separador, cada caractere é um símbolo.
     */
    public static Alfabeto de(String descricao) {
        if (descricao == null || descricao.isBlank()) {
            throw new EntradaInvalidaException("Informe o alfabeto Σ (ex.: a,b).");
        }

        String limpa = descricao.trim();
        Set<Character> lidos = new LinkedHashSet<>();

        if (limpa.contains(",") || limpa.chars().anyMatch(Character::isWhitespace)) {
            for (String parte : limpa.split("[,\\s]+")) {
                if (parte.isEmpty()) {
                    continue;
                }
                if (parte.length() > 1) {
                    throw new EntradaInvalidaException(
                            "Cada símbolo de Σ deve ter um único caractere: '" + parte + "'.");
                }
                lidos.add(parte.charAt(0));
            }
        } else {
            for (char c : limpa.toCharArray()) {
                lidos.add(c);
            }
        }

        if (lidos.isEmpty()) {
            throw new EntradaInvalidaException("O alfabeto Σ não pode ser vazio.");
        }
        if (lidos.stream().anyMatch(Character::isWhitespace)) {
            throw new EntradaInvalidaException("Espaço em branco não pode ser símbolo de Σ.");
        }

        return new Alfabeto(lidos);
    }

    public Set<Character> simbolos() {
        return simbolos;
    }

    public int quantidade() {
        return simbolos.size();
    }

    public boolean pertence(char c) {
        return simbolos.contains(c);
    }

    public boolean pertence(String cadeia) {
        if (cadeia == null) {
            return false;
        }
        for (int i = 0; i < cadeia.length(); i++) {
            if (!pertence(cadeia.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /** Lança {@link EntradaInvalidaException} no primeiro símbolo fora de Σ. */
    public void validarCadeia(String cadeia) {
        if (cadeia == null) {
            throw new EntradaInvalidaException("Cadeia de entrada não informada.");
        }
        for (int i = 0; i < cadeia.length(); i++) {
            char c = cadeia.charAt(i);
            if (!pertence(c)) {
                throw new EntradaInvalidaException(
                        "Símbolo '" + c + "' na posição " + i
                                + " não pertence a Σ = " + formatar() + ".");
            }
        }
    }

    public int tamanho(String cadeia) {
        return cadeia == null ? 0 : cadeia.length();
    }

    /** Concatena duas cadeias de Σ (λ quando uma delas é vazia). */
    public String concatenar(String primeira, String segunda) {
        String a = primeira == null ? "" : primeira;
        String b = segunda == null ? "" : segunda;
        validarCadeia(a);
        validarCadeia(b);
        return a + b;
    }

    public List<String> estrela(int comprimentoMaximo) {
        return enumerar(0, comprimentoMaximo);
    }

    public List<String> mais(int comprimentoMaximo) {
        return enumerar(1, comprimentoMaximo);
    }

    public String formatar() {
        StringBuilder sb = new StringBuilder("{");
        boolean primeiro = true;
        for (char c : simbolos) {
            if (!primeiro) {
                sb.append(", ");
            }
            sb.append(c);
            primeiro = false;
        }
        return sb.append('}').toString();
    }

    private List<String> enumerar(int minimo, int maximo) {
        if (maximo < 0 || maximo > COMPRIMENTO_MAXIMO) {
            throw new EntradaInvalidaException(
                    "O comprimento máximo deve estar entre 0 e " + COMPRIMENTO_MAXIMO + ".");
        }
        if (maximo < minimo) {
            throw new EntradaInvalidaException(
                    "O comprimento máximo deve ser pelo menos " + minimo + ".");
        }

        long total = 0;
        for (int k = minimo; k <= maximo; k++) {
            total += potenciaLimitada(quantidade(), k);
            if (total > LIMITE_ENUMERACAO) {
                throw new EntradaInvalidaException(
                        "Σ" + (minimo == 0 ? "*" : "+") + " até o comprimento " + maximo
                                + " teria mais de " + LIMITE_ENUMERACAO
                                + " cadeias. Reduza o comprimento máximo.");
            }
        }

        List<String> resultado = new ArrayList<>();
        for (int k = minimo; k <= maximo; k++) {
            gerar("", k, resultado);
        }
        return resultado;
    }

    private void gerar(String prefixo, int restante, List<String> saida) {
        if (restante == 0) {
            saida.add(prefixo);
            return;
        }
        for (char c : simbolos) {
            gerar(prefixo + c, restante - 1, saida);
        }
    }

    private long potenciaLimitada(int base, int expoente) {
        long resultado = 1;
        for (int i = 0; i < expoente; i++) {
            resultado *= base;
            if (resultado > LIMITE_ENUMERACAO) {
                return LIMITE_ENUMERACAO + 1L;
            }
        }
        return resultado;
    }
}
