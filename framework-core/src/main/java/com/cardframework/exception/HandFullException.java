package com.cardframework.exception;

/**
 * Lancada ao tentar adicionar uma carta a uma mao que ja atingiu seu limite
 * maximo de cartas.
 */
public class HandFullException extends CardGameException {

    private static final long serialVersionUID = 1L;

    /**
     * @param message descricao do erro
     */
    public HandFullException(String message) {
        super(message);
    }
}
