package com.blackjack.rules;

import com.blackjack.action.BetAction;
import com.blackjack.action.DoubleDownAction;
import com.blackjack.action.HitAction;
import com.blackjack.action.SplitAction;
import com.blackjack.action.StandAction;
import com.blackjack.config.BlackjackConfig;
import com.blackjack.model.BlackjackHand;
import com.blackjack.model.BlackjackMatchState;
import com.cardframework.action.GameAction;
import com.cardframework.deck.RandomShuffleStrategy;
import com.cardframework.exception.RuleConfigurationException;
import com.cardframework.factory.DeckFactory;
import com.cardframework.factory.StandardCardFactory;
import com.cardframework.factory.StandardDeckFactory;
import com.cardframework.match.MatchContext;
import com.cardframework.player.Player;
import com.cardframework.rules.AbstractGameRules;
import com.cardframework.rules.DealStrategy;
import com.cardframework.rules.WinCondition;
import java.util.ArrayList;
import java.util.List;

/**
 * Regras do jogo Blackjack.
 *
 * <p>O fluxo da rodada (apostas, distribuicao, verificacao de Blackjack,
 * turnos dos jogadores, turno do dealer e liquidacao) e conduzido por fases
 * proprias do Blackjack ({@link BlackjackBettingPhase} e seguintes), ligadas
 * via {@code MatchBuilder#withInitialPhase}. Esta classe permanece o unico
 * ponto de configuracao das decisoes especificas do jogo (baralho,
 * distribuicao, criterio de vitoria e acoes legais), como pede
 * {@link com.cardframework.rules.GameRules}.</p>
 */
public class BlackjackRules extends AbstractGameRules {
    private final BlackjackConfig config;
    private final BlackjackMatchState matchState;

    public BlackjackRules(BlackjackConfig config, BlackjackMatchState matchState) {
        this.config = config;
        this.matchState = matchState;
    }

    @Override
    public String getGameName() {
        return "Blackjack";
    }

    @Override
    public int getMinPlayers() {
        return 1;
    }

    @Override
    public int getMaxPlayers() {
        return 7;
    }

    @Override
    public DeckFactory getDeckFactory() {
        return new StandardDeckFactory(new StandardCardFactory(), config.deckCount(), true, new RandomShuffleStrategy());
    }

    @Override
    public DealStrategy getDealStrategy() {
        return new BlackjackDealStrategy(matchState);
    }

    @Override
    public WinCondition getWinCondition() {
        return new BlackjackWinCondition(matchState, config);
    }

    @Override
    public List<GameAction> getLegalActions(MatchContext context, Player player) {
        if (matchState.isAwaitingBet()) {
            return betOptions(player);
        }

        BlackjackHand hand = matchState.getCurrentHand();
        if (hand == null) {
            throw new RuleConfigurationException(
                    "Nenhuma mao esta sendo decidida para " + player.getName() + ".");
        }

        List<GameAction> actions = new ArrayList<>();
        actions.add(new HitAction(player));
        actions.add(new StandAction(player));

        boolean initialTwoCards = hand.getCards().size() == 2;
        int bankroll = matchState.getBankroll(player.getId());

        if (config.allowDoubleDown() && initialTwoCards
                && (!hand.isFromSplit() || config.allowDoubleAfterSplit())
                && bankroll >= hand.getBet()) {
            actions.add(new DoubleDownAction(player));
        }

        if (config.allowSplit() && initialTwoCards && !hand.isFromSplit()
                && BlackjackHand.blackjackValueOf(hand.getCards().get(0)) == BlackjackHand.blackjackValueOf(hand.getCards().get(1))
                && bankroll >= hand.getBet()) {
            actions.add(new SplitAction(player, config.allowHitSplitAces()));
        }

        return actions;
    }

    private List<GameAction> betOptions(Player player) {
        int bankroll = matchState.getBankroll(player.getId());
        int min = config.minBet();

        List<Integer> amounts = new ArrayList<>();
        for (int multiplier : new int[] {1, 2, 5, 10}) {
            int amount = min * multiplier;
            if (amount <= bankroll && !amounts.contains(amount)) {
                amounts.add(amount);
            }
        }
        if (!amounts.contains(bankroll)) {
            amounts.add(bankroll);
        }

        List<GameAction> actions = new ArrayList<>();
        for (int amount : amounts) {
            actions.add(new BetAction(player, amount));
        }
        return actions;
    }
}
