package com.blackjack.rules;

import com.blackjack.config.BlackjackConfig;
import com.blackjack.model.BlackjackHand;
import com.blackjack.model.BlackjackMatchState;
import com.blackjack.model.HandStatus;
import com.cardframework.match.MatchContext;
import com.cardframework.match.MatchResult;
import com.cardframework.player.Player;
import com.cardframework.rules.WinCondition;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Resolucao de uma rodada de Blackjack: compara as maos ainda em pe contra o
 * dealer, calcula os pagamentos e devolve o resultado da rodada.
 *
 * <p>E chamada explicitamente pela {@link BlackjackSettlementPhase} apos o
 * turno do dealer, e nao automaticamente pelo motor generico do framework
 * (o Blackjack usa fases proprias em vez da {@code TurnPhase} padrao, ja que
 * um jogador executa varias acoes - e ate varias maos, apos um SPLIT - antes
 * de passar a vez, o que a fase de turno generica nao suporta).</p>
 */
public class BlackjackWinCondition implements WinCondition {
    private final BlackjackMatchState matchState;
    private final BlackjackConfig config;

    public BlackjackWinCondition(BlackjackMatchState matchState, BlackjackConfig config) {
        this.matchState = matchState;
        this.config = config;
    }

    @Override
    public Optional<MatchResult> evaluate(MatchContext context) {
        BlackjackHand dealerHand = matchState.getDealerHand();
        boolean dealerBust = dealerHand.isBust();
        int dealerScore = dealerHand.getScore();

        List<Player> winners = new ArrayList<>();
        for (Player player : context.getPlayers()) {
            int netProfit = 0;
            for (BlackjackHand hand : matchState.getHands(player.getId())) {
                resolveAgainstDealer(hand, dealerBust, dealerScore);
                int payout = payoutOf(hand);
                if (payout > 0) {
                    matchState.addChips(player.getId(), payout);
                }
                netProfit += payout - hand.getBet();
            }
            player.addScore(netProfit);
            if (netProfit > 0) {
                winners.add(player);
            }
        }

        String reason = dealerBust ? "Dealer estourou (BUST)." : "Dealer parou com " + dealerScore + ".";
        return Optional.of(MatchResult.of(winners, reason, context.getPlayers()));
    }

    private void resolveAgainstDealer(BlackjackHand hand, boolean dealerBust, int dealerScore) {
        if (hand.getStatus() != HandStatus.STOOD) {
            return; // BUST, BLACKJACK, LOSS ou PUSH ja foram decididos antes do turno do dealer.
        }
        if (dealerBust || hand.getScore() > dealerScore) {
            hand.setStatus(HandStatus.WIN);
        } else if (hand.getScore() < dealerScore) {
            hand.setStatus(HandStatus.LOSS);
        } else {
            hand.setStatus(HandStatus.PUSH);
        }
    }

    /** @return valor total devolvido ao saldo do jogador (a aposta ja foi debitada ao ser feita). */
    private int payoutOf(BlackjackHand hand) {
        return switch (hand.getStatus()) {
            case BLACKJACK -> (int) Math.round(hand.getBet() * (1 + config.blackjackPayout()));
            case WIN -> hand.getBet() * 2;
            case PUSH -> hand.getBet();
            case LOSS, BUST -> 0;
            case ACTIVE, STOOD -> throw new IllegalStateException(
                    "A mao " + hand + " nao foi resolvida antes da liquidacao.");
        };
    }
}
