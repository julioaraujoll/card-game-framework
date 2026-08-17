package com.cardframework.deck;

import com.cardframework.card.Card;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Embaralhamento aleatorio padrao (algoritmo de Fisher-Yates, via
 * {@link Collections#shuffle(List, Random)}).
 *
 * <p>O construtor com semente permite partidas reproduziveis, recurso
 * essencial para testes automatizados e para replay de partidas na API.</p>
 */
public class RandomShuffleStrategy implements ShuffleStrategy {

    private final Random random;

    /** Cria a estrategia com fonte aleatoria nao determinista. */
    public RandomShuffleStrategy() {
        this(new Random());
    }

    /**
     * Cria a estrategia com semente fixa, produzindo embaralhamentos
     * reproduziveis.
     *
     * @param seed semente do gerador
     */
    public RandomShuffleStrategy(long seed) {
        this(new Random(seed));
    }

    /**
     * Cria a estrategia com um gerador especifico.
     *
     * @param random gerador de numeros aleatorios
     * @throws IllegalArgumentException se {@code random} for nulo
     */
    public RandomShuffleStrategy(Random random) {
        if (random == null) {
            throw new IllegalArgumentException("O gerador aleatorio nao pode ser nulo.");
        }
        this.random = random;
    }

    @Override
    public void shuffle(List<Card> cards) {
        Collections.shuffle(cards, random);
    }
}
