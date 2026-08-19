package com.blackjack;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.blackjack.config.BlackjackConfig;
import com.blackjack.model.BlackjackMatchState;
import com.blackjack.model.HandStatus;
import com.blackjack.rules.BlackjackBettingPhase;
import com.blackjack.rules.BlackjackRules;
import com.cardframework.card.Card;
import com.cardframework.card.Rank;
import com.cardframework.card.StandardCard;
import com.cardframework.card.Suit;
import com.cardframework.deck.Deck;
import com.cardframework.deck.DeckBuilder;
import com.cardframework.io.ScriptedInputProvider;
import com.cardframework.match.Match;
import com.cardframework.match.MatchBuilder;
import com.cardframework.match.MatchResult;
import com.cardframework.player.HumanPlayer;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Partidas completas de ponta a ponta, com baralho fixo (sem embaralhar) e
 * decisoes roteirizadas, reproduzindo os exemplos numericos de
 * docs/BLACKJACK-RULES.md (secoes 27, 28 e 29) para provar que o Blackjack
 * consome corretamente o framework (Deck, MatchContext, GameAction,
 * DecisionStrategy, GamePhase, WinCondition) de ponta a ponta.
 */
class BlackjackRoundTest {

    private static Card card(Rank rank, Suit suit) {
        return new StandardCard(suit, rank);
    }

    private static Deck riggedDeck(Card... cards) {
        return DeckBuilder.newDeck().withCards(List.of(cards)).build();
    }

    private Match buildMatch(BlackjackConfig config, BlackjackMatchState state, HumanPlayer player, Deck deck) {
        BlackjackRules rules = new BlackjackRules(config, state);
        Match match = MatchBuilder.forGame(rules)
                .withPlayer(player)
                .withDeck(deck)
                .withInitialPhase(BlackjackBettingPhase::new)
                .build();
        match.getContext().putState("blackjack_state", state);
        match.getContext().putState("blackjack_config", config);
        return match;
    }

    @Test
    void dealerBustGivesPlayerTheWin() {
        // Reproduz o exemplo da secao 27: jogador 10+6, hit(4)->20, stand;
        // dealer 9+7=16<17, hit(8)->24, BUST. Aposta 100 -> retorno 200.
        Deck deck = riggedDeck(
                card(Rank.TEN, Suit.SPADES),
                card(Rank.NINE, Suit.HEARTS),
                card(Rank.SIX, Suit.SPADES),
                card(Rank.SEVEN, Suit.HEARTS),
                card(Rank.FOUR, Suit.CLUBS),
                card(Rank.EIGHT, Suit.DIAMONDS));

        BlackjackConfig config = BlackjackConfig.defaultRules();
        BlackjackMatchState state = new BlackjackMatchState();
        ScriptedInputProvider input = new ScriptedInputProvider(3, 0, 1); // aposta=100, hit, stand
        HumanPlayer ana = new HumanPlayer("p1", "Ana", input);
        state.registerPlayer(ana, config.initialChips());

        MatchResult result = buildMatch(config, state, ana, deck).play();

        assertEquals(HandStatus.WIN, state.getHands("p1").get(0).getStatus());
        assertEquals(1100, state.getBankroll("p1"));
        assertTrue(result.getWinners().contains(ana));
    }

    @Test
    void playerNaturalBlackjackPaysThreeToTwo() {
        // Reproduz a secao 29: jogador A+K = BLACKJACK, dealer 9+7=16 (sem Blackjack).
        // Aposta 100 -> lucro 150 -> retorno 250.
        Deck deck = riggedDeck(
                card(Rank.ACE, Suit.SPADES),
                card(Rank.NINE, Suit.HEARTS),
                card(Rank.KING, Suit.SPADES),
                card(Rank.SEVEN, Suit.HEARTS),
                card(Rank.FIVE, Suit.CLUBS));

        BlackjackConfig config = BlackjackConfig.defaultRules();
        BlackjackMatchState state = new BlackjackMatchState();
        ScriptedInputProvider input = new ScriptedInputProvider(3); // aposta=100
        HumanPlayer ana = new HumanPlayer("p1", "Ana", input);
        state.registerPlayer(ana, config.initialChips());

        buildMatch(config, state, ana, deck).play();

        assertEquals(HandStatus.BLACKJACK, state.getHands("p1").get(0).getStatus());
        assertEquals(1150, state.getBankroll("p1"));
    }

    @Test
    void dealerBlackjackResolvesImmediatelyWithoutPlayerActions() {
        // Dealer A+K = BLACKJACK; jogador 10+6=16 sem Blackjack -> LOSS imediata,
        // sem nenhuma acao do jogador (invariante #14 de docs/BLACKJACK-RULES.md).
        Deck deck = riggedDeck(
                card(Rank.TEN, Suit.SPADES),
                card(Rank.ACE, Suit.HEARTS),
                card(Rank.SIX, Suit.SPADES),
                card(Rank.KING, Suit.HEARTS));

        BlackjackConfig config = BlackjackConfig.defaultRules();
        BlackjackMatchState state = new BlackjackMatchState();
        ScriptedInputProvider input = new ScriptedInputProvider(3); // aposta=100
        HumanPlayer ana = new HumanPlayer("p1", "Ana", input);
        state.registerPlayer(ana, config.initialChips());

        buildMatch(config, state, ana, deck).play();

        assertEquals(HandStatus.LOSS, state.getHands("p1").get(0).getStatus());
        assertEquals(900, state.getBankroll("p1"));
        assertEquals(0, input.pendingChoices());
    }

    @Test
    void splitProducesTwoIndependentHandsAndBets() {
        // Reproduz a secao 28: 8+8 -> SPLIT -> [8,3]=11 e [8,K]=18.
        // Dealer 2+5=7, hit(10)->17: mao 1 perde, mao 2 ganha, resultado liquido 0.
        Deck deck = riggedDeck(
                card(Rank.EIGHT, Suit.SPADES),
                card(Rank.TWO, Suit.HEARTS),
                card(Rank.EIGHT, Suit.CLUBS),
                card(Rank.FIVE, Suit.HEARTS),
                card(Rank.THREE, Suit.DIAMONDS),
                card(Rank.KING, Suit.DIAMONDS),
                card(Rank.TEN, Suit.CLUBS));

        BlackjackConfig config = BlackjackConfig.defaultRules();
        BlackjackMatchState state = new BlackjackMatchState();
        // aposta=100, split, stand (mao 1), stand (mao 2)
        ScriptedInputProvider input = new ScriptedInputProvider(3, 3, 1, 1);
        HumanPlayer ana = new HumanPlayer("p1", "Ana", input);
        state.registerPlayer(ana, config.initialChips());

        buildMatch(config, state, ana, deck).play();

        assertEquals(2, state.getHands("p1").size());
        assertEquals(HandStatus.LOSS, state.getHands("p1").get(0).getStatus());
        assertEquals(11, state.getHands("p1").get(0).getScore());
        assertEquals(HandStatus.WIN, state.getHands("p1").get(1).getStatus());
        assertEquals(18, state.getHands("p1").get(1).getScore());
        assertEquals(1000, state.getBankroll("p1")); // -100 (mao 1) +100 (lucro da mao 2) = 0
    }
}
