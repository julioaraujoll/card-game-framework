package com.blackjack.rules;

import com.blackjack.model.BlackjackHand;
import com.blackjack.model.BlackjackMatchState;
import com.blackjack.model.HandStatus;
import com.cardframework.match.MatchContext;
import com.cardframework.match.MatchResult;
import com.cardframework.player.Player;
import com.cardframework.rules.WinCondition;
import java.util.List;
import java.util.Optional;

/**
 * Condicao de vitoria/resolucao para o Blackjack.
 */
public class BlackjackWinCondition implements WinCondition {
    private final BlackjackMatchState matchState;

    public BlackjackWinCondition(BlackjackMatchState matchState) {
        this.matchState = matchState;
    }

    @Override
    public Optional<MatchResult> evaluate(MatchContext context) {
        if (!matchState.allPlayersFinished()) {
            return Optional.empty();
        }

        if (!matchState.isDealerPlayed()) {
            // Dealer joga automaticamente
            while (matchState.getDealerHand().getScore() < 17) {
                matchState.getDealerHand().addCard(context.getDeck().draw());
            }
            matchState.setDealerPlayed(true);
        }

        // Resolução final
        int dealerScore = matchState.getDealerHand().getScore();
        boolean dealerBust = matchState.getDealerHand().isBust();

        for (Player player : context.getPlayers()) {
            if (player.getId().equals("p2")) continue;
            for (BlackjackHand hand : matchState.getHands(player.getId())) {
                if (hand.getStatus() == HandStatus.STOOD) {
                    if (dealerBust || hand.getScore() > dealerScore) {
                        hand.setStatus(HandStatus.WIN);
                    } else if (hand.getScore() < dealerScore) {
                        hand.setStatus(HandStatus.LOSS);
                    } else {
                        hand.setStatus(HandStatus.PUSH);
                    }
                }
            }
        }
        
        return Optional.of(MatchResult.of(List.of(), "Rodada resolvida", context.getPlayers()));
    }
}
