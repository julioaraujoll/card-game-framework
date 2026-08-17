package com.cardframework.exception;

/**
 * Excecao base de toda a hierarquia de erros do framework.
 *
 * <p>Todas as excecoes lancadas pelo nucleo derivam desta classe, o que permite
 * que uma aplicacao cliente (jogo de console, camada REST, etc.) capture apenas
 * {@code CardGameException} para tratar qualquer falha de dominio.</p>
 *
 * <p>E uma excecao nao verificada (unchecked) porque representa violacao de
 * regra de negocio/uso incorreto da API publica, e nao falha recuperavel de
 * infraestrutura.</p>
 */
public class CardGameException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Cria a excecao com uma mensagem descritiva.
     *
     * @param message descricao do erro
     */
    public CardGameException(String message) {
        super(message);
    }

    /**
     * Cria a excecao com mensagem e causa raiz.
     *
     * @param message descricao do erro
     * @param cause   causa original
     */
    public CardGameException(String message, Throwable cause) {
        super(message, cause);
    }
}
