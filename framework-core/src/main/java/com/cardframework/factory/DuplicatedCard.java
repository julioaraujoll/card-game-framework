package com.cardframework.factory;

import com.cardframework.card.AbstractCard;
import com.cardframework.card.Card;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * DECORATOR simples: representa a n-esima copia de uma carta em baralhos com
 * varios maços.
 *
 * <p>Preserva nome de exibicao e atributos da carta original, mas gera um
 * identificador distinto ({@code ACE-SPADES#2}), respeitando a regra de
 * identidade unica exigida por {@link Card#getId()} sem obrigar cada jogo a
 * tratar duplicatas.</p>
 */
public final class DuplicatedCard extends AbstractCard {

    private final Card original;

    /**
     * @param original carta base
     * @param copy     numero da copia, a partir de 2
     * @throws IllegalArgumentException se a copia for menor que 2
     * @throws NullPointerException     se a carta original for nula
     */
    public DuplicatedCard(Card original, int copy) {
        super(buildId(original, copy), original.isFaceUp());
        this.original = original;
    }

    private static String buildId(Card original, int copy) {
        Objects.requireNonNull(original, "A carta original nao pode ser nula.");
        if (copy < 2) {
            throw new IllegalArgumentException("O numero da copia deve ser maior ou igual a 2.");
        }
        return original.getId() + "#" + copy;
    }

    /**
     * @return carta original que deu origem a esta copia
     */
    public Card getOriginal() {
        return original;
    }

    @Override
    public String getDisplayName() {
        return original.getDisplayName();
    }

    @Override
    protected Map<String, Object> buildAttributes() {
        return new LinkedHashMap<>(original.getAttributes());
    }
}
