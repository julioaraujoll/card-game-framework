package com.cardframework.factory;

import com.cardframework.card.Card;
import com.cardframework.exception.RuleConfigurationException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Implementacao base de {@link CardFactory}.
 *
 * <p>Aplica TEMPLATE METHOD sobre o sorteio: a logica de escolha aleatoria fica
 * aqui e a subclasse informa apenas o catalogo, atraves de
 * {@link #createFullSet()}. Assim, qualquer jogo ganha geracao aleatoria de
 * cartas de graca.</p>
 *
 * <p>O gerador aleatorio pode receber semente fixa, tornando a geracao
 * reproduzivel em testes automatizados.</p>
 */
public abstract class AbstractCardFactory implements CardFactory {

    private final Random random;

    /** Cria a fabrica com fonte aleatoria nao determinista. */
    protected AbstractCardFactory() {
        this(new Random());
    }

    /**
     * Cria a fabrica com semente fixa.
     *
     * @param seed semente do gerador aleatorio
     */
    protected AbstractCardFactory(long seed) {
        this(new Random(seed));
    }

    /**
     * Cria a fabrica com um gerador especifico.
     *
     * @param random gerador de numeros aleatorios
     * @throws IllegalArgumentException se {@code random} for nulo
     */
    protected AbstractCardFactory(Random random) {
        if (random == null) {
            throw new IllegalArgumentException("O gerador aleatorio nao pode ser nulo.");
        }
        this.random = random;
    }

    /**
     * @return gerador aleatorio disponivel para as subclasses
     */
    protected final Random random() {
        return random;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Sorteia uniformemente uma carta do catalogo devolvido por
     * {@link #createFullSet()}.</p>
     *
     * @throws RuleConfigurationException se o catalogo estiver vazio
     */
    @Override
    public Card createRandomCard() {
        List<Card> catalog = createFullSet();
        if (catalog == null || catalog.isEmpty()) {
            throw new RuleConfigurationException(
                    "A fabrica " + getFactoryName() + " nao produziu nenhuma carta.");
        }
        return catalog.get(random.nextInt(catalog.size()));
    }

    /**
     * {@inheritDoc}
     *
     * <p>As cartas sorteadas podem repetir-se, pois o sorteio e feito com
     * reposicao.</p>
     */
    @Override
    public List<Card> createRandomCards(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("A quantidade de cartas nao pode ser negativa.");
        }
        List<Card> generated = new ArrayList<>(quantity);
        for (int i = 0; i < quantity; i++) {
            generated.add(createRandomCard());
        }
        return List.copyOf(generated);
    }

    @Override
    public String getFactoryName() {
        return getClass().getSimpleName();
    }
}
