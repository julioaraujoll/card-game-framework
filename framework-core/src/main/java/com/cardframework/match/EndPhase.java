package com.cardframework.match;

import com.cardframework.event.GameEvent;
import com.cardframework.event.GameEventType;
import com.cardframework.exception.IllegalMatchStateException;
import java.util.Map;

/**
 * Fase final padrao: notifica as regras, publica o resultado e encerra a
 * execucao devolvendo {@code null}.
 */
public class EndPhase implements GamePhase {

    @Override
    public String getName() {
        return "encerramento";
    }

    @Override
    public GamePhase execute(MatchContext context) {
        MatchResult result = context.getResult().orElseThrow(() -> new IllegalMatchStateException(
                "A fase de encerramento foi alcancada sem resultado apurado."));
        context.getRules().onMatchEnd(context, result);
        context.setStatus(MatchStatus.FINISHED);
        context.publish(GameEvent.of(GameEventType.MATCH_ENDED,
                result.toString(),
                Map.of("winners", result.getWinners().stream().map(p -> p.getId()).toList(),
                        "reason", result.getReason())));
        return null;
    }
}
