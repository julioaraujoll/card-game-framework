package com.blackjack.action;

import com.blackjack.model.BlackjackHand;
import com.blackjack.model.BlackjackMatchState;
import com.cardframework.event.GameEvent;
import com.cardframework.event.GameEventType;
import com.cardframework.match.MatchContext;
import com.cardframework.player.Player;
import java.util.Map;

/**
 * Acao de realizar a aposta inicial de uma mao.
 */
public class BetAction extends AbstractBlackjackAction {
    private final int amount;

    public BetAction(Player actor, int amount) {
        super("Apostar " + amount, actor);
        this.amount = amount;
    }

    public int getAmount() {
        return amount;
    }

    @Override
    public boolean isLegal(MatchContext context) {
        return amount > 0 && getBlackjackState(context).getBankroll(getActor().getId()) >= amount;
    }

    @Override
    protected void doExecute(MatchContext context) {
        BlackjackMatchState state = getBlackjackState(context);
        Player actor = getActor();
        state.removeChips(actor.getId(), amount);
        state.addHand(actor.getId(), new BlackjackHand(amount));
        context.publish(GameEvent.of(GameEventType.CUSTOM,
                actor.getName() + " apostou " + amount + ".",
                Map.of("playerId", actor.getId(), "amount", amount)));
    }
}
