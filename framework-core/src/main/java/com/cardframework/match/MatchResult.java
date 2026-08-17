package com.cardframework.match;

import com.cardframework.player.Player;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Resultado imutavel de uma partida encerrada.
 *
 * <p>Suporta vitoria simples, empate entre varios jogadores e placar final,
 * cobrindo desde jogos de pontuacao (Blackjack, Poker) ate jogos de corrida
 * (Uno).</p>
 */
public final class MatchResult {

    private final List<Player> winners;
    private final String reason;
    private final Map<String, Integer> scores;

    private MatchResult(List<Player> winners, String reason, Map<String, Integer> scores) {
        this.winners = List.copyOf(winners);
        this.reason = Objects.requireNonNull(reason, "O motivo do encerramento nao pode ser nulo.");
        this.scores = Map.copyOf(scores);
    }

    /**
     * Cria um resultado com um unico vencedor.
     *
     * @param winner jogador vencedor
     * @param reason motivo do encerramento
     * @return resultado correspondente
     */
    public static MatchResult winner(Player winner, String reason) {
        Objects.requireNonNull(winner, "O vencedor nao pode ser nulo.");
        return new MatchResult(List.of(winner), reason, Map.of(winner.getId(), winner.getScore()));
    }

    /**
     * Cria um resultado de empate.
     *
     * @param tiedPlayers jogadores empatados
     * @param reason      motivo do encerramento
     * @return resultado correspondente
     */
    public static MatchResult draw(List<Player> tiedPlayers, String reason) {
        return new MatchResult(tiedPlayers, reason, scoresOf(tiedPlayers));
    }

    /**
     * Cria um resultado informando vencedores e placar completo.
     *
     * @param winners    jogadores vencedores (vazio para partida sem vencedor)
     * @param reason     motivo do encerramento
     * @param allPlayers todos os participantes, para compor o placar
     * @return resultado correspondente
     */
    public static MatchResult of(List<Player> winners, String reason, List<Player> allPlayers) {
        return new MatchResult(winners, reason, scoresOf(allPlayers));
    }

    private static Map<String, Integer> scoresOf(List<Player> players) {
        Objects.requireNonNull(players, "A lista de jogadores nao pode ser nula.");
        Map<String, Integer> map = new LinkedHashMap<>();
        for (Player player : players) {
            map.put(player.getId(), player.getScore());
        }
        return map;
    }

    /**
     * @return lista imutavel de vencedores; vazia quando nao ha vencedor
     */
    public List<Player> getWinners() {
        return winners;
    }

    /**
     * @return motivo do encerramento, exibido ao usuario
     */
    public String getReason() {
        return reason;
    }

    /**
     * @return placar final por id de jogador, em mapa imutavel
     */
    public Map<String, Integer> getScores() {
        return scores;
    }

    /**
     * @return {@code true} se mais de um jogador venceu
     */
    public boolean isDraw() {
        return winners.size() > 1;
    }

    @Override
    public String toString() {
        if (winners.isEmpty()) {
            return "Partida encerrada sem vencedor: " + reason;
        }
        if (isDraw()) {
            return "Empate entre " + winners + ": " + reason;
        }
        return "Vencedor: " + winners.get(0) + " - " + reason;
    }
}
