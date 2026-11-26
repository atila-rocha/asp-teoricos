package com.br.unifor.simulador_maquina_turing;

import java.util.*;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class SimuladorController {

    @PostMapping("/simular")
    public SimulacaoResponse simular(@RequestBody SimulacaoRequest request) {
        if (request.getEstadoInicial() == null || request.getEstadoInicial().isBlank()) {
            return erro("É necessário informar o estado inicial.");
        }
        if (request.getEstadoFinal() == null || request.getEstadoFinal().isBlank()) {
            return erro("É necessário informar pelo menos um estado final.");
        }

        String estadoInicial = request.getEstadoInicial().trim();
        String estadoFinal = request.getEstadoFinal().trim();
        String cadeia = request.getCadeia() == null ? "" : request.getCadeia();

        MaquinaTuring maquina = new MaquinaTuring(estadoInicial, estadoFinal, new Fita(cadeia));
        Set<String> chavesVistas = new HashSet<>();

        if (request.getTransicoes() != null) {
            for (int i = 0; i < request.getTransicoes().size(); i++) {
                TransicaoRequest t = request.getTransicoes().get(i);
                int num = i + 1;

                if (t == null || tudoVazio(t)) {
                    continue; // ignora linha completamente vazia na tabela
                }

                String estAtual = limpar(t.getEstadoAtual());
                String simbLido = limpar(t.getSimboloLido());
                String novoEst = limpar(t.getNovoEstado());
                String simbEscrito = limpar(t.getSimboloEscrito());
                String mov = limpar(t.getMovimento());

                if (estAtual.isEmpty() || simbLido.isEmpty() || novoEst.isEmpty()
                        || simbEscrito.isEmpty() || mov.isEmpty()) {
                    return erro("Transição " + num + " incompleta: preencha todos os campos.");
                }
                if (simbLido.length() != 1) {
                    return erro("Transição " + num + ": o símbolo lido deve ter exatamente 1 caractere (recebido '" + simbLido + "').");
                }
                if (simbEscrito.length() != 1) {
                    return erro("Transição " + num + ": o símbolo escrito deve ter exatamente 1 caractere (recebido '" + simbEscrito + "').");
                }

                char direcao = Character.toUpperCase(mov.charAt(0));
                if (mov.length() != 1 || (direcao != 'R' && direcao != 'L' && direcao != 'S')) {
                    return erro("Transição " + num + ": movimento inválido '" + mov + "'. Use R (direita), L (esquerda) ou S (parado).");
                }

                char lido = simbLido.charAt(0);
                char escrito = simbEscrito.charAt(0);
                String chave = estAtual + "\0" + lido;
                if (!chavesVistas.add(chave)) {
                    return erro("Transição duplicada para (" + estAtual + ", '" + lido + "') na linha " + num
                            + ". A Máquina de Turing determinística permite apenas uma transição por par.");
                }

                maquina.adicionarTransicao(new Transicao(estAtual, lido, novoEst, escrito, direcao));
            }
        }

        List<Passo> passos = maquina.executar();

        SimulacaoResponse response = new SimulacaoResponse();
        response.setAceita(maquina.isAceita());
        response.setEstadoFinal(maquina.getEstadoAtual());
        response.setFitaFinal(maquina.getFita().conteudo());
        response.setMensagem(maquina.getMensagem());
        response.setPassos(passos);
        return response;
    }

    private boolean tudoVazio(TransicaoRequest t) {
        return limpar(t.getEstadoAtual()).isEmpty()
                && limpar(t.getSimboloLido()).isEmpty()
                && limpar(t.getNovoEstado()).isEmpty()
                && limpar(t.getSimboloEscrito()).isEmpty()
                && limpar(t.getMovimento()).isEmpty();
    }

    private String limpar(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private SimulacaoResponse erro(String mensagem) {
        SimulacaoResponse response = new SimulacaoResponse();
        response.setAceita(false);
        response.setEstadoFinal("");
        response.setFitaFinal("");
        response.setMensagem(mensagem);
        response.setPassos(Collections.emptyList());
        return response;
    }
}