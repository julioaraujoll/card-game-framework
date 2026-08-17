package com.cardframework.deck;

import com.cardframework.card.Card;
import com.cardframework.exception.EmptyDeckException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

/**
 * Implementacao padrao de {@link Deck}, baseada em {@link ArrayDeque}.
 *
 * <p>Atende a praticamente todos os jogos de cartas: o que muda entre eles nao
 * e a estrutura do monte, e sim quais cartas o compoem (responsabilidade das
 * fabricas) e como ele e embaralhado (responsabilidade da
 * {@link ShuffleStrategy}). Por isso a classe e concreta e reutilizavel, e nao
 * um ponto de extensao obrigatorio.</p>
 */
public class StandardDeck implements Deck {

    private final Deque<Card> cards = new ArrayDeque<>();
    private final ShuffleStrategy shuffleStrategy;

    /**
     * Cria o baralho com embaralhamento aleatorio padrao.
     *
     * @param initialCards cartas iniciais, do topo para o fundo
     */
    public StandardDeck(Collection<? extends Card> initialCards) {
        this(initialCards, new RandomShuffleStrategy());
    }

    /**
     * Cria o baralho definindo a estrategia de embaralhamento.
     *
     * @param initialCards    cartas iniciais, do topo para o fundo
     * @param shuffleStrategy algoritmo de embaralhamento
     * @throws IllegalArgumentException se algum argumento for nulo
     */
    public StandardDeck(Collection<? extends Card> initialCards, ShuffleStrategy shuffleStrategy) {
        if (shuffleStrategy == null) {
            throw new IllegalArgumentException("A estrategia de embaralhamento nao pode ser nula.");
        }
        this.shuffleStrategy = shuffleStrategy;
        addAll(initialCards);
    }

    @Override
    public Card draw() {
        Card card = cards.pollFirst();
        if (card == null) {
            throw new EmptyDeckException("Nao ha cartas disponiveis para compra no baralho.");
        }
        return card;
    }

    @Override
    public List<Card> draw(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("A quantidade de cartas nao pode ser negativa.");
        }
        if (quantity > cards.size()) {
            throw new EmptyDeckException(
                    "O baralho possui " + cards.size() + " carta(s), mas foram solicitadas " + quantity + ".");
        }
        List<Card> drawn = new ArrayList<>(quantity);
        for (int i = 0; i < quantity; i++) {
            drawn.add(draw());
        }
        return List.copyOf(drawn);
    }

    @Override
    public Optional<Card> peek() {
        return Optional.ofNullable(cards.peekFirst());
    }

    @Override
    public void addToTop(Card card) {
        requireCard(card);
        cards.addFirst(card);
    }

    @Override
    public void addToBottom(Card card) {
        requireCard(card);
        cards.addLast(card);
    }

    @Override
    public void addAll(Collection<? extends Card> newCards) {
        if (newCards == null) {
            throw new IllegalArgumentException("A colecao de cartas nao pode ser nula.");
        }
        for (Card card : newCards) {
            addToBottom(card);
        }
    }

    @Override
    public void shuffle() {
        shuffle(shuffleStrategy);
    }

    @Override
    public void shuffle(ShuffleStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("A estrategia de embaralhamento nao pode ser nula.");
        }
        List<Card> working = new ArrayList<>(cards);
        strategy.shuffle(working);
        cards.clear();
        cards.addAll(working);
    }

    @Override
    public int size() {
        return cards.size();
    }

    @Override
    public boolean isEmpty() {
        return cards.isEmpty();
    }

    @Override
    public List<Card> getCards() {
        return List.copyOf(cards);
    }

    @Override
    public void reset(Collection<? extends Card> newCards) {
        if (newCards == null) {
            throw new IllegalArgumentException("A colecao de cartas nao pode ser nula.");
        }
        cards.clear();
        addAll(newCards);
    }

    /**
     * Percorre as cartas do topo para o fundo sobre uma copia imutavel, de modo
     * que a colecao interna jamais seja modificada por quem itera.
     *
     * @return iterador somente leitura
     */
    @Override
    public Iterator<Card> iterator() {
        return getCards().iterator();
    }

    private void requireCard(Card card) {
        if (card == null) {
            throw new IllegalArgumentException("Nao e possivel inserir uma carta nula no baralho.");
        }
    }

    @Override
    public String toString() {
        return "StandardDeck[" + cards.size() + " cartas]";
    }
}
