package com.cardframework.match;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cardframework.event.GameEventType;
import com.cardframework.event.InMemoryEventRecorder;
import com.cardframework.exception.IllegalMatchStateException;
import com.cardframework.exception.InvalidPlayerCountException;
import com.cardframework.player.BotPlayer;
import com.cardframework.player.FirstLegalDecisionStrategy;
import com.cardframework.player.Player;
import com.cardframework.testgame.TestRaceRules;
import com.cardframework.testgame.TestWarRules;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Testes de ponta a ponta do motor de partidas. Os jogos usados sao
 * deterministicos (baralho nao embaralhado e decisao pela primeira acao legal),
 * de modo que o resultado esperado pode ser calculado a mao.
 */
@DisplayName("Ciclo de vida da partida")
class MatchLifecycleTest {

    private Player bot(String id, String name) {
        return new BotPlayer(id, name, new FirstLegalDecisionStrategy());
    }

    @Test
    @DisplayName("executa uma partida completa e apura o vencedor por pontuacao")
    void playsCompleteMatch() {
        Player ana = bot("p1", "Ana");
        Player bruno = bot("p2", "Bruno");
        InMemoryEventRecorder recorder = new InMemoryEventRecorder();

        Match match = MatchBuilder.forGame(new TestWarRules(3, 6))
                .withPlayer(ana)
                .withPlayer(bruno)
                .withListener(recorder)
                .build();

        MatchResult result = match.play();

        assertEquals(MatchStatus.FINISHED, match.getStatus());
        assertTrue(match.isFinished());
        assertFalse(result.isDraw());
        assertEquals(bruno, result.getWinners().get(0));
        assertEquals(15, result.getScores().get("p2"));
        assertEquals(12, result.getScores().get("p1"));
        assertEquals(6, match.getContext().getTurnNumber());
        assertTrue(ana.getHand().isEmpty());
        assertEquals(6, match.getContext().getDiscardPile().size());
    }

    @Test
    @DisplayName("publica os eventos do ciclo de vida na ordem esperada")
    void publishesLifecycleEvents() {
        InMemoryEventRecorder recorder = new InMemoryEventRecorder();

        Match match = MatchBuilder.forGame(new TestWarRules(3, 6))
                .withPlayer(bot("p1", "Ana"))
                .withPlayer(bot("p2", "Bruno"))
                .withListener(recorder)
                .build();
        match.play();

        assertEquals(1, recorder.countOf(GameEventType.MATCH_STARTED));
        assertEquals(1, recorder.countOf(GameEventType.CARDS_DEALT));
        assertEquals(6, recorder.countOf(GameEventType.TURN_STARTED));
        assertEquals(6, recorder.countOf(GameEventType.TURN_ENDED));
        assertEquals(6, recorder.countOf(GameEventType.CARD_PLAYED));
        assertEquals(1, recorder.countOf(GameEventType.MATCH_ENDED));
        assertEquals(GameEventType.MATCH_STARTED, recorder.getEvents().get(0).getType());
        assertEquals(GameEventType.MATCH_ENDED,
                recorder.getEvents().get(recorder.getEvents().size() - 1).getType());
    }

    @Test
    @DisplayName("o mesmo framework conduz um jogo com regras diferentes")
    void supportsADifferentGame() {
        Player ana = bot("p1", "Ana");
        Player bruno = bot("p2", "Bruno");

        Match match = MatchBuilder.forGame(new TestRaceRules(2))
                .withPlayer(ana)
                .withPlayer(bruno)
                .build();

        MatchResult result = match.play();

        assertEquals(ana, result.getWinners().get(0));
        assertEquals(3, match.getContext().getTurnNumber());
        assertTrue(result.getReason().contains("sem cartas"));
    }

    @Test
    @DisplayName("avanca um passo por vez, permitindo controle externo")
    void supportsStepByStepExecution() {
        Match match = MatchBuilder.forGame(new TestWarRules(3, 6))
                .withPlayer(bot("p1", "Ana"))
                .withPlayer(bot("p2", "Bruno"))
                .build();

        match.start();
        assertEquals("preparacao", match.getCurrentPhaseName());

        match.step();
        assertEquals("distribuicao", match.getCurrentPhaseName());

        match.step();
        assertEquals("turno", match.getCurrentPhaseName());
        assertEquals(3, match.getContext().getPlayers().get(0).getHand().size());

        match.step();
        assertEquals(1, match.getContext().getTurnNumber());
        assertFalse(match.isFinished());
    }

    @Test
    @DisplayName("recusa iniciar duas vezes ou avancar antes do inicio")
    void enforcesLifecycleOrder() {
        Match match = MatchBuilder.forGame(new TestWarRules(3, 6))
                .withPlayer(bot("p1", "Ana"))
                .withPlayer(bot("p2", "Bruno"))
                .build();

        assertThrows(IllegalMatchStateException.class, match::step);

        match.start();
        assertThrows(IllegalMatchStateException.class, match::start);
    }

    @Test
    @DisplayName("abortar encerra a partida sem resultado")
    void abortsMatch() {
        Match match = MatchBuilder.forGame(new TestWarRules(3, 6))
                .withPlayer(bot("p1", "Ana"))
                .withPlayer(bot("p2", "Bruno"))
                .build();
        match.start();

        match.abort();

        assertEquals(MatchStatus.ABORTED, match.getStatus());
        assertTrue(match.isFinished());
        assertTrue(match.getResult().isEmpty());
        assertThrows(IllegalMatchStateException.class, match::step);
    }

    @Test
    @DisplayName("valida a quantidade de jogadores declarada pelas regras")
    void validatesPlayerCount() {
        Match match = MatchBuilder.forGame(new TestWarRules(3, 6))
                .withPlayer(bot("p1", "Ana"))
                .withPlayer(bot("p2", "Bruno"))
                .withPlayer(bot("p3", "Carla"))
                .build();

        assertThrows(InvalidPlayerCountException.class, match::start);
    }

    @Test
    @DisplayName("o builder rejeita partida sem jogadores e jogador repetido")
    void builderValidatesPlayers() {
        MatchBuilder builder = MatchBuilder.forGame(new TestWarRules(3, 6));

        assertThrows(IllegalArgumentException.class, builder::build);

        Player ana = bot("p1", "Ana");
        builder.withPlayer(ana);
        assertThrows(IllegalArgumentException.class, () -> builder.withPlayer(ana));
    }

    @Test
    @DisplayName("o contexto guarda estado especifico do jogo e expoe colecoes imutaveis")
    void contextKeepsGameSpecificState() {
        Match match = MatchBuilder.forGame(new TestWarRules(3, 6))
                .withPlayer(bot("p1", "Ana"))
                .withPlayer(bot("p2", "Bruno"))
                .build();
        MatchContext context = match.getContext();

        context.putState("naipeCorrente", "COPAS");

        assertEquals("COPAS", context.getState("naipeCorrente", String.class).orElseThrow());
        assertTrue(context.getState("naipeCorrente", Integer.class).isEmpty());
        assertEquals(7, context.getStateOrDefault("aposta", Integer.class, 7));
        assertThrows(UnsupportedOperationException.class,
                () -> context.getPlayers().add(bot("p9", "Intruso")));
        assertThrows(IllegalArgumentException.class,
                () -> context.setCurrentPlayer(bot("p9", "Intruso")));
    }
}
