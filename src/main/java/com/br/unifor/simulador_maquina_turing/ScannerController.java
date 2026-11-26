package com.br.unifor.simulador_maquina_turing;

import java.util.List;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.br.unifor.simulador_maquina_turing.scanner.alfabetos.Parser;
import com.br.unifor.simulador_maquina_turing.scanner.alfabetos.Token;
import com.br.unifor.simulador_maquina_turing.scanner.exceptions.ParseException;
import com.br.unifor.simulador_maquina_turing.scanner.lexer.Lexer;

/**
 * Expõe o scanner/lexer como endpoint REST.
 * Tokeniza a expressão recebida e valida a sintaxe (S -> ID = E).
 */
@RestController
@RequestMapping("/api/scanner")
public class ScannerController {

    @PostMapping("/analisar")
    public ScannerResponse analisar(@RequestBody ScannerRequest request) {
        String entrada = request.getEntrada() == null ? "" : request.getEntrada();

        ScannerResponse response = new ScannerResponse();

        if (entrada.isBlank()) {
            response.setValida(false);
            response.setMensagem("Informe uma expressão para analisar.");
            response.setTokens(List.of());
            return response;
        }

        List<Token> tokens;
        try {
            tokens = new Lexer().tokenSize(entrada);
        } catch (IllegalArgumentException e) {
            // caracter fora do alfabeto: não há tokens para devolver
            response.setValida(false);
            response.setMensagem(e.getMessage());
            response.setTokens(List.of());
            return response;
        }

        response.setTokens(tokens);

        try {
            new Parser(tokens).parser();
            response.setValida(true);
            response.setMensagem("Expressão válida.");
        } catch (ParseException e) {
            response.setValida(false);
            response.setMensagem(e.getMessage());
        }

        return response;
    }
}
