package com.br.unifor.simulador_maquina_turing.linguagem;

import com.br.unifor.simulador_maquina_turing.nucleo.Alfabeto;
import com.br.unifor.simulador_maquina_turing.nucleo.RegraToken;
import com.br.unifor.simulador_maquina_turing.nucleo.SimboloLido;
import com.br.unifor.simulador_maquina_turing.nucleo.Tokenizador;

import java.util.List;

/**
 * Módulo 1 — Linguagens Formais.
 *
 * <p>Não reimplementa leitura de cadeia: usa o {@link Tokenizador} do núcleo com
 * uma regra {@code SIMBOLO} que aceita exatamente os caracteres de Σ. Assim, o
 * mesmo motor léxico do scanner serve para separar a cadeia em símbolos e
 * apontar a posição de um caractere inválido.</p>
 */
public final class LinguagemFormal {

    private final Alfabeto alfabeto;

    public LinguagemFormal(Alfabeto alfabeto) {
        this.alfabeto = alfabeto;
    }

    public Alfabeto alfabeto() {
        return alfabeto;
    }

    /** Separa a cadeia em símbolos de Σ (um token por caractere). */
    public List<SimboloLido> simbolos(String cadeia) {
        Tokenizador leitor = new Tokenizador(
                List.of(RegraToken.deUmCaractere("SIMBOLO", c -> alfabeto.pertence((char) c))),
                false,
                false);
        return leitor.tokenizar(cadeia);
    }

    public boolean pertence(String cadeia) {
        return alfabeto.pertence(cadeia);
    }

    public int tamanho(String cadeia) {
        return alfabeto.tamanho(cadeia);
    }
}
