package com.blackjack.rules;

import com.blackjack.model.BlackjackHand;
import com.blackjack.model.BlackjackMatchState;
import com.cardframework.card.AbstractCard;
import com.cardframework.card.Card;
import com.cardframework.deck.Deck;
import com.cardframework.player.Player;
import com.cardframework.rules.DealStrategy;
import java.util.List;

/**
 * Estrategia de distribuicao inicial do Blackjack: duas cartas alternadas
 * para cada jogador que apostou nesta rodada e duas para o dealer, com a
 * segunda carta do dealer permanecendo virada para baixo.
 */
public class BlackjackDealStrategy implements DealStrategy {
    private final BlackjackMatchState matchState;

    public BlackjackDealStrategy(BlackjackMatchState matchState) {
        this.matchState = matchState;
    }

    @Override
    public void deal(Deck deck, List<Player> players) {
        List<Player> inRound = players.stream()
                .filter(player -> matchState.hasHands(player.getId()))
                .toList();
        if (inRound.isEmpty()) {
            return;
        }

        for (int i = 0; i < 2; i++) {
            for (Player player : inRound) {
                BlackjackHand hand = matchState.getHands(player.getId()).get(0);
                Card card = deck.draw();
                if (card instanceof AbstractCard ac) {
                    ac.reveal();
                }
                hand.addCard(card);
            }
            Card dealerCard = deck.draw();
            if (i == 0 && dealerCard instanceof AbstractCard ac) {
                ac.reveal();
            }
            matchState.getDealerHand().addCard(dealerCard);
        }
    }
}
