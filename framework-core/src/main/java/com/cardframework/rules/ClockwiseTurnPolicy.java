package com.cardframework.rules;

import com.cardframework.match.MatchContext;
import com.cardframework.player.Player;
import java.util.List;

/**
 * Ordem fixa no sentido horario: o proximo e sempre o jogador seguinte na lista
 * de assentos, voltando ao primeiro apos o ultimo.
 *
 * <p>E o padrao do framework e atende a maioria dos jogos, inclusive as
 * partidas de dois jogadores exigidas no enunciado.</p>
 */
public class ClockwiseTurnPolicy implements TurnPolicy {

    @Override
    public Player first(List<Player> players) {
        if (players == null || players.isEmpty()) {
            throw new IllegalArgumentException("Nao ha jogadores para iniciar a partida.");
        }
        return players.get(0);
    }

    @Override
    public Player next(MatchContext context) {
        List<Player> players = context.getPlayers();
        Player current = context.getCurrentPlayer();
        if (current == null) {
            return first(players);
        }
        int index = players.indexOf(current);
        return players.get((index + 1) % players.size());
    }
}
