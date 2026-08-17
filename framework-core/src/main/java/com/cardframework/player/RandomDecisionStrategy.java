package com.cardframework.player;

import com.cardframework.action.GameAction;
import com.cardframework.match.MatchContext;
import java.util.List;
import java.util.Random;

/**
 * Estrategia automatizada que sorteia uniformemente uma das acoes legais.
 *
 * <p>Serve como oponente basico para qualquer jogo, sem conhecer suas regras -
 * demonstracao pratica de que o framework separa "o que pode ser feito"
 * (regras) de "o que sera feito" (estrategia).</p>
 */
public class RandomDecisionStrategy implements DecisionStrategy {

    private final Random random;

    /** Cria a estrategia com sorteio nao determinista. */
    public RandomDecisionStrategy() {
        this(new Random());
    }

    /**
     * Cria a estrategia com semente fixa, para partidas reproduziveis.
     *
     * @param seed semente do gerador
     */
    public RandomDecisionStrategy(long seed) {
        this(new Random(seed));
    }

    /**
     * @param random gerador de numeros aleatorios
     * @throws IllegalArgumentException se {@code random} for nulo
     */
    public RandomDecisionStrategy(Random random) {
        if (random == null) {
            throw new IllegalArgumentException("O gerador aleatorio nao pode ser nulo.");
        }
        this.random = random;
    }

    @Override
    public GameAction decide(MatchContext context, Player player, List<GameAction> legalActions) {
        return legalActions.get(random.nextInt(legalActions.size()));
    }

    @Override
    public String getName() {
        return "aleatoria";
    }
}
