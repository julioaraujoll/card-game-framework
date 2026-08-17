package com.cardframework.exception;

/**
 * Lancada quando as regras de um jogo concreto estao mal configuradas, por
 * exemplo: fabrica que nao produz cartas, ausencia de acoes legais para o
 * jogador da vez ou estrategia obrigatoria nao informada.
 */
public class RuleConfigurationException extends CardGameException {

    private static final long serialVersionUID = 1L;

    /**
     * @param message descricao do erro
     */
    public RuleConfigurationException(String message) {
        super(message);
    }
}
