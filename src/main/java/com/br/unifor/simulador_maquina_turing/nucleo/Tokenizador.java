package com.br.unifor.simulador_maquina_turing.nucleo;

import java.util.ArrayList;
import java.util.List;

/**
 * Tokenizador genérico: percorre a entrada com {@link LeitorCaracteres} e
 * aplica uma lista de {@link RegraToken} em ordem, com leitura gulosa.
 *
 * <p>É o motor que antes vivia dentro de {@code Lexer}. Agora a "gramática
 * léxica" é um dado (a lista de regras), então cada modelo pode declarar o seu
 * próprio alfabeto sem reescrever o laço de leitura:</p>
 *
 * <ul>
 *   <li>scanner/lexer: regras ID, NUM, ASSIGN, ...;</li>
 *   <li>linguagens formais: uma regra {@code SIMBOLO} por caractere de Σ;</li>
 *   <li>AFD/AP/MT: regras sobre os símbolos da fita.</li>
 * </ul>
 */
public final class Tokenizador {

    private final List<RegraToken> regras;
    private final boolean ignorarEspacos;
    private final boolean marcadorDeFim;

    public Tokenizador(List<RegraToken> regras) {
        this(regras, true, true);
    }

    public Tokenizador(List<RegraToken> regras, boolean ignorarEspacos, boolean marcadorDeFim) {
        this.regras = List.copyOf(regras);
        this.ignorarEspacos = ignorarEspacos;
        this.marcadorDeFim = marcadorDeFim;
    }

    public List<SimboloLido> tokenizar(String entrada) {
        LeitorCaracteres leitor = new LeitorCaracteres(entrada);
        List<SimboloLido> simbolos = new ArrayList<>();

        while (leitor.temMais()) {
            char atual = leitor.atual();

            if (ignorarEspacos && Character.isWhitespace(atual)) {
                leitor.avancar();
                continue;
            }

            RegraToken regra = regraPara(atual);
            if (regra == null) {
                throw new EntradaInvalidaException(
                        "Caracter invalido: " + atual + " na posição " + leitor.posicao());
            }

            int inicio = leitor.posicao();
            StringBuilder lexema = new StringBuilder();
            lexema.append(leitor.avancar());

            while (leitor.temMais() && regra.continuaCom(leitor.atual())) {
                lexema.append(leitor.avancar());
            }

            simbolos.add(new SimboloLido(regra.classe(), lexema.toString(), inicio));
        }

        if (marcadorDeFim) {
            simbolos.add(new SimboloLido("EOF", "", leitor.comprimento()));
        }
        return simbolos;
    }

    private RegraToken regraPara(char c) {
        for (RegraToken regra : regras) {
            if (regra.iniciaCom(c)) {
                return regra;
            }
        }
        return null;
    }
}
