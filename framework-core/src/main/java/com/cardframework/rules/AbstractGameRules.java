package com.cardframework.rules;

import com.cardframework.match.MatchContext;
import com.cardframework.match.MatchResult;
import com.cardframework.player.Player;

/**
 * Implementacao base de {@link GameRules}, com os padroes do framework.
 *
 * <p>Reduz drasticamente o esforco de criar um jogo novo: a classe ja fornece
 * limites de jogadores (partida de dois, como pede o enunciado), politica de
 * turnos horaria e ganchos vazios. O jogo concreto implementa apenas as quatro
 * decisoes que realmente lhe pertencem.</p>
 *
 * <p>Segue o Principio de Segregacao de Interface na pratica: quem estende nao
 * e obrigado a escrever metodos que nao usa.</p>
 *
 * <p>Esqueleto minimo de um jogo:</p>
 * <pre>
 * public class MeuJogoRules extends AbstractGameRules {
 *     public String getGameName() { return "Meu Jogo"; }
 *     public DeckFactory getDeckFactory() { return new StandardDeckFactory(new StandardCardFactory()); }
 *     public DealStrategy getDealStrategy() { return new RoundRobinDealStrategy(5); }
 *     public WinCondition getWinCondition() { return new FirstToEmptyHandWinCondition(); }
 *     public List&lt;GameAction&gt; getLegalActions(MatchContext ctx, Player p) { ... }
 * }
 * </pre>
 */
public abstract class AbstractGameRules implements GameRules {

    private final TurnPolicy turnPolicy;

    /** Cria as regras com politica de turnos horaria. */
    protected AbstractGameRules() {
        this(new ClockwiseTurnPolicy());
    }

    /**
     * Cria as regras com uma politica de turnos especifica.
     *
     * @param turnPolicy politica de ordem dos turnos
     * @throws IllegalArgumentException se a politica for nula
     */
    protected AbstractGameRules(TurnPolicy turnPolicy) {
        if (turnPolicy == null) {
            throw new IllegalArgumentException("A politica de turnos nao pode ser nula.");
        }
        this.turnPolicy = turnPolicy;
    }

    /**
     * {@inheritDoc}
     *
     * @return dois, por padrao
     */
    @Override
    public int getMinPlayers() {
        return 2;
    }

    /**
     * {@inheritDoc}
     *
     * @return dois, por padrao; jogos com mais participantes sobrescrevem
     */
    @Override
    public int getMaxPlayers() {
        return 2;
    }

    @Override
    public TurnPolicy getTurnPolicy() {
        return turnPolicy;
    }

    @Override
    public void onMatchStart(MatchContext context) {
        // Sem comportamento padrao.
    }

    @Override
    public void onTurnStart(MatchContext context, Player player) {
        // Sem comportamento padrao.
    }

    @Override
    public void onTurnEnd(MatchContext context, Player player) {
        // Sem comportamento padrao.
    }

    @Override
    public void onMatchEnd(MatchContext context, MatchResult result) {
        // Sem comportamento padrao.
    }
}
