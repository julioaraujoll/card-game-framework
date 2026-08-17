package com.cardframework.hand;

import com.cardframework.card.Card;
import com.cardframework.exception.CardNotFoundException;
import com.cardframework.exception.HandFullException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

/**
 * Mao de cartas de um jogador.
 *
 * <p>E o Especialista na Informacao sobre as cartas que o jogador possui:
 * apenas a mao adiciona, remove e consulta essas cartas. A colecao interna
 * nunca e exposta - {@link #getCards()} devolve copia imutavel -, o que impede
 * que regras ou estrategias corrompam o estado do jogador.</p>
 *
 * <p>A classe e concreta e reutilizavel por todos os jogos; o que varia
 * (limite de cartas) e parametro, nao heranca.</p>
 */
public class Hand implements Iterable<Card> {

    /** Valor usado para indicar mao sem limite de cartas. */
    public static final int UNLIMITED = Integer.MAX_VALUE;

    private final List<Card> cards = new ArrayList<>();
    private final int maxSize;

    /** Cria uma mao sem limite de cartas. */
    public Hand() {
        this(UNLIMITED);
    }

    /**
     * Cria uma mao com limite maximo de cartas.
     *
     * @param maxSize numero maximo de cartas; use {@link #UNLIMITED} para
     *                ilimitado
     * @throws IllegalArgumentException se {@code maxSize} nao for positivo
     */
    public Hand(int maxSize) {
        if (maxSize <= 0) {
            throw new IllegalArgumentException("O tamanho maximo da mao deve ser positivo.");
        }
        this.maxSize = maxSize;
    }

    /**
     * Adiciona uma carta a mao.
     *
     * @param card carta a adicionar
     * @throws IllegalArgumentException se a carta for nula
     * @throws HandFullException        se a mao ja estiver cheia
     */
    public void add(Card card) {
        if (card == null) {
            throw new IllegalArgumentException("Nao e possivel adicionar uma carta nula a mao.");
        }
        if (isFull()) {
            throw new HandFullException("A mao ja possui o maximo de " + maxSize + " carta(s).");
        }
        cards.add(card);
    }

    /**
     * Adiciona varias cartas a mao.
     *
     * @param newCards cartas a adicionar
     * @throws IllegalArgumentException se a colecao ou algum elemento for nulo
     * @throws HandFullException        se o limite for excedido
     */
    public void addAll(Collection<? extends Card> newCards) {
        if (newCards == null) {
            throw new IllegalArgumentException("A colecao de cartas nao pode ser nula.");
        }
        newCards.forEach(this::add);
    }

    /**
     * Remove uma carta da mao.
     *
     * @param card carta a remover
     * @return a carta removida
     * @throws CardNotFoundException se a carta nao estiver na mao
     */
    public Card remove(Card card) {
        if (card == null) {
            throw new IllegalArgumentException("Nao e possivel remover uma carta nula da mao.");
        }
        return removeById(card.getId());
    }

    /**
     * Remove da mao a carta com o identificador informado.
     *
     * @param cardId identificador da carta
     * @return a carta removida
     * @throws CardNotFoundException se nao houver carta com esse id
     */
    public Card removeById(String cardId) {
        Iterator<Card> iterator = cards.iterator();
        while (iterator.hasNext()) {
            Card current = iterator.next();
            if (current.getId().equals(cardId)) {
                iterator.remove();
                return current;
            }
        }
        throw new CardNotFoundException("A carta " + cardId + " nao esta na mao do jogador.");
    }

    /**
     * Busca uma carta pelo identificador, sem remove-la.
     *
     * @param cardId identificador da carta
     * @return a carta, se presente
     */
    public Optional<Card> findById(String cardId) {
        return cards.stream().filter(card -> card.getId().equals(cardId)).findFirst();
    }

    /**
     * @param card carta procurada
     * @return {@code true} se a carta estiver na mao
     */
    public boolean contains(Card card) {
        return card != null && findById(card.getId()).isPresent();
    }

    /**
     * Recupera a carta em determinada posicao.
     *
     * @param index posicao, iniciando em zero
     * @return a carta na posicao
     * @throws IndexOutOfBoundsException se o indice for invalido
     */
    public Card get(int index) {
        return cards.get(index);
    }

    /**
     * Ordena a mao segundo o comparador informado.
     *
     * @param comparator criterio de ordenacao (ver
     *                   {@link com.cardframework.card.CardComparators})
     * @throws IllegalArgumentException se o comparador for nulo
     */
    public void sort(Comparator<Card> comparator) {
        if (comparator == null) {
            throw new IllegalArgumentException("O comparador nao pode ser nulo.");
        }
        cards.sort(comparator);
    }

    /**
     * @return quantidade de cartas na mao
     */
    public int size() {
        return cards.size();
    }

    /**
     * @return {@code true} se a mao nao possui cartas
     */
    public boolean isEmpty() {
        return cards.isEmpty();
    }

    /**
     * @return {@code true} se a mao atingiu o limite maximo
     */
    public boolean isFull() {
        return cards.size() >= maxSize;
    }

    /**
     * @return limite maximo de cartas da mao
     */
    public int getMaxSize() {
        return maxSize;
    }

    /** Descarta todas as cartas da mao. */
    public void clear() {
        cards.clear();
    }

    /**
     * @return lista imutavel com as cartas atuais (encapsulamento da colecao
     *         interna)
     */
    public List<Card> getCards() {
        return List.copyOf(cards);
    }

    @Override
    public Iterator<Card> iterator() {
        return getCards().iterator();
    }

    @Override
    public String toString() {
        return getCards().toString();
    }
}
