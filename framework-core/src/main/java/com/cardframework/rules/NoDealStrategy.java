package com.cardframework.rules;

import com.cardframework.deck.Deck;
import com.cardframework.player.Player;
import java.util.List;

/**
 * Estrategia nula (Null Object): nenhuma carta e distribuida no inicio.
 *
 * <p>Atende a jogos em que os jogadores compram durante os turnos, e evita que
 * as regras precisem tratar {@code null} como "sem distribuicao".</p>
 */
public class NoDealStrategy implements DealStrategy {

    @Override
    public void deal(Deck deck, List<Player> players) {
        // Intencionalmente vazio.
    }
}
