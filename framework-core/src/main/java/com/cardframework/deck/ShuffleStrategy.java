package com.cardframework.deck;

import com.cardframework.card.Card;
import java.util.List;

/**
 * STRATEGY - algoritmo de embaralhamento.
 *
 * <p><b>PONTO DE EXTENSAO 2 - forma de embaralhar.</b> Jogos podem trocar o
 * algoritmo sem alterar {@link Deck}: embaralhamento aleatorio, com semente
 * fixa (para testes deterministicos e replay), ordenado ou qualquer variacao
 * (riffle, corte simples).</p>
 *
 * <p>Problema resolvido: evitar condicionais do tipo {@code if (tipoDeJogo ==
 * ...)} dentro do baralho, mantendo alta coesao e obedecendo ao Principio
 * Aberto/Fechado.</p>
 */
@FunctionalInterface
public interface ShuffleStrategy {

    /**
     * Reordena a lista recebida no proprio lugar.
     *
     * @param cards lista mutavel de cartas do baralho
     */
    void shuffle(List<Card> cards);
}
