package com.cardframework.hand;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cardframework.card.Card;
import com.cardframework.card.CardComparators;
import com.cardframework.card.Rank;
import com.cardframework.card.StandardCard;
import com.cardframework.card.Suit;
import com.cardframework.exception.CardNotFoundException;
import com.cardframework.exception.HandFullException;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Mao de cartas")
class HandTest {

    private final Card ace = new StandardCard(Suit.SPADES, Rank.ACE);
    private final Card two = new StandardCard(Suit.HEARTS, Rank.TWO);

    @Test
    @DisplayName("adiciona e remove cartas")
    void addsAndRemoves() {
        Hand hand = new Hand();
        hand.add(ace);
        hand.add(two);

        assertEquals(2, hand.size());
        assertTrue(hand.contains(ace));

        assertEquals(ace, hand.remove(ace));
        assertEquals(1, hand.size());
        assertFalse(hand.contains(ace));
    }

    @Test
    @DisplayName("lanca CardNotFoundException ao remover carta ausente")
    void throwsWhenCardIsAbsent() {
        Hand hand = new Hand();
        hand.add(two);

        assertThrows(CardNotFoundException.class, () -> hand.remove(ace));
        assertThrows(CardNotFoundException.class, () -> hand.removeById("INEXISTENTE"));
    }

    @Test
    @DisplayName("respeita o limite maximo de cartas")
    void respectsMaxSize() {
        Hand hand = new Hand(1);
        hand.add(ace);

        assertTrue(hand.isFull());
        assertThrows(HandFullException.class, () -> hand.add(two));
        assertEquals(1, hand.size());
    }

    @Test
    @DisplayName("rejeita tamanho maximo invalido e carta nula")
    void rejectsInvalidArguments() {
        assertThrows(IllegalArgumentException.class, () -> new Hand(0));
        assertThrows(IllegalArgumentException.class, () -> new Hand().add(null));
    }

    @Test
    @DisplayName("a colecao devolvida e imutavel")
    void exposesImmutableCollection() {
        Hand hand = new Hand();
        hand.add(ace);
        List<Card> cards = hand.getCards();

        assertThrows(UnsupportedOperationException.class, () -> cards.add(two));
        assertEquals(1, hand.size());
    }

    @Test
    @DisplayName("ordena pelo comparador informado")
    void sortsWithComparator() {
        Hand hand = new Hand();
        hand.add(ace);
        hand.add(two);

        hand.sort(CardComparators.byValue());

        assertEquals(two, hand.get(0));
        assertEquals(ace, hand.get(1));
    }

    @Test
    @DisplayName("limpar esvazia a mao")
    void clearsHand() {
        Hand hand = new Hand();
        hand.addAll(List.of(ace, two));

        hand.clear();

        assertTrue(hand.isEmpty());
    }
}
