package com.br.unifor.simulador_maquina_turing.automato;

import com.br.unifor.simulador_maquina_turing.nucleo.Alfabeto;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/automato")
public class AutomatoController {

    @PostMapping("/analisar")
    public AutomatoResponse analisar(@RequestBody AutomatoRequest request) {
        AutomatoResponse response = new AutomatoResponse();

        Alfabeto alfabeto;
        try {
            alfabeto = Alfabeto.de(request.sigma);
        } catch (Exception e) {
            return erro(response, "Alfabeto inválido: " + e.getMessage());
        }
        response.setAlfabeto(alfabeto.formatar());

        Set<String> estados = new HashSet<>();
        if (request.estados != null && !request.estados.isBlank()) {
            for (String s : request.estados.split("[,\\s]+")) {
                if (!s.trim().isEmpty()) {
                    estados.add(s.trim());
                }
            }
        }
        if (estados.isEmpty()) {
            return erro(response, "É necessário informar pelo menos um estado.");
        }

        Set<String> estadosFinais = new HashSet<>();
        if (request.estadosFinais != null && !request.estadosFinais.isBlank()) {
            for (String s : request.estadosFinais.split("[,\\s]+")) {
                if (!s.trim().isEmpty()) {
                    estadosFinais.add(s.trim());
                }
            }
        }

        Map<String, String> transicaoAFD = new HashMap<>();
        Map<String, List<String>> transicaoAFN = new HashMap<>();

        if (request.transicoes != null && !request.transicoes.isBlank()) {
            for (String linha : request.transicoes.split("[\\n;]")) {
                linha = linha.trim();
                if (linha.isEmpty()) {
                    continue;
                }
                String[] seta = linha.split("->");
                if (seta.length < 2) {
                    continue;
                }
                String chave = seta[0].trim();
                String[] chavePartes = chave.split(":");
                if (chavePartes.length < 2) {
                    continue;
                }
                String estadoAtual = chavePartes[0].trim();
                String simbolo = chavePartes[1].trim();
                String destinosStr = seta[1].trim();

                if (request.afn) {
                    String[] destinos = destinosStr.split(",");
                    List<String> lista = new ArrayList<>();
                    for (String d : destinos) {
                        if (!d.trim().isEmpty()) {
                            lista.add(d.trim());
                        }
                    }
                    if (!lista.isEmpty()) {
                        transicaoAFN.computeIfAbsent(estadoAtual + ":" + simbolo, k -> new ArrayList<>()).addAll(lista);
                    }
                } else {
                    transicaoAFD.put(estadoAtual + ":" + simbolo, destinosStr);
                }
            }
        }

        AutomatoFormal automato = new AutomatoFormal(
                alfabeto,
                estados,
                request.estadoInicial,
                estadosFinais,
                transicaoAFD,
                transicaoAFN,
                request.afn
        );

        String cadeia = request.cadeia == null ? "" : request.cadeia;
        AutomatoFormal.Result resultado = automato.analisar(cadeia);

        response.setAceita(resultado.isAceita());
        response.setMensagem(resultado.getMensagem());
        response.setTrace(resultado.getTrace());

        StringBuilder resumo = new StringBuilder();
        resumo.append("Autômato ").append(request.afn ? "AFN" : "AFD")
                .append(" Σ=").append(alfabeto.formatar())
                .append(" estados=").append(request.estados)
                .append(" inicial=").append(request.estadoInicial)
                .append(" finais=").append(request.estadosFinais);
        response.setResumoAutomato(resumo.toString());

        return response;
    }

    private AutomatoResponse erro(AutomatoResponse response, String mensagem) {
        response.setAceita(false);
        response.setMensagem(mensagem);
        response.setTrace("");
        response.setResumoAutomato("");
        response.setAlfabeto("");
        return response;
    }
}