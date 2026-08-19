package com.blackjack.rules;

import com.blackjack.config.BlackjackConfig;
import com.blackjack.model.BlackjackHand;
import com.blackjack.model.BlackjackMatchState;
import com.cardframework.card.AbstractCard;
import com.cardframework.card.Card;
import com.cardframework.event.GameEvent;
import com.cardframework.event.GameEventType;
import com.cardframework.match.GamePhase;
import com.cardframework.match.MatchContext;
import java.util.Map;

/**
 * Turno do dealer: revela a carta oculta e joga a estrategia obrigatoria
 * (pedir carta abaixo de 17; parar em qualquer 17, inclusive soft 17, salvo
 * se {@link BlackjackConfig#dealerHitsSoft17()} estiver ligado).
 *
 * <p>Se o dealer ja tinha Blackjack (resolvido na {@link BlackjackCheckPhase}),
 * esta fase nao faz nada alem de marcar o turno do dealer como concluido.</p>
 */
public class BlackjackDealerPhase implements GamePhase {

    @Override
    public String getName() {
        return "turno-dealer";
    }

    @Override
    public GamePhase execute(MatchContext context) {
        BlackjackMatchState state = BlackjackBettingPhase.requireState(context);
        BlackjackConfig config = BlackjackBettingPhase.requireConfig(context);
        BlackjackHand dealerHand = state.getDealerHand();

        if (!dealerHand.isBlackjack()) {
            for (Card card : dealerHand.getCards()) {
                if (card instanceof AbstractCard ac) {
                    ac.reveal();
                }
            }
            context.publish(GameEvent.of(GameEventType.CUSTOM, "Dealer revela: " + dealerHand + ".", Map.of()));

            while (shouldHit(dealerHand, config)) {
                Card card = context.getDeck().draw();
                if (card instanceof AbstractCard ac) {
                    ac.reveal();
                }
                dealerHand.addCard(card);
            }

            String outcome = dealerHand.isBust()
                    ? "Dealer estourou (BUST) com " + dealerHand.getScore() + "."
                    : "Dealer para com " + dealerHand.getScore() + ".";
            context.publish(GameEvent.of(GameEventType.CUSTOM, outcome, Map.of()));
        }

        state.setDealerPlayed(true);
        return new BlackjackSettlementPhase();
    }

    private boolean shouldHit(BlackjackHand dealerHand, BlackjackConfig config) {
        int score = dealerHand.getScore();
        if (score < 17) {
            return true;
        }
        return score == 17 && dealerHand.isSoft() && config.dealerHitsSoft17();
    }
}
