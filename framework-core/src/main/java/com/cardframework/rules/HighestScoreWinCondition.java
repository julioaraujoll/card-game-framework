package com.cardframework.rules;

import com.cardframework.match.MatchContext;
import com.cardframework.match.MatchResult;
import com.cardframework.player.Player;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Vence quem tiver a maior pontuacao quando a partida terminar.
 *
 * <p>O criterio de termino e injetado como {@link Predicate}, o que separa duas
 * decisoes independentes: "quando acaba" e "quem ganha". Assim a mesma classe
 * atende a partidas encerradas por numero de rodadas, por baralho vazio ou por
 * qualquer condicao especifica do jogo.</p>
 *
 * <p>Empates sao tratados: todos os jogadores com a maior pontuacao entram no
 * resultado.</p>
 */
public class HighestScoreWinCondition implements WinCondition {

    private final Predicate<MatchContext> matchOverCondition;
    private final String reason;

    /**
     * @param matchOverCondition criterio que indica o fim da partida
     * @param reason             texto exibido no resultado
     * @throws NullPointerException se algum argumento for nulo
     */
    public HighestScoreWinCondition(Predicate<MatchContext> matchOverCondition, String reason) {
        this.matchOverCondition = Objects.requireNonNull(matchOverCondition,
                "O criterio de fim de partida nao pode ser nulo.");
        this.reason = Objects.requireNonNull(reason, "O motivo nao pode ser nulo.");
    }

    /**
     * Cria a condicao para partidas de duracao fixa em turnos.
     *
     * @param turns quantidade de turnos jogados antes da apuracao
     * @return condicao configurada
     */
    public static HighestScoreWinCondition afterTurns(int turns) {
        if (turns <= 0) {
            throw new IllegalArgumentException("A quantidade de turnos deve ser positiva.");
        }
        return new HighestScoreWinCondition(context -> context.getTurnNumber() >= turns,
                "Fim dos " + turns + " turnos previstos.");
    }

    /**
     * Cria a condicao para partidas que terminam quando o baralho acaba.
     *
     * @return condicao configurada
     */
    public static HighestScoreWinCondition whenDeckIsEmpty() {
        return new HighestScoreWinCondition(context -> context.getDeck().isEmpty(),
                "O baralho acabou.");
    }

    @Override
    public Optional<MatchResult> evaluate(MatchContext context) {
        if (!matchOverCondition.test(context)) {
            return Optional.empty();
        }
        int best = Integer.MIN_VALUE;
        for (Player player : context.getPlayers()) {
            best = Math.max(best, player.getScore());
        }
        List<Player> winners = new ArrayList<>();
        for (Player player : context.getPlayers()) {
            if (player.getScore() == best) {
                winners.add(player);
            }
        }
        return Optional.of(MatchResult.of(winners, reason, context.getPlayers()));
    }
}
