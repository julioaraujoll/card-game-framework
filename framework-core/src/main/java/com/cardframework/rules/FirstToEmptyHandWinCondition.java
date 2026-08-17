package com.cardframework.rules;

import com.cardframework.match.MatchContext;
import com.cardframework.match.MatchResult;
import com.cardframework.player.Player;
import java.util.Optional;

/**
 * Vence quem ficar sem cartas na mao primeiro (Uno e similares).
 *
 * <p>Componente reutilizavel: nenhum jogo precisa reescrever esta verificacao.</p>
 */
public class FirstToEmptyHandWinCondition implements WinCondition {

    @Override
    public Optional<MatchResult> evaluate(MatchContext context) {
        for (Player player : context.getPlayers()) {
            if (player.getHand().isEmpty()) {
                return Optional.of(MatchResult.winner(player,
                        player.getName() + " ficou sem cartas na mao."));
            }
        }
        return Optional.empty();
    }
}
