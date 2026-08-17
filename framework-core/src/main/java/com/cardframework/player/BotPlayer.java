package com.cardframework.player;

import com.cardframework.hand.Hand;

/**
 * Jogador automatizado.
 *
 * <p>Todo o comportamento vem da {@link DecisionStrategy} injetada, de modo que
 * niveis de dificuldade diferentes sao apenas estrategias diferentes, e nao
 * novas subclasses.</p>
 */
public class BotPlayer extends Player {

    /**
     * Cria um bot com decisao aleatoria.
     *
     * @param id   identificador unico
     * @param name nome de exibicao
     */
    public BotPlayer(String id, String name) {
        super(id, name, new RandomDecisionStrategy());
    }

    /**
     * Cria um bot com estrategia especifica.
     *
     * @param id               identificador unico
     * @param name             nome de exibicao
     * @param decisionStrategy politica de decisao
     */
    public BotPlayer(String id, String name, DecisionStrategy decisionStrategy) {
        super(id, name, decisionStrategy);
    }

    /**
     * Cria um bot com estrategia e mao especificas.
     *
     * @param id               identificador unico
     * @param name             nome de exibicao
     * @param decisionStrategy politica de decisao
     * @param hand             mao do jogador
     */
    public BotPlayer(String id, String name, DecisionStrategy decisionStrategy, Hand hand) {
        super(id, name, decisionStrategy, hand);
    }

    @Override
    public boolean isHuman() {
        return false;
    }
}
