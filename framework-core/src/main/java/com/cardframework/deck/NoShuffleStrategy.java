package com.cardframework.deck;

import com.cardframework.card.Card;
import java.util.List;

/**
 * Estrategia nula (Null Object): mantem a ordem original das cartas.
 *
 * <p>Util para jogos com baralho ordenado, para depuracao e para testes
 * automatizados que precisam de ordem previsivel.</p>
 */
public class NoShuffleStrategy implements ShuffleStrategy {

    @Override
    public void shuffle(List<Card> cards) {
        // Intencionalmente vazio: a ordem original e preservada.
    }
}
