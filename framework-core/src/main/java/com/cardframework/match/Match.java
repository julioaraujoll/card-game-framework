package com.cardframework.match;

import com.cardframework.exception.IllegalMatchStateException;
import java.util.Optional;

/**
 * Abstracao de partida: o motor que conduz o jogo do inicio ao fim.
 *
 * <p>A API oferece dois modos de execucao, atendendo tanto ao jogo de console
 * quanto ao backend REST:</p>
 * <ul>
 *   <li>{@link #play()} executa a partida ate o fim (uso tipico do console);</li>
 *   <li>{@link #step()} executa um unico passo e devolve o controle, permitindo
 *       que uma requisicao HTTP avance a partida em um turno por vez.</li>
 * </ul>
 *
 * @see AbstractMatch
 * @see MatchBuilder
 */
public interface Match {

    /**
     * Inicia a partida, executando a fase inicial.
     *
     * @throws IllegalMatchStateException se a partida ja tiver sido iniciada
     */
    void start();

    /**
     * Executa um unico passo da fase corrente.
     *
     * @throws IllegalMatchStateException se a partida nao estiver em andamento
     */
    void step();

    /**
     * Executa a partida ate o encerramento.
     *
     * @return o resultado apurado
     * @throws IllegalMatchStateException se a partida terminar sem resultado
     */
    MatchResult play();

    /** Encerra a partida antes do fim natural, sem apurar vencedor. */
    void abort();

    /**
     * @return {@code true} se a partida ja terminou ou foi abortada
     */
    boolean isFinished();

    /**
     * @return situacao macro da partida
     */
    MatchStatus getStatus();

    /**
     * @return resultado, disponivel apenas apos o encerramento
     */
    Optional<MatchResult> getResult();

    /**
     * @return estado compartilhado da partida
     */
    MatchContext getContext();

    /**
     * @return nome da fase corrente
     */
    String getCurrentPhaseName();
}
