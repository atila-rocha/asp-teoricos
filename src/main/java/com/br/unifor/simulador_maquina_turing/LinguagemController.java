package com.br.unifor.simulador_maquina_turing;

import com.br.unifor.simulador_maquina_turing.linguagem.LinguagemFormal;
import com.br.unifor.simulador_maquina_turing.nucleo.Alfabeto;
import com.br.unifor.simulador_maquina_turing.nucleo.EntradaInvalidaException;
import com.br.unifor.simulador_maquina_turing.nucleo.Linguagem;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Expõe o Módulo 1 — Linguagens Formais.
 *
 * <p>Valida cadeia em Σ, mede o tamanho, enumera Σ* e Σ+ até um comprimento
 * máximo e concatena duas cadeias. Usa o núcleo compartilhado
 * ({@link Alfabeto} + tokenizador), o mesmo que o scanner utiliza.</p>
 */
@RestController
@RequestMapping("/api/linguagem")
public class LinguagemController {

    private static final int COMPRIMENTO_PADRAO = 3;

    @PostMapping("/analisar")
    public LinguagemResponse analisar(@RequestBody LinguagemRequest request) {
        LinguagemResponse response = new LinguagemResponse();

        String cadeia = request.getCadeia() == null ? "" : request.getCadeia();
        int comprimentoMaximo = request.getComprimentoMaximo() == null
                ? COMPRIMENTO_PADRAO
                : request.getComprimentoMaximo();
        response.setComprimentoMaximo(comprimentoMaximo);

        Alfabeto alfabeto;
        try {
            alfabeto = Alfabeto.de(request.getSigma());
        } catch (EntradaInvalidaException e) {
            return comErro(response, e.getMessage());
        }

        response.setAlfabeto(alfabeto.formatar());
        response.setQuantidadeSimbolos(alfabeto.quantidade());
        response.setCadeia(cadeia);
        response.setTamanhoCadeia(alfabeto.tamanho(cadeia));

        LinguagemFormal linguagem = new LinguagemFormal(alfabeto);

        try {
            alfabeto.validarCadeia(cadeia);
            response.setValida(true);
            response.setMensagem(cadeia.isEmpty()
                    ? "Cadeia vazia (λ) pertence a Σ e tem tamanho 0."
                    : "Cadeia válida para Σ.");
            response.setSimbolos(linguagem.simbolos(cadeia));
        } catch (EntradaInvalidaException e) {
            response.setValida(false);
            response.setMensagem(e.getMessage());
            response.setSimbolos(List.of());
        }

        if (request.getLinguagem() != null && !request.getLinguagem().isBlank()) {
            try {
                Linguagem definida = Linguagem.de(
                        alfabeto, request.getTipoLinguagem(), request.getLinguagem());
                response.setDefinicaoLinguagem(definida.descricao());

                if (response.isValida()) {
                    boolean pertence = definida.pertence(cadeia);
                    response.setPertenceALinguagem(pertence);
                    response.setMensagemLinguagem(pertence
                            ? "A cadeia pertence a L."
                            : "A cadeia não pertence a L.");
                }
            } catch (EntradaInvalidaException e) {
                response.setMensagemLinguagem(e.getMessage());
            }
        }

        try {
            response.setSigmaEstrela(alfabeto.estrela(comprimentoMaximo));
            response.setSigmaMais(alfabeto.mais(comprimentoMaximo));
        } catch (EntradaInvalidaException e) {
            // A cadeia continua válida; apenas a enumeração de Σ*/Σ+ falhou.
            response.setMensagem(response.getMensagem() + " " + e.getMessage());
            response.setSigmaEstrela(List.of());
            response.setSigmaMais(List.of());
        }

        if (request.getOutraCadeia() != null && !request.getOutraCadeia().isBlank()) {
            try {
                response.setConcatenacao(alfabeto.concatenar(cadeia, request.getOutraCadeia()));
            } catch (EntradaInvalidaException e) {
                response.setMensagem(response.getMensagem() + " Concatenação: " + e.getMessage());
            }
        }

        return response;
    }

    private LinguagemResponse comErro(LinguagemResponse response, String mensagem) {
        response.setValida(false);
        response.setMensagem(mensagem);
        response.setSimbolos(List.of());
        response.setSigmaEstrela(List.of());
        response.setSigmaMais(List.of());
        response.setConcatenacao(null);
        response.setDefinicaoLinguagem(null);
        response.setPertenceALinguagem(null);
        response.setMensagemLinguagem(null);
        return response;
    }
}
