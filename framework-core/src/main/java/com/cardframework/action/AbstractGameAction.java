package com.cardframework.action;

import com.cardframework.exception.InvalidMoveException;
import com.cardframework.match.MatchContext;
import com.cardframework.player.Player;
import java.util.Objects;

/**
 * Implementacao base de {@link GameAction}.
 *
 * <p>Aplica TEMPLATE METHOD em {@link #execute(MatchContext)}: a validacao
 * previa e obrigatoria e acontece sempre, e a subclasse implementa apenas o
 * efeito da jogada em {@link #doExecute(MatchContext)}. Isso garante que
 * nenhuma acao concreta possa, por esquecimento, executar-se em estado
 * invalido.</p>
 */
public abstract class AbstractGameAction implements GameAction {

    private final String name;
    private final Player actor;

    /**
     * @param name  identificador curto da acao
     * @param actor jogador que executa a acao
     * @throws IllegalArgumentException se o nome for nulo ou em branco
     * @throws NullPointerException     se o jogador for nulo
     */
    protected AbstractGameAction(String name, Player actor) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("O nome da acao nao pode ser nulo ou vazio.");
        }
        this.name = name;
        this.actor = Objects.requireNonNull(actor, "A acao precisa de um jogador executor.");
    }

    @Override
    public final String getName() {
        return name;
    }

    @Override
    public final Player getActor() {
        return actor;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Por padrao toda acao e legal; subclasses restringem quando
     * necessario.</p>
     */
    @Override
    public boolean isLegal(MatchContext context) {
        return true;
    }

    @Override
    public String getDescription() {
        return name;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Metodo final: valida, delega para {@link #doExecute(MatchContext)} e
     * so entao conclui. Subclasses nao podem burlar a validacao.</p>
     */
    @Override
    public final void execute(MatchContext context) {
        if (context == null) {
            throw new IllegalArgumentException("O contexto da partida nao pode ser nulo.");
        }
        if (!isLegal(context)) {
            throw new InvalidMoveException(
                    "A acao " + name + " nao e permitida para " + actor.getName() + " neste momento.");
        }
        doExecute(context);
    }

    /**
     * Efeito concreto da jogada sobre o estado da partida.
     *
     * @param context estado corrente da partida, ja validado
     */
    protected abstract void doExecute(MatchContext context);

    @Override
    public String toString() {
        return getDescription();
    }
}
