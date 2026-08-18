package com.blackjack.action;

import com.blackjack.model.BlackjackHand;
import com.blackjack.model.BlackjackMatchState;
import com.cardframework.card.AbstractCard;
import com.cardframework.card.Card;
import com.cardframework.match.MatchContext;
import com.cardframework.player.Player;

/**
 * Acao de dividir uma mao em duas (SPLIT).
 */
public class SplitAction extends AbstractBlackjackAction {

    public SplitAction(Player actor) {
        super("Dividir (Split)", actor);
    }

    @Override
    protected void doExecute(MatchContext context) {
        BlackjackMatchState state = getBlackjackState(context);
        BlackjackHand currentHand = state.getCurrentHand();
        Player actor = getActor();
        
        Card card1 = currentHand.getCards().get(0);
        Card card2 = currentHand.getCards().get(1);
        
        state.removeChips(actor.getId(), currentHand.getBet());
        
        BlackjackHand hand1 = new BlackjackHand(currentHand.getBet());
        hand1.addCard(card1);
        Card draw1 = context.getDeck().draw();
        if (draw1 instanceof AbstractCard ac) ac.reveal();
        hand1.addCard(draw1);
        hand1.setFromSplit(true);
        
        BlackjackHand hand2 = new BlackjackHand(currentHand.getBet());
        hand2.addCard(card2);
        Card draw2 = context.getDeck().draw();
        if (draw2 instanceof AbstractCard ac) ac.reveal();
        hand2.addCard(draw2);
        hand2.setFromSplit(true);
        
        state.getHands(actor.getId()).remove(currentHand);
        state.addHand(actor.getId(), hand1);
        state.addHand(actor.getId(), hand2);
    }
}
