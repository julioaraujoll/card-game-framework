package com.cardframework.exception;

/**
 * Lancada quando se tenta comprar uma carta de um baralho vazio.
 *
 * <p>Cabe as regras do jogo decidir como reagir: alguns jogos reembaralham a
 * pilha de descarte, outros encerram a partida.</p>
 */
public class EmptyDeckException extends CardGameException {

    private static final long serialVersionUID = 1L;

    /**
     * @param message descricao do erro
     */
    public EmptyDeckException(String message) {
        super(message);
    }
}
