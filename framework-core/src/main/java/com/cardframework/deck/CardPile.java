package com.cardframework.deck;

import com.cardframework.card.Card;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

/**
 * Pilha nomeada de cartas visiveis na mesa (descarte, monte de compra
 * secundario, vaza do Truco, cartas comunitarias do Poker).
 *
 * <p>Componente reutilizavel: a partida mantem um mapa de pilhas identificadas
 * por nome, de modo que cada jogo cria as pilhas de que precisa sem alterar o
 * nucleo.</p>
 */
public class CardPile implements Iterable<Card> {

    private final String name;
    private final Deque<Card> cards = new ArrayDeque<>();

    /**
     * Cria uma pilha vazia.
     *
     * @param name identificador da pilha (por exemplo {@code descarte})
     * @throws IllegalArgumentException se o nome for nulo ou em branco
     */
    public CardPile(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("O nome da pilha nao pode ser nulo ou vazio.");
        }
        this.name = name;
    }

    /**
     * @return identificador da pilha
     */
    public String getName() {
        return name;
    }

    /**
     * Empilha uma carta no topo.
     *
     * @param card carta a empilhar
     * @throws IllegalArgumentException se a carta for nula
     */
    public void push(Card card) {
        if (card == null) {
            throw new IllegalArgumentException("Nao e possivel empilhar uma carta nula.");
        }
        cards.addFirst(card);
    }

    /**
     * Remove e devolve a carta do topo.
     *
     * @return a carta do topo, ou {@link Optional#empty()} se a pilha estiver
     *         vazia
     */
    public Optional<Card> pop() {
        return Optional.ofNullable(cards.pollFirst());
    }

    /**
     * Consulta a carta do topo sem remove-la.
     *
     * @return a carta do topo, ou {@link Optional#empty()} se a pilha estiver
     *         vazia
     */
    public Optional<Card> peek() {
        return Optional.ofNullable(cards.peekFirst());
    }

    /**
     * Remove todas as cartas da pilha e as devolve.
     *
     * @return lista imutavel com as cartas removidas, do topo para o fundo
     */
    public List<Card> drain() {
        List<Card> drained = new ArrayList<>(cards);
        cards.clear();
        return List.copyOf(drained);
    }

    /**
     * @return quantidade de cartas na pilha
     */
    public int size() {
        return cards.size();
    }

    /**
     * @return {@code true} se a pilha estiver vazia
     */
    public boolean isEmpty() {
        return cards.isEmpty();
    }

    /**
     * @return lista imutavel com o conteudo atual, do topo para o fundo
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
        return "CardPile[" + name + ", " + cards.size() + " cartas]";
    }
}
