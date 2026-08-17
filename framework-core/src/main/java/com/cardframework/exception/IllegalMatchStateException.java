package com.cardframework.exception;

/**
 * Lancada quando uma operacao e solicitada em um momento invalido do ciclo de
 * vida da partida (por exemplo, executar um turno antes de iniciar a partida).
 */
public class IllegalMatchStateException extends CardGameException {

    private static final long serialVersionUID = 1L;

    /**
     * @param message descricao do erro
     */
    public IllegalMatchStateException(String message) {
        super(message);
    }
}
