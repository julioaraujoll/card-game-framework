package com.cardframework.match;

/**
 * Situacao macro de uma partida.
 *
 * <p>Nao confundir com {@link GamePhase}: o status responde "a partida ja
 * comecou/terminou?" e e usado para validar o ciclo de vida; a fase responde
 * "o que esta acontecendo agora?" e e trocavel por cada jogo.</p>
 */
public enum MatchStatus {

    /** Partida criada, mas ainda nao iniciada. */
    NOT_STARTED,
    /** Partida em andamento. */
    RUNNING,
    /** Partida concluida, com resultado disponivel. */
    FINISHED,
    /** Partida interrompida antes da conclusao. */
    ABORTED
}
