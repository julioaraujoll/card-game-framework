package com.cardframework.exception;

/**
 * Lancada quando uma carta procurada nao existe na colecao consultada (mao,
 * pilha ou catalogo de uma fabrica).
 */
public class CardNotFoundException extends CardGameException {

    private static final long serialVersionUID = 1L;

    /**
     * @param message descricao do erro
     */
    public CardNotFoundException(String message) {
        super(message);
    }
}
