package com.cardframework.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cardframework.card.Rank;
import com.cardframework.card.StandardCard;
import com.cardframework.card.Suit;
import com.cardframework.deck.DeckBuilder;
import com.cardframework.event.EventBus;
import com.cardframework.match.MatchContext;
import com.cardframework.match.MatchResult;
import com.cardframework.player.BotPlayer;
import com.cardframework.player.Player;
import com.cardframework.testgame.TestWarRules;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Condicoes de vitoria (padrao Strategy)")
class WinConditionTest {

    private MatchContext contextWith(List<Player> players) {
        return new MatchContext(new TestWarRules(1, 1), DeckBuilder.newDeck().build(), players,
                new EventBus());
    }

    @Test
    @DisplayName("vence quem esvazia a mao primeiro")
    void firstToEmptyHandWins() {
        Player ana = new BotPlayer("p1", "Ana");
        Player bruno = new BotPlayer("p2", "Bruno");
        ana.getHand().add(new StandardCard(Suit.SPADES, Rank.ACE));
        MatchContext context = contextWith(List.of(ana, bruno));

        Optional<MatchResult> result = new FirstToEmptyHandWinCondition().evaluate(context);

        assertTrue(result.isPresent());
        assertEquals(List.of(bruno), result.orElseThrow().getWinners());
    }

    @Test
    @DisplayName("nao encerra a partida enquanto o criterio nao e atingido")
    void doesNotFinishTooEarly() {
        Player ana = new BotPlayer("p1", "Ana");
        Player bruno = new BotPlayer("p2", "Bruno");
        ana.getHand().add(new StandardCard(Suit.SPADES, Rank.ACE));
        bruno.getHand().add(new StandardCard(Suit.HEARTS, Rank.KING));
        MatchContext context = contextWith(List.of(ana, bruno));

        assertTrue(new FirstToEmptyHandWinCondition().evaluate(context).isEmpty());
        assertTrue(new ScoreThresholdWinCondition(10).evaluate(context).isEmpty());
        assertTrue(HighestScoreWinCondition.afterTurns(5).evaluate(context).isEmpty());
    }

    @Test
    @DisplayName("vence quem atinge a pontuacao alvo")
    void scoreThresholdWins() {
        Player ana = new BotPlayer("p1", "Ana");
        Player bruno = new BotPlayer("p2", "Bruno");
        ana.addScore(12);
        MatchContext context = contextWith(List.of(ana, bruno));

        MatchResult result = new ScoreThresholdWinCondition(12).evaluate(context).orElseThrow();

        assertEquals(List.of(ana), result.getWinners());
        assertEquals(12, result.getScores().get("p1"));
    }

    @Test
    @DisplayName("maior pontuacao apura empate entre jogadores")
    void highestScoreDetectsDraw() {
        Player ana = new BotPlayer("p1", "Ana");
        Player bruno = new BotPlayer("p2", "Bruno");
        ana.addScore(7);
        bruno.addScore(7);
        MatchContext context = contextWith(List.of(ana, bruno));
        context.advanceTurn();

        MatchResult result = HighestScoreWinCondition.afterTurns(1).evaluate(context).orElseThrow();

        assertTrue(result.isDraw());
        assertEquals(2, result.getWinners().size());
    }

    @Test
    @DisplayName("maior pontuacao encerra quando o baralho acaba")
    void highestScoreWhenDeckIsEmpty() {
        Player ana = new BotPlayer("p1", "Ana");
        Player bruno = new BotPlayer("p2", "Bruno");
        ana.addScore(3);
        MatchContext context = contextWith(List.of(ana, bruno));

        MatchResult result = HighestScoreWinCondition.whenDeckIsEmpty().evaluate(context).orElseThrow();

        assertEquals(List.of(ana), result.getWinners());
    }

    @Test
    @DisplayName("rejeita configuracao invalida")
    void rejectsInvalidConfiguration() {
        assertThrows(IllegalArgumentException.class, () -> new ScoreThresholdWinCondition(0));
        assertThrows(IllegalArgumentException.class, () -> HighestScoreWinCondition.afterTurns(0));
    }
}
