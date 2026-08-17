package com.cardframework.exception;

/**
 * Lancada quando a quantidade de jogadores informada nao respeita os limites
 * declarados pelas regras do jogo.
 */
public class InvalidPlayerCountException extends CardGameException {

    private static final long serialVersionUID = 1L;

    /**
     * @param message descricao do erro
     */
    public InvalidPlayerCountException(String message) {
        super(message);
    }
}
