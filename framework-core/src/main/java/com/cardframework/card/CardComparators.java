package com.cardframework.card;

import java.util.Comparator;

/**
 * Fabrica de comparadores genericos de cartas.
 *
 * <p>Ordenacao e um comportamento que varia por jogo, portanto o framework nao
 * torna {@link Card} comparavel. Em vez disso oferece comparadores prontos e
 * permite que cada jogo forneca o seu, aplicando Strategy atraves de
 * {@link java.util.Comparator}.</p>
 */
public final class CardComparators {

    private CardComparators() {
        throw new AssertionError("Classe utilitaria nao deve ser instanciada.");
    }

    /**
     * Compara cartas por um atributo publicado em {@link Card#getAttributes()}.
     *
     * <p>Cartas que nao possuem o atributo sao consideradas menores.</p>
     *
     * @param attributeKey chave do atributo
     * @return comparador em ordem crescente
     */
    public static Comparator<Card> byAttribute(String attributeKey) {
        return (first, second) -> {
            Object a = first.getAttributes().get(attributeKey);
            Object b = second.getAttributes().get(attributeKey);
            if (a == null && b == null) {
                return 0;
            }
            if (a == null) {
                return -1;
            }
            if (b == null) {
                return 1;
            }
            if (a instanceof Comparable<?> && a.getClass().isInstance(b)) {
                @SuppressWarnings("unchecked")
                Comparable<Object> comparableA = (Comparable<Object>) a;
                return comparableA.compareTo(b);
            }
            return String.valueOf(a).compareTo(String.valueOf(b));
        };
    }

    /**
     * Compara cartas pelo atributo {@code value}, presente em
     * {@link StandardCard}.
     *
     * @return comparador em ordem crescente de valor
     */
    public static Comparator<Card> byValue() {
        return byAttribute("value");
    }

    /**
     * Compara cartas pelo nome de exibicao.
     *
     * @return comparador alfabetico
     */
    public static Comparator<Card> byDisplayName() {
        return Comparator.comparing(Card::getDisplayName);
    }
}
