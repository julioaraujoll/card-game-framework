package com.cardframework.action;

import com.cardframework.card.Card;
import com.cardframework.event.GameEvent;
import com.cardframework.event.GameEventType;
import com.cardframework.match.MatchContext;
import com.cardframework.player.Player;
import java.util.List;
import java.util.Map;

/**
 * Acao reutilizavel: comprar cartas do baralho para a mao do jogador.
 *
 * <p>Aparece em praticamente todos os jogos (Blackjack, Uno, Poker de saque),
 * por isso e oferecida pronta pelo framework.</p>
 */
public class DrawCardAction extends AbstractGameAction {

    private final int quantity;

    /**
     * Compra uma unica carta.
     *
     * @param actor jogador que compra
     */
    public DrawCardAction(Player actor) {
        this(actor, 1);
    }

    /**
     * Compra varias cartas.
     *
     * @param actor    jogador que compra
     * @param quantity quantidade de cartas
     * @throws IllegalArgumentException se a quantidade nao for positiva
     */
    public DrawCardAction(Player actor, int quantity) {
        super("comprar", actor);
        if (quantity <= 0) {
            throw new IllegalArgumentException("A quantidade comprada deve ser positiva.");
        }
        this.quantity = quantity;
    }

    /**
     * @return quantidade de cartas compradas por esta acao
     */
    public int getQuantity() {
        return quantity;
    }

    @Override
    public String getDescription() {
        return quantity == 1 ? "Comprar 1 carta" : "Comprar " + quantity + " cartas";
    }

    /**
     * {@inheritDoc}
     *
     * <p>So e legal se houver cartas suficientes no baralho e espaco na mao.</p>
     */
    @Override
    public boolean isLegal(MatchContext context) {
        return context.getDeck().size() >= quantity
                && getActor().getHand().size() + quantity <= getActor().getHand().getMaxSize();
    }

    @Override
    protected void doExecute(MatchContext context) {
        List<Card> drawn = context.getDeck().draw(quantity);
        getActor().getHand().addAll(drawn);
        context.publish(GameEvent.of(GameEventType.CARD_DRAWN,
                getActor().getName() + " comprou " + quantity + " carta(s).",
                Map.of("playerId", getActor().getId(), "quantity", quantity)));
    }
}
