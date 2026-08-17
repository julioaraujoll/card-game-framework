package com.cardframework.match;

import com.cardframework.event.GameEvent;
import com.cardframework.event.GameEventType;
import com.cardframework.exception.IllegalMatchStateException;
import com.cardframework.exception.InvalidPlayerCountException;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * TEMPLATE METHOD - esqueleto de execucao de uma partida.
 *
 * <p>Os metodos {@link #start()}, {@link #step()} e {@link #play()} sao finais:
 * definem a ordem invariante do ciclo de vida (validar jogadores, entrar na
 * fase inicial, executar fases, encerrar) e garantem que nenhum jogo possa
 * quebrar essas invariantes. O que varia entra por dois ganchos:
 * {@link #initialPhase()}, obrigatorio, e {@link #validatePlayers()},
 * opcional.</p>
 *
 * <p><b>PONTO DE EXTENSAO 9 - motor da partida.</b> Jogos com ciclo de vida
 * atipico (melhor de tres, torneio) podem herdar desta classe; a maioria usa
 * {@link DefaultMatch} apenas trocando as fases.</p>
 */
public abstract class AbstractMatch implements Match {

    /** Limite de passos por partida, protecao contra fases que nao terminam. */
    private static final int MAX_STEPS = 100_000;

    private final MatchContext context;
    private GamePhase currentPhase;

    /**
     * @param context estado compartilhado da partida
     * @throws NullPointerException se o contexto for nulo
     */
    protected AbstractMatch(MatchContext context) {
        this.context = Objects.requireNonNull(context, "O contexto da partida nao pode ser nulo.");
    }

    /**
     * Gancho obrigatorio: primeira fase da partida.
     *
     * @return fase inicial
     */
    protected abstract GamePhase initialPhase();

    /**
     * Gancho opcional de validacao previa dos jogadores.
     *
     * <p>A implementacao padrao confere a quantidade de jogadores contra os
     * limites declarados pelas regras.</p>
     *
     * @throws InvalidPlayerCountException se a quantidade for invalida
     */
    protected void validatePlayers() {
        int total = context.getPlayers().size();
        int min = context.getRules().getMinPlayers();
        int max = context.getRules().getMaxPlayers();
        if (total < min || total > max) {
            throw new InvalidPlayerCountException("O jogo " + context.getRules().getGameName()
                    + " aceita de " + min + " a " + max + " jogadores, mas foram informados " + total + ".");
        }
    }

    @Override
    public final void start() {
        if (context.getStatus() != MatchStatus.NOT_STARTED) {
            throw new IllegalMatchStateException("Esta partida ja foi iniciada.");
        }
        validatePlayers();
        context.setStatus(MatchStatus.RUNNING);
        currentPhase = Objects.requireNonNull(initialPhase(), "A fase inicial nao pode ser nula.");
        context.setCurrentPhaseName(currentPhase.getName());
        currentPhase.onEnter(context);
    }

    @Override
    public final void step() {
        if (context.getStatus() != MatchStatus.RUNNING) {
            throw new IllegalMatchStateException(
                    "A partida nao esta em andamento (situacao atual: " + context.getStatus() + ").");
        }
        if (currentPhase == null) {
            throw new IllegalMatchStateException("Nao ha fase corrente para executar.");
        }

        GamePhase nextPhase = currentPhase.execute(context);
        if (nextPhase == currentPhase) {
            return;
        }

        currentPhase.onExit(context);
        currentPhase = nextPhase;

        if (nextPhase == null) {
            if (context.getStatus() == MatchStatus.RUNNING) {
                context.setStatus(MatchStatus.FINISHED);
            }
            return;
        }

        context.setCurrentPhaseName(nextPhase.getName());
        context.publish(GameEvent.of(GameEventType.PHASE_CHANGED,
                "Fase atual: " + nextPhase.getName() + ".",
                Map.of("phase", nextPhase.getName())));
        nextPhase.onEnter(context);
    }

    @Override
    public final MatchResult play() {
        if (context.getStatus() == MatchStatus.NOT_STARTED) {
            start();
        }
        int steps = 0;
        while (!isFinished()) {
            step();
            if (++steps > MAX_STEPS) {
                throw new IllegalMatchStateException("A partida excedeu " + MAX_STEPS
                        + " passos sem encerrar. Verifique a condicao de vitoria do jogo.");
            }
        }
        return context.getResult().orElseThrow(() -> new IllegalMatchStateException(
                "A partida foi encerrada sem resultado apurado."));
    }

    @Override
    public final void abort() {
        if (isFinished()) {
            return;
        }
        context.setStatus(MatchStatus.ABORTED);
        currentPhase = null;
    }

    @Override
    public final boolean isFinished() {
        return context.getStatus() == MatchStatus.FINISHED
                || context.getStatus() == MatchStatus.ABORTED;
    }

    @Override
    public final MatchStatus getStatus() {
        return context.getStatus();
    }

    @Override
    public final Optional<MatchResult> getResult() {
        return context.getResult();
    }

    @Override
    public final MatchContext getContext() {
        return context;
    }

    @Override
    public final String getCurrentPhaseName() {
        return context.getCurrentPhaseName();
    }
}
