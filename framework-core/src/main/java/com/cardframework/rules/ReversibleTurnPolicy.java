package com.cardframework.rules;

import com.cardframework.match.MatchContext;
import com.cardframework.player.Player;
import java.util.List;

/**
 * Ordem que pode ser invertida e que aceita pulos de vez.
 *
 * <p>Existe para demonstrar extensibilidade: um Uno usa esta politica e, ao
 * jogar a carta de inverter, chama {@link #reverse()}; ao jogar a carta de
 * bloqueio, chama {@link #skipNext()}. O motor da partida continua sem saber
 * que essas cartas existem.</p>
 */
public class ReversibleTurnPolicy implements TurnPolicy {

    private boolean clockwise = true;
    private int pendingSkips;

    /** Inverte o sentido da mesa. */
    public void reverse() {
        this.clockwise = !this.clockwise;
    }

    /** Faz com que o proximo jogador perca a vez. */
    public void skipNext() {
        this.pendingSkips++;
    }

    /**
     * @return {@code true} se a mesa gira no sentido horario
     */
    public boolean isClockwise() {
        return clockwise;
    }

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
        int steps = 1 + pendingSkips;
        pendingSkips = 0;
        int size = players.size();
        int index = players.indexOf(current);
        int offset = clockwise ? steps : -steps;
        int nextIndex = ((index + offset) % size + size) % size;
        return players.get(nextIndex);
    }
}
