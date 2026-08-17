package com.cardframework.deck;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cardframework.card.Card;
import com.cardframework.card.Rank;
import com.cardframework.card.StandardCard;
import com.cardframework.card.Suit;
import com.cardframework.exception.EmptyDeckException;
import com.cardframework.factory.StandardCardFactory;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Baralho")
class StandardDeckTest {

    private Deck deckWithThreeCards() {
        return DeckBuilder.newDeck()
                .withCard(new StandardCard(Suit.SPADES, Rank.ACE))
                .withCard(new StandardCard(Suit.HEARTS, Rank.KING))
                .withCard(new StandardCard(Suit.CLUBS, Rank.TWO))
                .shuffleStrategy(new NoShuffleStrategy())
                .build();
    }

    @Test
    @DisplayName("compra cartas do topo, na ordem de insercao")
    void drawsFromTop() {
        Deck deck = deckWithThreeCards();

        assertEquals("AS", deck.draw().getDisplayName());
        assertEquals("KH", deck.draw().getDisplayName());
        assertEquals(1, deck.size());
    }

    @Test
    @DisplayName("lanca EmptyDeckException ao comprar de baralho vazio")
    void throwsWhenEmpty() {
        Deck deck = DeckBuilder.newDeck().build();

        assertTrue(deck.isEmpty());
        assertThrows(EmptyDeckException.class, deck::draw);
        assertThrows(EmptyDeckException.class, () -> deck.draw(1));
        assertTrue(deck.peek().isEmpty());
    }

    @Test
    @DisplayName("compra em lote nao altera o baralho quando faltam cartas")
    void batchDrawIsAtomicOnValidation() {
        Deck deck = deckWithThreeCards();

        assertThrows(EmptyDeckException.class, () -> deck.draw(4));
        assertEquals(3, deck.size());
    }

    @Test
    @DisplayName("a colecao devolvida e imutavel")
    void exposesImmutableCollection() {
        Deck deck = deckWithThreeCards();
        List<Card> cards = deck.getCards();

        assertThrows(UnsupportedOperationException.class,
                () -> cards.add(new StandardCard(Suit.HEARTS, Rank.TWO)));
        assertEquals(3, deck.size());
    }

    @Test
    @DisplayName("embaralhar preserva as cartas e altera a ordem")
    void shufflePreservesCards() {
        Deck deck = DeckBuilder.newDeck()
                .withCards(new StandardCardFactory().createFullSet())
                .shuffleStrategy(new NoShuffleStrategy())
                .build();
        List<Card> before = deck.getCards();

        deck.shuffle(new RandomShuffleStrategy(123L));
        List<Card> after = deck.getCards();

        assertEquals(before.size(), after.size());
        assertTrue(after.containsAll(before));
        assertNotEquals(before, after);
    }

    @Test
    @DisplayName("insere no topo e no fundo")
    void addsToTopAndBottom() {
        Deck deck = deckWithThreeCards();
        Card newCard = new StandardCard(Suit.DIAMONDS, Rank.QUEEN);

        deck.addToTop(newCard);
        assertEquals(newCard, deck.peek().orElseThrow());

        Deck other = deckWithThreeCards();
        other.addToBottom(newCard);
        assertEquals(newCard, other.getCards().get(other.size() - 1));
    }

    @Test
    @DisplayName("rejeita carta nula")
    void rejectsNullCard() {
        Deck deck = deckWithThreeCards();

        assertThrows(IllegalArgumentException.class, () -> deck.addToTop(null));
        assertThrows(IllegalArgumentException.class, () -> deck.addToBottom(null));
        assertFalse(deck.isEmpty());
    }

    @Test
    @DisplayName("pilha de mesa empilha, consulta e esvazia")
    void cardPileBehaviour() {
        CardPile pile = new CardPile("descarte");
        assertTrue(pile.isEmpty());

        pile.push(new StandardCard(Suit.SPADES, Rank.ACE));
        pile.push(new StandardCard(Suit.HEARTS, Rank.KING));

        assertEquals("KH", pile.peek().orElseThrow().getDisplayName());
        assertEquals(2, pile.size());
        assertEquals(2, pile.drain().size());
        assertTrue(pile.isEmpty());
    }
}
