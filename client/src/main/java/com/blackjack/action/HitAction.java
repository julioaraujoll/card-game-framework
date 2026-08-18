package com.blackjack.action;

import com.blackjack.model.BlackjackHand;
import com.blackjack.model.BlackjackMatchState;
import com.cardframework.card.AbstractCard;
import com.cardframework.card.Card;
import com.cardframework.match.MatchContext;
import com.cardframework.player.Player;

/**
 * Acao de pedir mais uma carta (HIT).
 */
public class HitAction extends AbstractBlackjackAction {

    public HitAction(Player actor) {
        super("Pedir Carta (Hit)", actor);
    }

    @Override
    protected void doExecute(MatchContext context) {
        BlackjackMatchState state = getBlackjackState(context);
        BlackjackHand currentHand = state.getCurrentHand();
        
        Card card = context.getDeck().draw();
        if (card instanceof AbstractCard ac) {
            ac.reveal();
        }
        currentHand.addCard(card);
    }
}
