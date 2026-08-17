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
import com.cardframework.rules.DealStrategy;
import com.cardframework.rules.HighestScoreWinCondition;
import com.cardframework.rules.RoundRobinDealStrategy;
import com.cardframework.rules.WinCondition;
import java.util.ArrayList;
import java.util.List;

/**
 * Jogo minimo usado apenas nos testes: cada jogador joga uma carta por turno e
 * marca pontos iguais ao valor da carta. Existe para provar que o framework
 * conduz uma partida completa sem conhecer o jogo.
 *
 * <p>O baralho nao e embaralhado, tornando a partida deterministica.</p>
 */
public class TestWarRules extends AbstractGameRules {

    private final int cardsPerPlayer;
    private final int totalTurns;

    public TestWarRules(int cardsPerPlayer, int totalTurns) {
        this.cardsPerPlayer = cardsPerPlayer;
        this.totalTurns = totalTurns;
    }

    @Override
    public String getGameName() {
        return "Guerra de Teste";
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
        return new RoundRobinDealStrategy(cardsPerPlayer);
    }

    @Override
    public WinCondition getWinCondition() {
        return HighestScoreWinCondition.afterTurns(totalTurns);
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

    @Override
    public void onTurnEnd(MatchContext context, Player player) {
        context.getDiscardPile().peek().ifPresent(card -> {
            Object value = card.getAttributes().get("value");
            if (value instanceof Integer points) {
                player.addScore(points);
            }
        });
    }
}
