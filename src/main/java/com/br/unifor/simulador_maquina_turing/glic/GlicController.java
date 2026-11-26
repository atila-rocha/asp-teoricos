package com.br.unifor.simulador_maquina_turing.glic;

import com.br.unifor.simulador_maquina_turing.nucleo.EntradaInvalidaException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/glic")
public class GlicController {

    @PostMapping("/analisar")
    public GlicResponse analisar(@RequestBody GlicRequest request) {
        GlicResponse response = new GlicResponse();

        GlicFormal glic;
        try {
            glic = GlicFormal.de(
                    request.sigma,
                    request.variaveis,
                    request.transicoes,
                    request.simboloInicial
            );
        } catch (EntradaInvalidaException e) {
            return erro(response, e.getMessage());
        }

        GlicFormal.Result resultado = glic.analisar(request.cadeia);

        response.setAlfabeto(resultado.getAlfabeto());
        response.setPertence(resultado.isAceita());
        response.setMensagem(resultado.getMensagem());
        response.setTrace(resultado.getTrace());
        response.setResumoGramatica(resultado.getResumo());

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