package com.blackjack;

import com.blackjack.config.BlackjackConfig;
import com.blackjack.model.BlackjackMatchState;
import com.blackjack.rules.BlackjackBettingPhase;
import com.blackjack.rules.BlackjackRules;
import com.blackjack.strategy.BasicBotStrategy;
import com.cardframework.event.ConsoleEventListener;
import com.cardframework.io.ConsoleInputProvider;
import com.blackjack.model.BlackjackHand;
import com.cardframework.match.Match;
import com.cardframework.match.MatchBuilder;
import com.cardframework.player.BotPlayer;
import com.cardframework.player.HumanPlayer;
import java.util.List;

/**
 * Ponto de entrada para executar uma partida de Blackjack em console.
 *
 * <p>Cada rodada e uma {@link Match} independente (baralho novo, embaralhado
 * pela fabrica configurada nas regras), mas os jogadores e seus saldos
 * persistem entre rodadas atraves do {@link BlackjackMatchState}
 * compartilhado, tal como uma sessao continua de mesa.</p>
 */
public class Main {

    public static void main(String[] args) {
        BlackjackConfig config = BlackjackConfig.defaultRules();
        BlackjackMatchState matchState = new BlackjackMatchState();
        ConsoleInputProvider input = new ConsoleInputProvider();

        HumanPlayer ana = new HumanPlayer("p1", "Ana", input);
        BotPlayer bruno = new BotPlayer("p2", "Bruno (bot)", new BasicBotStrategy());

        matchState.registerPlayer(ana, config.initialChips());
        matchState.registerPlayer(bruno, config.initialChips());

        boolean keepPlaying = true;
        while (keepPlaying) {
            BlackjackRules rules = new BlackjackRules(config, matchState);
            Match match = MatchBuilder.forGame(rules)
                    .withPlayer(ana)
                    .withPlayer(bruno)
                    .withInitialPhase(BlackjackBettingPhase::new)
                    .withListener(new ConsoleEventListener())
                    .build();

            match.getContext().putState("blackjack_state", matchState);
            match.getContext().putState("blackjack_config", config);

            match.play();

            printHands(ana.getName(), matchState.getHands(ana.getId()));
            printHands(bruno.getName(), matchState.getHands(bruno.getId()));
            System.out.println("Saldo de " + ana.getName() + ": " + matchState.getBankroll(ana.getId()));
            System.out.println("Saldo de " + bruno.getName() + ": " + matchState.getBankroll(bruno.getId()));

            keepPlaying = matchState.getBankroll(ana.getId()) >= config.minBet() && askToContinue(input);
        }

        System.out.println("Fim de jogo. Saldo final de " + ana.getName() + ": " + matchState.getBankroll(ana.getId()));
    }

    private static boolean askToContinue(ConsoleInputProvider input) {
        int choice = input.chooseIndex("Deseja jogar outra rodada?", List.of("Sim", "Nao"));
        return choice == 0;
    }

    private static void printHands(String playerName, List<BlackjackHand> hands) {
        for (BlackjackHand hand : hands) {
            System.out.println("Mao de " + playerName + ": " + hand + " -> " + hand.getStatus());
        }
    }
}
