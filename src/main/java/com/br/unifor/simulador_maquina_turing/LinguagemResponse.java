package com.br.unifor.simulador_maquina_turing;

import com.br.unifor.simulador_maquina_turing.nucleo.SimboloLido;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * Resposta do Módulo 1 — Linguagens Formais.
 */
@Getter
@Setter
public class LinguagemResponse {

    /** A cadeia pertence ao alfabeto Σ. */
    private boolean valida;

    private String mensagem;

    /** Σ formatado, por exemplo "{a, b}". */
    private String alfabeto;

    private int quantidadeSimbolos;

    private String cadeia;

    private int tamanhoCadeia;

    /** Símbolos lidos da cadeia (com posição), produzidos pelo tokenizador. */
    private List<SimboloLido> simbolos;

    /** Σ* até o comprimento máximo informado. */
    private List<String> sigmaEstrela;

    /** Σ+ até o comprimento máximo informado. */
    private List<String> sigmaMais;

    private int comprimentoMaximo;

    /** Concatenação das duas cadeias, quando a segunda é informada. */
    private String concatenacao;

    /** Descrição de L, quando o usuário a define. */
    private String definicaoLinguagem;

    /** A cadeia pertence a L (null quando L não foi definida). */
    private Boolean pertenceALinguagem;

    /** Resultado legível da pertinência em L ou erro na definição de L. */
    private String mensagemLinguagem;
}
