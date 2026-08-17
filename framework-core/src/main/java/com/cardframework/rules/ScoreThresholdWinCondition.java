package com.cardframework.rules;

import com.cardframework.match.MatchContext;
import com.cardframework.match.MatchResult;
import com.cardframework.player.Player;
import java.util.Optional;

/**
 * Vence o primeiro jogador que alcancar a pontuacao alvo (Truco a doze pontos,
 * campeonatos por pontos).
 */
public class ScoreThresholdWinCondition implements WinCondition {

    private final int target;

    /**
     * @param target pontuacao que encerra a partida
     * @throws IllegalArgumentException se o alvo nao for positivo
     */
    public ScoreThresholdWinCondition(int target) {
        if (target <= 0) {
            throw new IllegalArgumentException("A pontuacao alvo deve ser positiva.");
        }
        this.target = target;
    }

    /**
     * @return pontuacao que encerra a partida
     */
    public int getTarget() {
        return target;
    }

    @Override
    public Optional<MatchResult> evaluate(MatchContext context) {
        for (Player player : context.getPlayers()) {
            if (player.getScore() >= target) {
                return Optional.of(MatchResult.of(java.util.List.of(player),
                        player.getName() + " atingiu " + player.getScore() + " ponto(s).",
                        context.getPlayers()));
            }
        }
        return Optional.empty();
    }
}
