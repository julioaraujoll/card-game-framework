package com.cardframework.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cardframework.card.Card;
import com.cardframework.deck.Deck;
import com.cardframework.deck.DeckBuilder;
import com.cardframework.deck.NoShuffleStrategy;
import com.cardframework.exception.EmptyDeckException;
import com.cardframework.factory.StandardCardFactory;
import com.cardframework.player.BotPlayer;
import com.cardframework.player.Player;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Estrategias de distribuicao (padrao Strategy)")
class DealStrategyTest {

    private Deck orderedDeck() {
        return DeckBuilder.newDeck()
                .withCards(new StandardCardFactory().createFullSet())
                .shuffleStrategy(new NoShuffleStrategy())
                .build();
    }

    private List<Player> twoPlayers() {
        return List.of(new BotPlayer("p1", "Ana"), new BotPlayer("p2", "Bruno"));
    }

    private List<String> idsOf(Player player) {
        return player.getHand().getCards().stream().map(Card::getId).toList();
    }

    @Test
    @DisplayName("distribuicao alternada entrega uma carta por vez a cada jogador")
    void roundRobinAlternatesPlayers() {
        Deck deck = orderedDeck();
        List<Player> players = twoPlayers();
        List<String> expected = List.of(deck.getCards().get(0).getId(), deck.getCards().get(2).getId());

        new RoundRobinDealStrategy(2).deal(deck, players);

        assertEquals(2, players.get(0).getHand().size());
        assertEquals(2, players.get(1).getHand().size());
        assertEquals(expected, idsOf(players.get(0)));
        assertEquals(48, deck.size());
    }

    @Test
    @DisplayName("distribuicao em bloco entrega todas as cartas de um jogador antes do proximo")
    void allAtOnceCompletesOnePlayerFirst() {
        Deck deck = orderedDeck();
        List<Player> players = twoPlayers();
        List<String> expected = List.of(deck.getCards().get(0).getId(), deck.getCards().get(1).getId());

        new AllAtOnceDealStrategy(2).deal(deck, players);

        assertEquals(expected, idsOf(players.get(0)));
        assertEquals(48, deck.size());
    }

    @Test
    @DisplayName("estrategia nula nao distribui nada")
    void noDealKeepsHandsEmpty() {
        Deck deck = orderedDeck();
        List<Player> players = twoPlayers();

        new NoDealStrategy().deal(deck, players);

        assertTrue(players.get(0).getHand().isEmpty());
        assertEquals(52, deck.size());
    }

    @Test
    @DisplayName("propaga EmptyDeckException quando faltam cartas")
    void failsWhenDeckHasNotEnoughCards() {
        Deck deck = DeckBuilder.newDeck()
                .withCards(new StandardCardFactory().createFullSet().subList(0, 2))
                .shuffleStrategy(new NoShuffleStrategy())
                .build();
        List<Player> players = twoPlayers();

        assertThrows(EmptyDeckException.class, () -> new RoundRobinDealStrategy(3).deal(deck, players));
    }

    @Test
    @DisplayName("rejeita quantidade de cartas invalida")
    void rejectsInvalidCardCount() {
        assertThrows(IllegalArgumentException.class, () -> new RoundRobinDealStrategy(0));
        assertThrows(IllegalArgumentException.class, () -> new AllAtOnceDealStrategy(-1));
    }
}
