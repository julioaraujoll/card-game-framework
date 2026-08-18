package com.blackjack.action;

import com.blackjack.model.BlackjackHand;
import com.blackjack.model.BlackjackMatchState;
import com.cardframework.match.MatchContext;
import com.cardframework.player.Player;

/**
 * Acao de realizar uma aposta inicial.
 */
public class BetAction extends AbstractBlackjackAction {
    private final int amount;

    public BetAction(Player actor, int amount) {
        super("Apostar " + amount, actor);
        this.amount = amount;
    }

    @Override
    protected void doExecute(MatchContext context) {
        BlackjackMatchState state = getBlackjackState(context);
        Player actor = getActor();
        state.removeChips(actor.getId(), amount);
        state.addHand(actor.getId(), new BlackjackHand(amount));
        
        state.setBettingPhase(false); // <--- Adicionado
    }
}
