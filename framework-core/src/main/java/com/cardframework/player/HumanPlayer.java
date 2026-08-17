package com.cardframework.player;

import com.cardframework.hand.Hand;
import com.cardframework.io.InputProvider;

/**
 * Jogador controlado por uma pessoa.
 *
 * <p>Recebe uma {@link InteractiveDecisionStrategy} por padrao, mas aceita
 * qualquer {@link DecisionStrategy} - util para simular um humano em testes
 * automatizados.</p>
 */
public class HumanPlayer extends Player {

    /**
     * Cria o jogador humano perguntando as jogadas ao provedor de entrada.
     *
     * @param id            identificador unico
     * @param name          nome de exibicao
     * @param inputProvider fonte de entrada (console, roteiro ou API)
     */
    public HumanPlayer(String id, String name, InputProvider inputProvider) {
        super(id, name, new InteractiveDecisionStrategy(inputProvider));
    }

    /**
     * Cria o jogador humano com estrategia e mao especificas.
     *
     * @param id               identificador unico
     * @param name             nome de exibicao
     * @param decisionStrategy politica de decisao
     * @param hand             mao do jogador
     */
    public HumanPlayer(String id, String name, DecisionStrategy decisionStrategy, Hand hand) {
        super(id, name, decisionStrategy, hand);
    }

    @Override
    public boolean isHuman() {
        return true;
    }
}
