package com.blackjack.model;

/**
 * Representa os possiveis estados de uma mao de Blackjack.
 */
public enum HandStatus {
    ACTIVE,
    STOOD,
    BUST,
    BLACKJACK,
    WIN,
    LOSS,
    PUSH
}
