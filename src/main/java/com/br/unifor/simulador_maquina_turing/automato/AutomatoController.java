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

        Set<String> estados = parseConjunto(request.estados);
        if (estados.isEmpty()) {
            return erro(response, "É necessário informar pelo menos um estado.");
        }

        if (request.estadoInicial == null || request.estadoInicial.isBlank()) {
            return erro(response, "É necessário informar o estado inicial.");
        }
        String estadoInicial = request.estadoInicial.trim();

        Set<String> estadosFinais = parseConjunto(request.estadosFinais);

        Map<String, String> transicaoAFD = new LinkedHashMap<>();
        Map<String, List<String>> transicaoAFN = new LinkedHashMap<>();

        if (request.transicoes != null && !request.transicoes.isBlank()) {
            String[] linhas = request.transicoes.split("[\\r\\n;]+");

            for (int i = 0; i < linhas.length; i++) {
                String linha = linhas[i].trim();
                if (linha.isEmpty()) {
                    continue;
                }

                int numeroLinha = i + 1;
                String[] seta = linha.split("->", -1);
                if (seta.length != 2) {
                    return erro(response,
                            "Transição inválida na entrada " + numeroLinha + ": '" + linha
                                    + "'. Use o formato estado:simbolo -> destino.");
                }

                String[] chavePartes = seta[0].trim().split(":", -1);
                if (chavePartes.length != 2) {
                    return erro(response,
                            "Lado esquerdo inválido na entrada " + numeroLinha + ": '" + seta[0].trim()
                                    + "'. Use o formato estado:simbolo.");
                }

                String estadoAtual = chavePartes[0].trim();
                String simbolo = normalizarSimbolo(chavePartes[1].trim());
                String destinosStr = seta[1].trim();

                if (estadoAtual.isEmpty() || simbolo.isEmpty()) {
                    return erro(response,
                            "Estado de origem ou símbolo vazio na entrada " + numeroLinha + ": '" + linha + "'.");
                }
                if (destinosStr.isEmpty()) {
                    return erro(response,
                            "Estado de destino vazio na entrada " + numeroLinha + ": '" + linha + "'.");
                }

                String chave = estadoAtual + ":" + simbolo;

                if (request.afn) {
                    List<String> destinosLinha = new ArrayList<>();
                    for (String d : destinosStr.split(",")) {
                        String destino = d.trim();
                        if (!destino.isEmpty()) {
                            destinosLinha.add(destino);
                        }
                    }
                    if (destinosLinha.isEmpty()) {
                        return erro(response,
                                "Nenhum estado de destino válido na entrada " + numeroLinha + ": '" + linha + "'.");
                    }

                    List<String> existentes = transicaoAFN.computeIfAbsent(chave, k -> new ArrayList<>());
                    for (String destino : destinosLinha) {
                        if (!existentes.contains(destino)) {
                            existentes.add(destino);
                        }
                    }
                } else {
                    if (destinosStr.contains(",")) {
                        return erro(response,
                                "Transição não determinística na entrada " + numeroLinha + ": '" + linha
                                        + "'. Um AFD só permite um único estado de destino por (estado, símbolo).");
                    }

                    String destinoAnterior = transicaoAFD.get(chave);
                    if (destinoAnterior != null && !destinoAnterior.equals(destinosStr)) {
                        return erro(response,
                                "Transição duplicada/não determinística para δ(" + estadoAtual + ", " + simbolo
                                        + "): já aponta para '" + destinoAnterior + "' e recebeu '" + destinosStr + "'.");
                    }

                    transicaoAFD.put(chave, destinosStr);
                }
            }
        }

        AutomatoFormal automato = new AutomatoFormal(
                alfabeto,
                estados,
                estadoInicial,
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

        String finaisFormatados = estadosFinais.isEmpty() ? "∅" : String.join(", ", estadosFinais);
        String resumo = "Autômato " + (request.afn ? "AFN" : "AFD")
                + " | Σ=" + alfabeto.formatar()
                + " | Q={" + String.join(", ", estados) + "}"
                + " | q0=" + estadoInicial
                + " | F={" + finaisFormatados + "}";
        response.setResumoAutomato(resumo);

        return response;
    }

    private Set<String> parseConjunto(String texto) {
        Set<String> conjunto = new LinkedHashSet<>();
        if (texto != null && !texto.isBlank()) {
            for (String item : texto.split("[,\\s]+")) {
                String limpo = item.trim();
                if (!limpo.isEmpty()) {
                    conjunto.add(limpo);
                }
            }
        }
        return conjunto;
    }

    private String normalizarSimbolo(String simbolo) {
        if ("eps".equalsIgnoreCase(simbolo)) {
            return "eps";
        }
        return simbolo;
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