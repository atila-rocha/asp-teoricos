package com.br.unifor.simulador_maquina_turing.glic;

import com.br.unifor.simulador_maquina_turing.nucleo.Alfabeto;
import com.br.unifor.simulador_maquina_turing.nucleo.EntradaInvalidaException;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/glic")
public class GlicController {

    @PostMapping("/analisar")
    public GlicResponse analisar(@RequestBody GlicRequest request) {
        GlicResponse response = new GlicResponse();

        Alfabeto alfabeto;
        try {
            alfabeto = Alfabeto.de(request.sigma);
        } catch (EntradaInvalidaException e) {
            return erro(response, "Alfabeto inválido: " + e.getMessage());
        }
        response.setAlfabeto(alfabeto.formatar());

        Set<String> variaveis = new LinkedHashSet<>();
        if (request.variaveis != null && !request.variaveis.isBlank()) {
            for (String v : request.variaveis.split("[,\\s]+")) {
                if (!v.trim().isEmpty()) {
                    variaveis.add(v.trim());
                }
            }
        }
        if (variaveis.isEmpty()) {
            return erro(response, "É necessário informar pelo menos uma variável não-terminal.");
        }

        String sinalInicial = request.simboloInicial;
        if (sinalInicial == null || sinalInicial.isBlank()) {
            return erro(response, "É necessário informar o símbolo inicial.");
        }
        if (!variaveis.contains(sinalInicial.trim())) {
            return erro(response, "O símbolo inicial '" + sinalInicial.trim() + "' não está nas variáveis informadas.");
        }

        // Parsear produções
        Map<String, List<String>> producoes = new LinkedHashMap<>();
        if (request.transicoes != null && !request.transicoes.isBlank()) {
            String[] blocos = request.transicoes.split("[;]");
            for (String bloco : blocos) {
                bloco = bloco.trim();
                if (bloco.isEmpty()) {
                    continue;
                }
                String[] partes = bloco.split("->");
                if (partes.length < 2) {
                    continue;
                }
                String variavel = partes[0].trim();
                String[] sequencias = partes[1].split("[|]");
                List<String> lista = new ArrayList<>();
                for (String seq : sequencias) {
                    seq = seq.trim();
                    if (!seq.isEmpty()) {
                        lista.add(seq);
                    }
                }
                if (!lista.isEmpty()) {
                    producoes.computeIfAbsent(variavel, k -> new ArrayList<>()).addAll(lista);
                }
            }
        }
        if (producoes.isEmpty()) {
            return erro(response, "É necessário informar pelo menos uma produção (transição).");
        }

        // Criar o motor de análise
        GlicFormal glic = new GlicFormal(
                alfabeto,
                variaveis,
                producoes,
                sinalInicial.trim()
        );

        GlicFormal.Result resultado = glic.analisar(request.cadeia);

        response.setPertence(resultado.isAceita());
        response.setMensagem(resultado.getMensagem());
        response.setTrace(resultado.getTrace());
        StringBuilder resumo = new StringBuilder();
        resumo.append("GLC Σ=").append(alfabeto.formatar())
                .append(" V=").append(request.variaveis)
                .append(" S=").append(sinalInicial)
                .append(" P=").append(glic.formatarProducoes());
        response.setResumoGramatica(resumo.toString());

        return response;
    }

    private GlicResponse erro(GlicResponse response, String mensagem) {
        response.setPertence(false);
        response.setMensagem(mensagem);
        response.setTrace("");
        response.setResumoGramatica("");
        response.setAlfabeto("");
        return response;
    }
}