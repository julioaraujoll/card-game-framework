package com.cardframework.rules;

import com.cardframework.match.MatchContext;
import com.cardframework.player.Player;
import java.util.List;

/**
 * STRATEGY - politica de ordem dos turnos.
 *
 * <p><b>PONTO DE EXTENSAO 12 - ordem de jogada.</b> Cobre desde a alternancia
 * simples entre dois jogadores ate ordens que mudam durante a partida (inversao
 * e pulo no Uno) ou que dependem do resultado da rodada (quem venceu a vaza
 * comeca a proxima, no Truco).</p>
 */
public interface TurnPolicy {

    /**
     * Indica quem joga primeiro.
     *
     * @param players jogadores na ordem de assento
     * @return jogador inicial
     */
    Player first(List<Player> players);

    /**
     * Indica quem joga em seguida.
     *
     * @param context estado corrente da partida
     * @return proximo jogador
     */
    Player next(MatchContext context);
}
