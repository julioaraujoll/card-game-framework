package com.blackjack.model;

import com.cardframework.card.Card;
import com.cardframework.card.Rank;
import com.cardframework.card.StandardCard;
import java.util.ArrayList;
import java.util.List;

/**
 * Encapsula uma mao de Blackjack, incluindo suas cartas, aposta e estado.
 * Especialista na informacao de calculo de pontuacao de Blackjack.
 */
public class BlackjackHand {
    private final List<Card> cards = new ArrayList<>();
    private int bet;
    private HandStatus status = HandStatus.ACTIVE;
    private boolean doubled = false;
    private boolean fromSplit = false;

    public BlackjackHand() {
        this(0);
    }

    public BlackjackHand(int bet) {
        this.bet = bet;
    }

    public void addCard(Card card) {
        cards.add(card);
        updateStatus();
    }

    public List<Card> getCards() {
        return List.copyOf(cards);
    }

    public int getBet() {
        return bet;
    }

    public void setBet(int bet) {
        this.bet = bet;
    }

    public HandStatus getStatus() {
        return status;
    }

    public void setStatus(HandStatus status) {
        this.status = status;
    }

    public boolean isDoubled() {
        return doubled;
    }

    public void setDoubled(boolean doubled) {
        this.doubled = doubled;
    }

    public boolean isFromSplit() {
        return fromSplit;
    }

    public void setFromSplit(boolean fromSplit) {
        this.fromSplit = fromSplit;
    }

    /**
     * Calcula a pontuacao da mao seguindo as regras de Blackjack (As = 1 ou 11).
     * @return A melhor pontuacao possivel sem estourar 21.
     */
    public int getScore() {
        int total = 0;
        int aces = 0;

        for (Card card : cards) {
            if (card instanceof StandardCard sc) {
                Rank rank = sc.getRank();
                if (rank == Rank.ACE) {
                    aces++;
                    total += 1;
                } else if (rank == Rank.JACK || rank == Rank.QUEEN || rank == Rank.KING) {
                    total += 10;
                } else {
                    total += rank.getDefaultValue();
                }
            }
        }

        for (int i = 0; i < aces; i++) {
            if (total + 10 <= 21) {
                total += 10;
            }
        }

        return total;
    }

    public boolean isSoft() {
        int total = 0;
        int aces = 0;
        for (Card card : cards) {
            if (card instanceof StandardCard sc) {
                Rank rank = sc.getRank();
                if (rank == Rank.ACE) {
                    aces++;
                    total += 1;
                } else if (rank == Rank.JACK || rank == Rank.QUEEN || rank == Rank.KING) {
                    total += 10;
                } else {
                    total += rank.getDefaultValue();
                }
            }
        }
        for (int i = 0; i < aces; i++) {
            if (total + 10 <= 21) {
                return true;
            }
        }
        return false;
    }

    public boolean isBlackjack() {
        return cards.size() == 2 && getScore() == 21 && !fromSplit;
    }

    public boolean isBust() {
        return getScore() > 21;
    }

    private void updateStatus() {
        if (isBust()) {
            status = HandStatus.BUST;
        } else if (getScore() == 21) {
            status = isBlackjack() ? HandStatus.BLACKJACK : HandStatus.ACTIVE;
        }
    }

    @Override
    public String toString() {
        return cards + " (Score: " + getScore() + (isSoft() ? " soft" : "") + ")";
    }
}
