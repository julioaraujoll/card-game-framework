package com.cardframework.action;

import com.cardframework.event.GameEvent;
import com.cardframework.event.GameEventType;
import com.cardframework.match.MatchContext;
import com.cardframework.player.Player;
import java.util.Map;

/**
 * Acao reutilizavel: passar a vez sem alterar o estado do jogo.
 *
 * <p>Serve tambem como acao de seguranca: as regras podem sempre incluir um
 * {@code PassAction} na lista de acoes legais, garantindo que o jogador da vez
 * nunca fique sem opcao.</p>
 */
public class PassAction extends AbstractGameAction {

    /**
     * @param actor jogador que passa a vez
     */
    public PassAction(Player actor) {
        super("passar", actor);
    }

    @Override
    public String getDescription() {
        return "Passar a vez";
    }

    @Override
    protected void doExecute(MatchContext context) {
        context.publish(GameEvent.of(GameEventType.PLAYER_PASSED,
                getActor().getName() + " passou a vez.",
                Map.of("playerId", getActor().getId())));
    }
}
