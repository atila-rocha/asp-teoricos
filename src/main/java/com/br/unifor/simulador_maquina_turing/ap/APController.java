package com.br.unifor.simulador_maquina_turing.ap;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ap")
public class APController {

    @PostMapping("/analisar")
    public APResponse analisar(@RequestBody APRequest request) {
        if (request == null || estaVazio(request.getEstadoInicial())) {
            return erro("Informe o estado inicial do Autômato com Pilha.");
        }

        if (request.getEstadosFinais() == null || request.getEstadosFinais().isEmpty()) {
            return erro("Informe pelo menos um estado final.");
        }

        if (estaVazio(request.getSimboloInicialPilha()) || request.getSimboloInicialPilha().trim().length() != 1) {
            return erro("O símbolo inicial da pilha deve ter exatamente 1 caractere (ex.: Z).");
        }

        if (request.getTransicoes() == null || request.getTransicoes().isEmpty()) {
            return erro("Informe pelo menos uma transição.");
        }

        List<String> finais = new ArrayList<>();
        for (String f : request.getEstadosFinais()) {
            if (!estaVazio(f)) {
                finais.add(f.trim());
            }
        }
        if (finais.isEmpty()) {
            return erro("Informe pelo menos um estado final válido.");
        }

        Set<String> chaves = new HashSet<>();
        List<TransicaoAP> transicoesValidadas = new ArrayList<>();

        for (int i = 0; i < request.getTransicoes().size(); i++) {
            TransicaoAP t = request.getTransicoes().get(i);
            int linha = i + 1;

            if (t == null || estaVazio(t.getEstadoAtual()) || estaVazio(t.getNovoEstado())) {
                return erro("Transição incompleta na linha " + linha + ": preencha estado atual e novo estado.");
            }

            String leitura = AutomatoPilha.normalizarEpsilon(t.getSimboloLido());
            String topo = AutomatoPilha.normalizarEpsilon(t.getSimboloTopo());
            String empilhar = AutomatoPilha.normalizarEpsilon(t.getSimbolosEmpilhar());

            if (leitura.length() > 1) {
                return erro("Linha " + linha + ": símbolo lido deve ter 1 caractere ou ε.");
            }
            if (topo.length() > 1) {
                return erro("Linha " + linha + ": símbolo do topo da pilha deve ter 1 caractere ou ε.");
            }

            String estadoAtual = t.getEstadoAtual().trim();
            String novoEstado = t.getNovoEstado().trim();
            String chave = estadoAtual + "|" + leitura + "|" + topo;

            if (!chaves.add(chave)) {
                return erro("Transição duplicada na linha " + linha + " para (" + estadoAtual
                        + ", " + (leitura.isEmpty() ? "ε" : leitura)
                        + ", " + (topo.isEmpty() ? "ε" : topo) + ").");
            }

            transicoesValidadas.add(new TransicaoAP(estadoAtual, leitura, topo, novoEstado, empilhar));
        }

        AutomatoPilha ap = new AutomatoPilha(
                request.getEstadoInicial().trim(),
                finais,
                request.getSimboloInicialPilha().trim(),
                transicoesValidadas
        );

        return ap.simular(request.getCadeia());
    }

    private boolean estaVazio(String s) {
        return s == null || s.trim().isEmpty();
    }

    private APResponse erro(String mensagem) {
        return new APResponse(false, mensagem, null, Collections.emptyList(), Collections.emptyList());
    }
}