package com.cardframework.player;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cardframework.action.GameAction;
import com.cardframework.action.PassAction;
import com.cardframework.deck.DeckBuilder;
import com.cardframework.event.EventBus;
import com.cardframework.exception.InvalidMoveException;
import com.cardframework.exception.RuleConfigurationException;
import com.cardframework.io.ScriptedInputProvider;
import com.cardframework.match.MatchContext;
import com.cardframework.testgame.TestWarRules;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Jogadores e estrategias de decisao (padrao Strategy)")
class PlayerDecisionTest {

    private MatchContext contextWith(Player... players) {
        return new MatchContext(new TestWarRules(1, 1), DeckBuilder.newDeck().build(),
                List.of(players), new EventBus());
    }

    @Test
    @DisplayName("estrategia deterministica escolhe a primeira acao legal")
    void firstLegalStrategyPicksFirst() {
        Player bot = new BotPlayer("p1", "Bot", new FirstLegalDecisionStrategy());
        MatchContext context = contextWith(bot, new BotPlayer("p2", "Outro"));
        GameAction first = new PassAction(bot);
        GameAction second = new PassAction(bot);

        assertEquals(first, bot.chooseAction(context, List.of(first, second)));
    }

    @Test
    @DisplayName("estrategia aleatoria com semente fixa e reproduzivel")
    void randomStrategyIsReproducible() {
        Player botA = new BotPlayer("p1", "A", new RandomDecisionStrategy(42L));
        Player botB = new BotPlayer("p2", "B", new RandomDecisionStrategy(42L));
        MatchContext context = contextWith(botA, botB);
        List<GameAction> optionsA = List.of(new PassAction(botA), new PassAction(botA));
        List<GameAction> optionsB = List.of(new PassAction(botB), new PassAction(botB));

        int indexA = optionsA.indexOf(botA.chooseAction(context, optionsA));
        int indexB = optionsB.indexOf(botB.chooseAction(context, optionsB));

        assertEquals(indexA, indexB);
    }

    @Test
    @DisplayName("jogador humano usa a fonte de entrada configurada")
    void humanPlayerUsesInputProvider() {
        ScriptedInputProvider input = new ScriptedInputProvider(1);
        Player human = new HumanPlayer("p1", "Ana", input);
        MatchContext context = contextWith(human, new BotPlayer("p2", "Bot"));
        GameAction first = new PassAction(human);
        GameAction second = new PassAction(human);

        assertTrue(human.isHuman());
        assertEquals(second, human.chooseAction(context, List.of(first, second)));
    }

    @Test
    @DisplayName("troca de estrategia em tempo de execucao muda o comportamento")
    void strategyCanBeReplacedAtRuntime() {
        Player bot = new BotPlayer("p1", "Bot", new FirstLegalDecisionStrategy());
        assertEquals("primeira-legal", bot.getDecisionStrategy().getName());

        bot.setDecisionStrategy(new RandomDecisionStrategy(1L));

        assertEquals("aleatoria", bot.getDecisionStrategy().getName());
        assertFalse(bot.isHuman());
    }

    @Test
    @DisplayName("rejeita lista de acoes vazia")
    void rejectsEmptyActionList() {
        Player bot = new BotPlayer("p1", "Bot");
        MatchContext context = contextWith(bot, new BotPlayer("p2", "Outro"));

        assertThrows(RuleConfigurationException.class, () -> bot.chooseAction(context, List.of()));
        assertThrows(RuleConfigurationException.class, () -> bot.chooseAction(context, null));
    }

    @Test
    @DisplayName("rejeita estrategia que devolve acao fora das legais")
    void rejectsActionOutsideLegalList() {
        Player bot = new BotPlayer("p1", "Bot");
        MatchContext context = contextWith(bot, new BotPlayer("p2", "Outro"));
        GameAction legal = new PassAction(bot);
        GameAction cheat = new PassAction(bot);
        bot.setDecisionStrategy((ctx, player, actions) -> cheat);

        assertThrows(InvalidMoveException.class, () -> bot.chooseAction(context, List.of(legal)));
    }

    @Test
    @DisplayName("rejeita identificacao invalida do jogador")
    void rejectsInvalidIdentification() {
        assertThrows(IllegalArgumentException.class, () -> new BotPlayer("", "Bot"));
        assertThrows(IllegalArgumentException.class, () -> new BotPlayer("p1", " "));
    }

    @Test
    @DisplayName("pontuacao acumula e pode ser zerada")
    void scoreAccumulates() {
        Player bot = new BotPlayer("p1", "Bot");

        bot.addScore(5);
        bot.addScore(-2);
        assertEquals(3, bot.getScore());

        bot.resetScore();
        assertEquals(0, bot.getScore());
    }
}
