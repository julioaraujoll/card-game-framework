package com.blackjack;

import com.blackjack.config.BlackjackConfig;
import com.blackjack.model.BlackjackMatchState;
import com.blackjack.rules.BlackjackRules;
import com.cardframework.match.Match;
import com.cardframework.match.MatchBuilder;
import com.cardframework.player.HumanPlayer;
import com.cardframework.player.BotPlayer;
import com.cardframework.event.ConsoleEventListener;
import com.cardframework.io.ConsoleInputProvider;

/**
 * Ponto de entrada para executar uma partida de Blackjack.
 */
public class Main {
    public static void main(String[] args) {
        BlackjackConfig config = BlackjackConfig.defaultRules();
        
        BlackjackMatchState matchState = new BlackjackMatchState();
        
        HumanPlayer ana = new HumanPlayer("p1", "Ana", new ConsoleInputProvider());
        BotPlayer dealer = new BotPlayer("p2", "Dealer");
        
        matchState.addPlayer(ana, config.initialChips());
        matchState.addPlayer(dealer, 0); // Dealer não precisa de chips
        
        Match match = MatchBuilder.forGame(new BlackjackRules(config, matchState))
            .withPlayer(ana)
            .withPlayer(dealer)
            .withInitialPhase(() -> new com.blackjack.rules.BettingPhase())
            .withListener(new ConsoleEventListener())
            .build();
            
        // Injetar estado customizado
        match.getContext().putState("blackjack_state", matchState);
            
        match.play();
    }
}
