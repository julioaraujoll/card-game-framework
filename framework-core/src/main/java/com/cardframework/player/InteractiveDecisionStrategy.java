package com.cardframework.player;

import com.cardframework.action.GameAction;
import com.cardframework.io.InputProvider;
import com.cardframework.match.MatchContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Estrategia que consulta uma pessoa atraves de um {@link InputProvider}.
 *
 * <p>Como a fonte de entrada e abstrata, o mesmo jogador humano funciona em
 * console, em teste automatizado (roteiro) e atras da API REST, sem nenhuma
 * alteracao no jogo.</p>
 */
public class InteractiveDecisionStrategy implements DecisionStrategy {

    private final InputProvider inputProvider;

    /**
     * @param inputProvider fonte de entrada das decisoes
     * @throws NullPointerException se o provedor for nulo
     */
    public InteractiveDecisionStrategy(InputProvider inputProvider) {
        this.inputProvider = Objects.requireNonNull(inputProvider,
                "O jogador humano precisa de uma fonte de entrada.");
    }

    @Override
    public GameAction decide(MatchContext context, Player player, List<GameAction> legalActions) {
        List<String> options = new ArrayList<>(legalActions.size());
        for (GameAction action : legalActions) {
            options.add(action.getDescription());
        }
        int index = inputProvider.chooseIndex(player.getName() + ", escolha sua jogada:", options);
        return legalActions.get(index);
    }

    @Override
    public String getName() {
        return "interativa";
    }
}
