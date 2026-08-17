package com.cardframework.action;

import com.cardframework.card.Card;
import com.cardframework.event.GameEvent;
import com.cardframework.event.GameEventType;
import com.cardframework.match.MatchContext;
import com.cardframework.player.Player;
import java.util.Map;
import java.util.Objects;

/**
 * Acao reutilizavel: jogar uma carta da mao em uma pilha da mesa.
 *
 * <p>A pilha de destino e identificada por nome, o que permite reutilizar a
 * mesma acao para descarte (Uno), vaza (Truco) ou mesa comunitaria (Poker).</p>
 */
public class PlayCardAction extends AbstractGameAction {

    private final Card card;
    private final String targetPile;

    /**
     * Joga a carta na pilha de descarte padrao.
     *
     * @param actor jogador que joga
     * @param card  carta jogada
     */
    public PlayCardAction(Player actor, Card card) {
        this(actor, card, MatchContext.DISCARD_PILE);
    }

    /**
     * Joga a carta em uma pilha especifica.
     *
     * @param actor      jogador que joga
     * @param card       carta jogada
     * @param targetPile nome da pilha de destino
     * @throws NullPointerException     se a carta for nula
     * @throws IllegalArgumentException se o nome da pilha for nulo ou em branco
     */
    public PlayCardAction(Player actor, Card card, String targetPile) {
        super("jogar", actor);
        this.card = Objects.requireNonNull(card, "A carta jogada nao pode ser nula.");
        if (targetPile == null || targetPile.isBlank()) {
            throw new IllegalArgumentException("O nome da pilha de destino nao pode ser nulo ou vazio.");
        }
        this.targetPile = targetPile;
    }

    /**
     * @return carta que sera jogada
     */
    public Card getCard() {
        return card;
    }

    /**
     * @return nome da pilha de destino
     */
    public String getTargetPile() {
        return targetPile;
    }

    @Override
    public String getDescription() {
        return "Jogar " + card.getDisplayName();
    }

    /**
     * {@inheritDoc}
     *
     * <p>So e legal se a carta ainda estiver na mao do jogador.</p>
     */
    @Override
    public boolean isLegal(MatchContext context) {
        return getActor().getHand().contains(card);
    }

    @Override
    protected void doExecute(MatchContext context) {
        Card played = getActor().getHand().remove(card);
        context.getPile(targetPile).push(played);
        context.publish(GameEvent.of(GameEventType.CARD_PLAYED,
                getActor().getName() + " jogou " + played.getDisplayName() + ".",
                Map.of("playerId", getActor().getId(),
                        "cardId", played.getId(),
                        "pile", targetPile)));
    }
}
