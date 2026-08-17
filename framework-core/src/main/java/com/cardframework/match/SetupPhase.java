package com.cardframework.match;

import com.cardframework.event.GameEvent;
import com.cardframework.event.GameEventType;
import java.util.Map;

/**
 * Fase inicial padrao: prepara a partida e avisa as regras que ela comecou.
 *
 * <p>Encadeia para {@link DealPhase}. Um jogo que precise de uma etapa previa
 * (apostas do Poker, escolha de dupla no Truco) substitui esta fase por outra
 * que devolva a sua propria sequencia.</p>
 */
public class SetupPhase implements GamePhase {

    @Override
    public String getName() {
        return "preparacao";
    }

    @Override
    public GamePhase execute(MatchContext context) {
        context.getRules().onMatchStart(context);
        context.publish(GameEvent.of(GameEventType.MATCH_STARTED,
                "Partida de " + context.getRules().getGameName() + " iniciada com "
                        + context.getPlayers().size() + " jogador(es).",
                Map.of("game", context.getRules().getGameName(),
                        "players", context.getPlayers().size())));
        return new DealPhase();
    }
}
