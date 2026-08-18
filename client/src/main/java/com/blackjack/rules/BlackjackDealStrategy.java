package com.blackjack.rules;

import com.cardframework.deck.Deck;
import com.cardframework.player.Player;
import com.cardframework.rules.DealStrategy;
import com.blackjack.model.BlackjackMatchState;
import com.blackjack.model.BlackjackHand;
import com.cardframework.card.AbstractCard;
import com.cardframework.card.Card;
import java.util.List;

/**
 * Estrategia de distribuicao inicial para Blackjack: 2 cartas para cada.
 */
public class BlackjackDealStrategy implements DealStrategy {
    private final BlackjackMatchState matchState;

    public BlackjackDealStrategy(BlackjackMatchState matchState) {
        this.matchState = matchState;
    }

    @Override
    public void deal(Deck deck, List<Player> players) {
        for (int i = 0; i < 2; i++) {
            for (Player player : players) {
                System.out.println("Distribuindo para jogador: " + player.getId() + " - " + player.getName());
                List<BlackjackHand> hands = matchState.getHands(player.getId());
                if (hands == null) {
                    throw new IllegalStateException("Mãos não encontradas para o jogador: " + player.getId());
                }
                Card card = deck.draw();
                if (card instanceof AbstractCard ac) ac.reveal();
                hands.get(0).addCard(card);
            }
            Card dealerCard = deck.draw();
            if (i == 0 && dealerCard instanceof AbstractCard ac) ac.reveal();
            matchState.getDealerHand().addCard(dealerCard);
        }
    }
}
