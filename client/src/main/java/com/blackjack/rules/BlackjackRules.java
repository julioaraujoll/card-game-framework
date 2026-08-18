package com.blackjack.rules;

import com.blackjack.action.*;
import com.blackjack.config.BlackjackConfig;
import com.blackjack.model.BlackjackMatchState;
import com.cardframework.action.GameAction;
import com.cardframework.factory.DeckFactory;
import com.cardframework.factory.StandardCardFactory;
import com.cardframework.factory.StandardDeckFactory;
import com.cardframework.match.MatchContext;
import com.cardframework.player.Player;
import com.cardframework.rules.AbstractGameRules;
import com.cardframework.rules.DealStrategy;
import com.cardframework.rules.WinCondition;
import java.util.ArrayList;
import java.util.List;

/**
 * Regras do jogo Blackjack.
 */
public class BlackjackRules extends AbstractGameRules {
    private final BlackjackConfig config;
    private final BlackjackMatchState matchState;

    public BlackjackRules(BlackjackConfig config, BlackjackMatchState matchState) {
        this.config = config;
        this.matchState = matchState;
    }

    @Override
    public String getGameName() {
        return "Blackjack";
    }

    @Override
    public DeckFactory getDeckFactory() {
        return new StandardDeckFactory(new StandardCardFactory());
    }

    @Override
    public DealStrategy getDealStrategy() {
        return new BlackjackDealStrategy(matchState);
    }

    @Override
    public WinCondition getWinCondition() {
        return new BlackjackWinCondition(matchState);
    }

    @Override
    public void onTurnStart(MatchContext context, Player player) {
        matchState.setCurrentPlayerId(player.getId());
    }

    @Override
    public List<GameAction> getLegalActions(MatchContext context, Player player) {
        BlackjackMatchState state = context.getState("blackjack_state", BlackjackMatchState.class).get();
        System.out.println("Verificando ações para: " + player.getName() + " - Mãos: " + state.getHands(player.getId()).size());
        
        List<GameAction> actions = new ArrayList<>();
        
        var hand = state.getCurrentHand();
        if (hand == null) {
            System.out.println("Mão atual é nula para jogador: " + player.getId());
            return actions;
        }
        
        actions.add(new HitAction(player));
        actions.add(new StandAction(player));
        
        if (config.allowDoubleDown() && hand.getCards().size() == 2) {
            actions.add(new DoubleDownAction(player));
        }
        
        if (config.maxSplits() > 0 && hand.getCards().size() == 2) {
            actions.add(new SplitAction(player));
        }
        
        return actions;
    }
}
