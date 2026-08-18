package com.blackjack.rules;

import com.blackjack.action.BetAction;
import com.blackjack.model.BlackjackMatchState;
import com.cardframework.match.GamePhase;
import com.cardframework.match.MatchContext;
import com.cardframework.match.SetupPhase;
import com.cardframework.player.Player;

/**
 * Fase inicial para coleta de apostas.
 */
public class BettingPhase implements GamePhase {

    @Override
    public String getName() {
        return "apostas";
    }

    @Override
    public GamePhase execute(MatchContext context) {
        BlackjackMatchState state = context.getState("blackjack_state", BlackjackMatchState.class).get();
        
        for (Player player : context.getPlayers()) {
            if (player.isHuman()) {
                // Simplificação extrema: forçar aposta de 10 sem interação real
                new BetAction(player, 10).execute(context);
            }
        }
        
        return new com.cardframework.match.DealPhase();
    }
}
