package com.cardframework.testgame;

import com.cardframework.action.GameAction;
import com.cardframework.action.PassAction;
import com.cardframework.action.PlayCardAction;
import com.cardframework.card.Card;
import com.cardframework.deck.DeckBuilder;
import com.cardframework.deck.NoShuffleStrategy;
import com.cardframework.factory.DeckFactory;
import com.cardframework.factory.StandardCardFactory;
import com.cardframework.match.MatchContext;
import com.cardframework.player.Player;
import com.cardframework.rules.AbstractGameRules;
import com.cardframework.rules.AllAtOnceDealStrategy;
import com.cardframework.rules.DealStrategy;
import com.cardframework.rules.FirstToEmptyHandWinCondition;
import com.cardframework.rules.WinCondition;
import java.util.ArrayList;
import java.util.List;

/**
 * Segundo jogo de teste, com regras suficientemente diferentes do
 * {@link TestWarRules} para evidenciar extensibilidade: distribuicao em bloco,
 * vitoria por esvaziar a mao e nenhuma pontuacao.
 */
public class TestRaceRules extends AbstractGameRules {

    private final int cardsPerPlayer;

    public TestRaceRules(int cardsPerPlayer) {
        this.cardsPerPlayer = cardsPerPlayer;
    }

    @Override
    public String getGameName() {
        return "Corrida de Teste";
    }

    @Override
    public DeckFactory getDeckFactory() {
        return () -> DeckBuilder.newDeck()
                .withCards(new StandardCardFactory().createFullSet())
                .shuffleStrategy(new NoShuffleStrategy())
                .build();
    }

    @Override
    public DealStrategy getDealStrategy() {
        return new AllAtOnceDealStrategy(cardsPerPlayer);
    }

    @Override
    public WinCondition getWinCondition() {
        return new FirstToEmptyHandWinCondition();
    }

    @Override
    public List<GameAction> getLegalActions(MatchContext context, Player player) {
        List<GameAction> actions = new ArrayList<>();
        for (Card card : player.getHand()) {
            actions.add(new PlayCardAction(player, card));
        }
        if (actions.isEmpty()) {
            actions.add(new PassAction(player));
        }
        return List.copyOf(actions);
    }
}
