package com.blackjack.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cardframework.card.Rank;
import com.cardframework.card.StandardCard;
import com.cardframework.card.Suit;
import org.junit.jupiter.api.Test;

/**
 * Casos de pontuacao e deteccao de Blackjack exigidos em
 * docs/BLACKJACK-RULES.md, secoes 34.1 e 34.2.
 */
class BlackjackHandTest {

    private static StandardCard card(Rank rank) {
        return new StandardCard(Suit.SPADES, rank);
    }

    @Test
    void aceCountsAsElevenWhenItFits() {
        BlackjackHand hand = new BlackjackHand();
        hand.addCard(card(Rank.ACE));
        hand.addCard(card(Rank.NINE));
        assertEquals(20, hand.getScore());
        assertTrue(hand.isSoft());
    }

    @Test
    void aceDropsToOneToAvoidBust() {
        BlackjackHand hand = new BlackjackHand();
        hand.addCard(card(Rank.ACE));
        hand.addCard(card(Rank.NINE));
        hand.addCard(card(Rank.FIVE));
        assertEquals(15, hand.getScore());
        assertFalse(hand.isSoft());
    }

    @Test
    void twoAcesPlusNineIsTwentyOne() {
        BlackjackHand hand = new BlackjackHand();
        hand.addCard(card(Rank.ACE));
        hand.addCard(card(Rank.ACE));
        hand.addCard(card(Rank.NINE));
        assertEquals(21, hand.getScore());
    }

    @Test
    void twoAcesPlusTwoNinesIsTwenty() {
        BlackjackHand hand = new BlackjackHand();
        hand.addCard(card(Rank.ACE));
        hand.addCard(card(Rank.ACE));
        hand.addCard(card(Rank.NINE));
        hand.addCard(card(Rank.NINE));
        assertEquals(20, hand.getScore());
    }

    @Test
    void kingQueenTwoIsBust() {
        BlackjackHand hand = new BlackjackHand();
        hand.addCard(card(Rank.KING));
        hand.addCard(card(Rank.QUEEN));
        hand.addCard(card(Rank.TWO));
        assertEquals(22, hand.getScore());
        assertTrue(hand.isBust());
        assertEquals(HandStatus.BUST, hand.getStatus());
    }

    @Test
    void aceAndTenRanksAreNaturalBlackjack() {
        assertTrue(handOf(Rank.ACE, Rank.KING).isBlackjack());
        assertTrue(handOf(Rank.ACE, Rank.QUEEN).isBlackjack());
        assertTrue(handOf(Rank.ACE, Rank.TEN).isBlackjack());
    }

    @Test
    void twentyOneWithThreeCardsIsNotNaturalBlackjack() {
        BlackjackHand hand = new BlackjackHand();
        hand.addCard(card(Rank.SEVEN));
        hand.addCard(card(Rank.SEVEN));
        hand.addCard(card(Rank.SEVEN));
        assertEquals(21, hand.getScore());
        assertFalse(hand.isBlackjack());
        assertEquals(HandStatus.STOOD, hand.getStatus());
    }

    @Test
    void handFromSplitReachingTwentyOneIsNotBlackjack() {
        BlackjackHand hand = new BlackjackHand();
        hand.setFromSplit(true);
        hand.addCard(card(Rank.ACE));
        hand.addCard(card(Rank.KING));
        assertEquals(21, hand.getScore());
        assertFalse(hand.isBlackjack());
        assertEquals(HandStatus.STOOD, hand.getStatus());
    }

    private static BlackjackHand handOf(Rank a, Rank b) {
        BlackjackHand hand = new BlackjackHand();
        hand.addCard(card(a));
        hand.addCard(card(b));
        return hand;
    }
}
