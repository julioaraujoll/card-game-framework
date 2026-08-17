package com.cardframework.match;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cardframework.action.DrawCardAction;
import com.cardframework.action.PassAction;
import com.cardframework.action.PlayCardAction;
import com.cardframework.card.Card;
import com.cardframework.card.Rank;
import com.cardframework.card.StandardCard;
import com.cardframework.card.Suit;
import com.cardframework.deck.DeckBuilder;
import com.cardframework.deck.NoShuffleStrategy;
import com.cardframework.event.EventBus;
import com.cardframework.event.GameEventType;
import com.cardframework.event.InMemoryEventRecorder;
import com.cardframework.exception.InvalidMoveException;
import com.cardframework.factory.StandardCardFactory;
import com.cardframework.player.BotPlayer;
import com.cardframework.player.Player;
import com.cardframework.testgame.TestWarRules;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Acoes de jogo (padrao Command)")
class GameActionTest {

    private final Player ana = new BotPlayer("p1", "Ana");
    private final Player bruno = new BotPlayer("p2", "Bruno");
    private final InMemoryEventRecorder recorder = new InMemoryEventRecorder();

    private MatchContext newContext() {
        EventBus bus = new EventBus();
        bus.subscribe(recorder);
        return new MatchContext(new TestWarRules(1, 1),
                DeckBuilder.newDeck()
                        .withCards(new StandardCardFactory().createFullSet())
                        .shuffleStrategy(new NoShuffleStrategy())
                        .build(),
                List.of(ana, bruno), bus);
    }

    @Test
    @DisplayName("comprar carta move a carta do baralho para a mao e publica evento")
    void drawCardMovesCardToHand() {
        MatchContext context = newContext();

        new DrawCardAction(ana, 2).execute(context);

        assertEquals(2, ana.getHand().size());
        assertEquals(50, context.getDeck().size());
        assertEquals(1, recorder.countOf(GameEventType.CARD_DRAWN));
    }

    @Test
    @DisplayName("jogar carta move a carta da mao para a pilha de descarte")
    void playCardMovesCardToPile() {
        MatchContext context = newContext();
        Card card = context.getDeck().draw();
        ana.getHand().add(card);

        new PlayCardAction(ana, card).execute(context);

        assertTrue(ana.getHand().isEmpty());
        assertEquals(card, context.getDiscardPile().peek().orElseThrow());
        assertEquals(1, recorder.countOf(GameEventType.CARD_PLAYED));
    }

    @Test
    @DisplayName("jogar carta que nao esta na mao e recusado")
    void playingCardNotInHandIsRejected() {
        MatchContext context = newContext();
        Card foreign = new StandardCard(Suit.SPADES, Rank.ACE);
        PlayCardAction action = new PlayCardAction(ana, foreign);

        assertFalse(action.isLegal(context));
        assertThrows(InvalidMoveException.class, () -> action.execute(context));
        assertTrue(context.getDiscardPile().isEmpty());
    }

    @Test
    @DisplayName("comprar mais cartas do que o baralho possui e ilegal")
    void drawingMoreThanAvailableIsIllegal() {
        MatchContext context = new MatchContext(new TestWarRules(1, 1),
                DeckBuilder.newDeck()
                        .withCard(new StandardCard(Suit.SPADES, Rank.ACE))
                        .shuffleStrategy(new NoShuffleStrategy())
                        .build(),
                List.of(ana, bruno), new EventBus());
        DrawCardAction action = new DrawCardAction(ana, 3);

        assertFalse(action.isLegal(context));
        assertThrows(InvalidMoveException.class, () -> action.execute(context));
    }

    @Test
    @DisplayName("passar a vez nao altera o estado do jogo")
    void passDoesNotChangeState() {
        MatchContext context = newContext();

        new PassAction(ana).execute(context);

        assertEquals(52, context.getDeck().size());
        assertEquals(1, recorder.countOf(GameEventType.PLAYER_PASSED));
    }

    @Test
    @DisplayName("rejeita construcao invalida de acoes")
    void rejectsInvalidConstruction() {
        assertThrows(IllegalArgumentException.class, () -> new DrawCardAction(ana, 0));
        assertThrows(NullPointerException.class, () -> new PlayCardAction(ana, null));
    }
}
