package com.cardframework.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.cardframework.deck.DeckBuilder;
import com.cardframework.event.EventBus;
import com.cardframework.match.MatchContext;
import com.cardframework.player.BotPlayer;
import com.cardframework.player.Player;
import com.cardframework.testgame.TestWarRules;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Politicas de ordem de turno (padrao Strategy)")
class TurnPolicyTest {

    private MatchContext contextWith(List<Player> players) {
        return new MatchContext(new TestWarRules(1, 1), DeckBuilder.newDeck().build(), players,
                new EventBus());
    }

    @Test
    @DisplayName("sentido horario alterna entre dois jogadores")
    void clockwiseAlternates() {
        Player ana = new BotPlayer("p1", "Ana");
        Player bruno = new BotPlayer("p2", "Bruno");
        MatchContext context = contextWith(List.of(ana, bruno));
        ClockwiseTurnPolicy policy = new ClockwiseTurnPolicy();

        assertEquals(ana, policy.first(context.getPlayers()));
        context.setCurrentPlayer(ana);
        assertEquals(bruno, policy.next(context));
        context.setCurrentPlayer(bruno);
        assertEquals(ana, policy.next(context));
    }

    @Test
    @DisplayName("politica reversivel inverte o sentido da mesa")
    void reversibleChangesDirection() {
        Player ana = new BotPlayer("p1", "Ana");
        Player bruno = new BotPlayer("p2", "Bruno");
        Player carla = new BotPlayer("p3", "Carla");
        MatchContext context = contextWith(List.of(ana, bruno, carla));
        ReversibleTurnPolicy policy = new ReversibleTurnPolicy();

        context.setCurrentPlayer(ana);
        assertEquals(bruno, policy.next(context));

        policy.reverse();
        assertFalse(policy.isClockwise());
        context.setCurrentPlayer(ana);
        assertEquals(carla, policy.next(context));
    }

    @Test
    @DisplayName("politica reversivel pula a vez do proximo jogador")
    void reversibleSkipsNextPlayer() {
        Player ana = new BotPlayer("p1", "Ana");
        Player bruno = new BotPlayer("p2", "Bruno");
        Player carla = new BotPlayer("p3", "Carla");
        MatchContext context = contextWith(List.of(ana, bruno, carla));
        ReversibleTurnPolicy policy = new ReversibleTurnPolicy();

        policy.skipNext();
        context.setCurrentPlayer(ana);
        assertEquals(carla, policy.next(context));

        context.setCurrentPlayer(carla);
        assertEquals(ana, policy.next(context));
    }
}
