package com.cardframework.exception;

/**
 * Lancada quando um jogador tenta executar uma jogada ilegal para o estado
 * atual da partida.
 */
public class InvalidMoveException extends CardGameException {

    private static final long serialVersionUID = 1L;

    /**
     * @param message descricao do erro
     */
    public InvalidMoveException(String message) {
        super(message);
    }
}
