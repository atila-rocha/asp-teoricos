package com.br.unifor.simulador_maquina_turing;

import java.util.List;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Expõe o simulador de Máquina de Turing como endpoint REST.
 * Recebe a configuração da máquina em JSON e devolve os passos da simulação.
 */
@RestController
@RequestMapping("/api")
public class SimuladorController {

    @PostMapping("/simular")
    public SimulacaoResponse simular(@RequestBody SimulacaoRequest request) {
        String cadeia = request.getCadeia() == null ? "" : request.getCadeia();

        MaquinaTuring maquina = new MaquinaTuring(
                request.getEstadoInicial(),
                request.getEstadoFinal(),
                new Fita(cadeia));

        if (request.getTransicoes() != null) {
            for (TransicaoRequest t : request.getTransicoes()) {
                if (t.getEstadoAtual() == null || t.getSimboloLido() == null
                        || t.getNovoEstado() == null || t.getSimboloEscrito() == null
                        || t.getMovimento() == null) {
                    continue; // ignora transições incompletas
                }
                maquina.adicionarTransicao(new Transicao(
                        t.getEstadoAtual(),
                        t.getSimboloLido().charAt(0),
                        t.getNovoEstado(),
                        t.getSimboloEscrito().charAt(0),
                        Character.toUpperCase(t.getMovimento().charAt(0))));
            }
        }

        List<Passo> passos = maquina.executar();

        SimulacaoResponse response = new SimulacaoResponse();
        response.setAceita(maquina.isAceita());
        response.setEstadoFinal(maquina.getEstadoAtual());
        response.setFitaFinal(maquina.getFita().conteudo());
        response.setPassos(passos);
        return response;
    }
}
