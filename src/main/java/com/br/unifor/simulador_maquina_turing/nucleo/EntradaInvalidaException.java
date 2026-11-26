package com.br.unifor.simulador_maquina_turing.nucleo;

/**
 * Erro de entrada compartilhado por todos os modelos computacionais.
 *
 * <p>Estende {@link IllegalArgumentException} de propósito: os controllers já
 * capturavam essa exceção antes da extração do núcleo, então o contrato HTTP
 * existente continua válido.</p>
 */
public class EntradaInvalidaException extends IllegalArgumentException {

    public EntradaInvalidaException(String mensagem) {
        super(mensagem);
    }
}
