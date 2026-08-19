package com.blackjack.action;

import com.blackjack.model.BlackjackHand;
import com.blackjack.model.BlackjackMatchState;
import com.blackjack.model.HandStatus;
import com.cardframework.card.AbstractCard;
import com.cardframework.card.Card;
import com.cardframework.event.GameEvent;
import com.cardframework.event.GameEventType;
import com.cardframework.match.MatchContext;
import com.cardframework.player.Player;
import java.util.List;
import java.util.Map;

/**
 * Acao de dividir uma mao inicial em duas (SPLIT).
 *
 * <p>Permitido uma unica vez por mao: as duas maos resultantes sao marcadas
 * como {@link BlackjackHand#isFromSplit() fromSplit}, o que impede um novo
 * SPLIT sobre elas (nao ha RESPLIT nesta implementacao).</p>
 */
public class SplitAction extends AbstractBlackjackAction {

    private final boolean allowHitOnAces;

    public SplitAction(Player actor, boolean allowHitOnAces) {
        super("Dividir (Split)", actor);
        this.allowHitOnAces = allowHitOnAces;
    }

    @Override
    public boolean isLegal(MatchContext context) {
        BlackjackHand hand = getBlackjackState(context).getCurrentHand();
        if (hand == null || hand.getStatus() != HandStatus.ACTIVE || hand.isFromSplit()) {
            return false;
        }
        List<Card> cards = hand.getCards();
        if (cards.size() != 2) {
            return false;
        }
        boolean sameValue = BlackjackHand.blackjackValueOf(cards.get(0)) == BlackjackHand.blackjackValueOf(cards.get(1));
        return sameValue && getBlackjackState(context).getBankroll(getActor().getId()) >= hand.getBet();
    }

    @Override
    protected void doExecute(MatchContext context) {
        BlackjackMatchState state = getBlackjackState(context);
        BlackjackHand original = state.getCurrentHand();
        Player actor = getActor();

        List<Card> cards = original.getCards();
        Card card1 = cards.get(0);
        Card card2 = cards.get(1);
        boolean aceSplit = BlackjackHand.blackjackValueOf(card1) == 11;

        state.removeChips(actor.getId(), original.getBet());

        BlackjackHand hand1 = new BlackjackHand(original.getBet());
        hand1.setFromSplit(true);
        hand1.addCard(card1);
        hand1.addCard(drawRevealed(context));

        BlackjackHand hand2 = new BlackjackHand(original.getBet());
        hand2.setFromSplit(true);
        hand2.addCard(card2);
        hand2.addCard(drawRevealed(context));

        if (aceSplit && !allowHitOnAces) {
            hand1.forceStand();
            hand2.forceStand();
        }

        state.splitHand(actor.getId(), original, hand1, hand2);
        context.publish(GameEvent.of(GameEventType.CUSTOM,
                actor.getName() + " dividiu a mao: " + hand1 + " / " + hand2 + ".",
                Map.of("playerId", actor.getId())));
    }

    private Card drawRevealed(MatchContext context) {
        Card card = context.getDeck().draw();
        if (card instanceof AbstractCard ac) {
            ac.reveal();
        }
        return card;
    }
}
