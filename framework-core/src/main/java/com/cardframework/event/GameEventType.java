package com.cardframework.event;

/**
 * Tipos de evento publicados durante uma partida.
 *
 * <p>Cobrem o ciclo de vida completo. Eventos especificos de um jogo (por
 * exemplo "Uno gritado" ou "truco pedido") usam {@link #CUSTOM} com a descricao
 * e os dados no payload, de modo que o enum nao precise ser alterado a cada
 * novo jogo.</p>
 */
public enum GameEventType {

    /** Partida iniciada. */
    MATCH_STARTED,
    /** Partida encerrada, com resultado disponivel. */
    MATCH_ENDED,
    /** Troca de fase (estado) da partida. */
    PHASE_CHANGED,
    /** Inicio do turno de um jogador. */
    TURN_STARTED,
    /** Fim do turno de um jogador. */
    TURN_ENDED,
    /** Cartas distribuidas na preparacao da partida. */
    CARDS_DEALT,
    /** Carta comprada do baralho. */
    CARD_DRAWN,
    /** Carta jogada na mesa. */
    CARD_PLAYED,
    /** Jogador passou a vez. */
    PLAYER_PASSED,
    /** Pontuacao de um jogador alterada. */
    SCORE_CHANGED,
    /** Tentativa de jogada invalida. */
    INVALID_MOVE,
    /** Evento especifico de um jogo concreto. */
    CUSTOM
}
