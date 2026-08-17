package com.cardframework.factory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cardframework.card.Card;
import com.cardframework.card.Rank;
import com.cardframework.card.StandardCard;
import com.cardframework.card.Suit;
import com.cardframework.deck.Deck;
import com.cardframework.exception.CardNotFoundException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Fabrica de cartas (padrao Factory)")
class StandardCardFactoryTest {

    @Test
    @DisplayName("cria o baralho frances completo, sem repetir identificadores")
    void createsFullSetWithUniqueIds() {
        List<Card> fullSet = new StandardCardFactory().createFullSet();

        assertEquals(52, fullSet.size());
        Set<String> ids = new HashSet<>();
        fullSet.forEach(card -> ids.add(card.getId()));
        assertEquals(52, ids.size());
    }

    @Test
    @DisplayName("cria carta a partir de especificacao textual")
    void createsCardFromSpecification() {
        Card card = new StandardCardFactory().createCard("ACE-SPADES");

        assertTrue(card instanceof StandardCard);
        assertEquals(Rank.ACE, ((StandardCard) card).getRank());
        assertEquals(Suit.SPADES, ((StandardCard) card).getSuit());
        assertEquals("AS", card.getDisplayName());
    }

    @Test
    @DisplayName("rejeita especificacao invalida com excecao de dominio")
    void rejectsInvalidSpecification() {
        StandardCardFactory factory = new StandardCardFactory();

        assertThrows(CardNotFoundException.class, () -> factory.createCard("CARTA-MAGICA"));
        assertThrows(CardNotFoundException.class, () -> factory.createCard("ACE"));
        assertThrows(CardNotFoundException.class, () -> factory.createCard(null));
    }

    @Test
    @DisplayName("gera cartas aleatorias e o sorteio e reproduzivel com semente fixa")
    void generatesReproducibleRandomCards() {
        List<Card> first = new StandardCardFactory(7L).createRandomCards(10);
        List<Card> second = new StandardCardFactory(7L).createRandomCards(10);

        assertEquals(10, first.size());
        assertEquals(first, second);
        assertNotNull(new StandardCardFactory().createRandomCard());
    }

    @Test
    @DisplayName("rejeita quantidade negativa de cartas aleatorias")
    void rejectsNegativeQuantity() {
        StandardCardFactory factory = new StandardCardFactory();

        assertThrows(IllegalArgumentException.class, () -> factory.createRandomCards(-1));
    }

    @Test
    @DisplayName("fabrica de baralho aleatorio monta monte com cartas de ids unicos")
    void randomDeckFactoryKeepsUniqueIds() {
        Deck deck = new RandomDeckFactory(new StandardCardFactory(3L), 60).createDeck();

        assertEquals(60, deck.size());
        Set<String> ids = new HashSet<>();
        deck.getCards().forEach(card -> ids.add(card.getId()));
        assertEquals(60, ids.size());
    }

    @Test
    @DisplayName("fabrica de baralho com varias copias multiplica o catalogo")
    void deckFactoryCreatesMultipleCopies() {
        Deck deck = new StandardDeckFactory(new StandardCardFactory(), 2, false,
                new com.cardframework.deck.NoShuffleStrategy()).createDeck();

        assertEquals(104, deck.size());
        Set<String> ids = new HashSet<>();
        deck.getCards().forEach(card -> ids.add(card.getId()));
        assertEquals(104, ids.size());
    }
}
