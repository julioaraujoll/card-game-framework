package com.cardframework.match;

import java.util.function.Supplier;

/**
 * Implementacao concreta de partida usada pela maioria dos jogos.
 *
 * <p>Recebe a fase inicial por composicao: o jogo troca o fluxo sem herdar de
 * {@link AbstractMatch}. Quando nenhuma fase e informada, usa o fluxo padrao
 * preparacao, distribuicao, turnos e encerramento.</p>
 */
public class DefaultMatch extends AbstractMatch {

    private final Supplier<GamePhase> initialPhaseSupplier;

    /**
     * Cria a partida com o fluxo padrao do framework.
     *
     * @param context estado compartilhado da partida
     */
    public DefaultMatch(MatchContext context) {
        this(context, SetupPhase::new);
    }

    /**
     * Cria a partida com uma fase inicial especifica.
     *
     * @param context              estado compartilhado da partida
     * @param initialPhaseSupplier fornecedor da fase inicial
     * @throws IllegalArgumentException se o fornecedor for nulo
     */
    public DefaultMatch(MatchContext context, Supplier<GamePhase> initialPhaseSupplier) {
        super(context);
        if (initialPhaseSupplier == null) {
            throw new IllegalArgumentException("O fornecedor da fase inicial nao pode ser nulo.");
        }
        this.initialPhaseSupplier = initialPhaseSupplier;
    }

    @Override
    protected GamePhase initialPhase() {
        return initialPhaseSupplier.get();
    }
}
