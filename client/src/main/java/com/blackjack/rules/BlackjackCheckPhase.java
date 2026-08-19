package com.blackjack.rules;

import com.blackjack.model.BlackjackHand;
import com.blackjack.model.BlackjackMatchState;
import com.blackjack.model.HandStatus;
import com.cardframework.card.AbstractCard;
import com.cardframework.card.Card;
import com.cardframework.event.GameEvent;
import com.cardframework.event.GameEventType;
import com.cardframework.match.GamePhase;
import com.cardframework.match.MatchContext;
import com.cardframework.player.Player;
import java.util.Map;

/**
 * Fase de verificacao de Blackjack natural, logo apos a distribuicao.
 *
 * <p>Se o dealer tiver Blackjack, a rodada e resolvida imediatamente para
 * todos (PUSH para quem tambem tiver Blackjack, LOSS para os demais) e
 * nenhum jogador chega a agir. Caso contrario, os jogadores com Blackjack
 * natural ja ficam com a mao resolvida (marcada pelo proprio
 * {@link BlackjackHand#addCard}) e apenas os demais seguem para os turnos.</p>
 */
public class BlackjackCheckPhase implements GamePhase {

    @Override
    public String getName() {
        return "verificacao-blackjack";
    }

    @Override
    public GamePhase execute(MatchContext context) {
        BlackjackMatchState state = BlackjackBettingPhase.requireState(context);
        BlackjackHand dealerHand = state.getDealerHand();

        if (dealerHand.isBlackjack()) {
            for (Card card : dealerHand.getCards()) {
                if (card instanceof AbstractCard ac) {
                    ac.reveal();
                }
            }
            context.publish(GameEvent.of(GameEventType.CUSTOM, "Dealer revela Blackjack!", Map.of()));

            for (Player player : context.getPlayers()) {
                for (BlackjackHand hand : state.getHands(player.getId())) {
                    hand.setStatus(hand.isBlackjack() ? HandStatus.PUSH : HandStatus.LOSS);
                }
            }
        } else {
            for (Player player : context.getPlayers()) {
                for (BlackjackHand hand : state.getHands(player.getId())) {
                    if (hand.isBlackjack()) {
                        context.publish(GameEvent.of(GameEventType.CUSTOM,
                                player.getName() + " tem Blackjack!",
                                Map.of("playerId", player.getId())));
                    }
                }
            }
        }

        return new BlackjackPlayerTurnPhase();
    }
}
