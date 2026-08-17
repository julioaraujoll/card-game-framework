package com.cardframework.player;

import com.cardframework.action.GameAction;
import com.cardframework.exception.InvalidMoveException;
import com.cardframework.exception.RuleConfigurationException;
import com.cardframework.hand.Hand;
import com.cardframework.match.MatchContext;
import java.util.List;
import java.util.Objects;

/**
 * Abstracao de jogador.
 *
 * <p>Responsabilidades: manter identidade, mao de cartas e pontuacao, e
 * delegar a decisao a uma {@link DecisionStrategy}. A classe e abstrata porque
 * o framework distingue jogadores humanos de automatizados (informacao usada
 * pela interface de usuario e pela API), mas o comportamento de jogo vem da
 * estrategia, nao da heranca.</p>
 *
 * <p><b>Ponto de extensao:</b> novos tipos de jogador (por exemplo um jogador
 * remoto) herdam desta classe; novos comportamentos de jogo apenas trocam a
 * estrategia.</p>
 *
 * @see HumanPlayer
 * @see BotPlayer
 */
public abstract class Player {

    private final String id;
    private final String name;
    private final Hand hand;
    private DecisionStrategy decisionStrategy;
    private int score;

    /**
     * Cria o jogador com mao ilimitada.
     *
     * @param id               identificador unico
     * @param name             nome de exibicao
     * @param decisionStrategy politica de decisao
     */
    protected Player(String id, String name, DecisionStrategy decisionStrategy) {
        this(id, name, decisionStrategy, new Hand());
    }

    /**
     * Cria o jogador com uma mao especifica.
     *
     * @param id               identificador unico
     * @param name             nome de exibicao
     * @param decisionStrategy politica de decisao
     * @param hand             mao do jogador
     * @throws IllegalArgumentException se id ou nome forem nulos ou em branco
     * @throws NullPointerException     se estrategia ou mao forem nulas
     */
    protected Player(String id, String name, DecisionStrategy decisionStrategy, Hand hand) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("O id do jogador nao pode ser nulo ou vazio.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("O nome do jogador nao pode ser nulo ou vazio.");
        }
        this.id = id;
        this.name = name;
        this.decisionStrategy = Objects.requireNonNull(decisionStrategy,
                "O jogador precisa de uma estrategia de decisao.");
        this.hand = Objects.requireNonNull(hand, "O jogador precisa de uma mao.");
    }

    /**
     * @return identificador unico do jogador
     */
    public final String getId() {
        return id;
    }

    /**
     * @return nome de exibicao
     */
    public final String getName() {
        return name;
    }

    /**
     * @return mao do jogador; a propria mao encapsula sua colecao interna
     */
    public final Hand getHand() {
        return hand;
    }

    /**
     * @return pontuacao acumulada
     */
    public final int getScore() {
        return score;
    }

    /**
     * Soma pontos a pontuacao do jogador.
     *
     * @param points valor a somar, podendo ser negativo
     */
    public final void addScore(int points) {
        this.score += points;
    }

    /** Zera a pontuacao do jogador. */
    public final void resetScore() {
        this.score = 0;
    }

    /**
     * @return estrategia de decisao corrente
     */
    public final DecisionStrategy getDecisionStrategy() {
        return decisionStrategy;
    }

    /**
     * Troca a estrategia de decisao em tempo de execucao.
     *
     * @param decisionStrategy nova politica de decisao
     * @throws NullPointerException se a estrategia for nula
     */
    public final void setDecisionStrategy(DecisionStrategy decisionStrategy) {
        this.decisionStrategy = Objects.requireNonNull(decisionStrategy,
                "O jogador precisa de uma estrategia de decisao.");
    }

    /**
     * Indica se o jogador e controlado por uma pessoa.
     *
     * @return {@code true} para jogador humano
     */
    public abstract boolean isHuman();

    /**
     * Escolhe a proxima jogada delegando a {@link DecisionStrategy}.
     *
     * <p>O metodo e final e valida a escolha: uma estrategia mal implementada
     * nao consegue devolver uma acao fora da lista de legais, o que protege a
     * integridade da partida.</p>
     *
     * @param context      estado corrente da partida
     * @param legalActions acoes legais oferecidas pelas regras
     * @return a acao escolhida, garantidamente presente em
     *         {@code legalActions}
     * @throws RuleConfigurationException se a lista de acoes for nula ou vazia
     * @throws InvalidMoveException       se a estrategia devolver acao invalida
     */
    public final GameAction chooseAction(MatchContext context, List<GameAction> legalActions) {
        if (legalActions == null || legalActions.isEmpty()) {
            throw new RuleConfigurationException(
                    "Nenhuma acao legal foi oferecida ao jogador " + name + ".");
        }
        List<GameAction> options = List.copyOf(legalActions);
        GameAction chosen = decisionStrategy.decide(context, this, options);
        if (chosen == null || !options.contains(chosen)) {
            throw new InvalidMoveException("A estrategia " + decisionStrategy.getName()
                    + " devolveu uma acao que nao esta entre as legais para " + name + ".");
        }
        return chosen;
    }

    @Override
    public final boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Player other)) {
            return false;
        }
        return id.equals(other.id);
    }

    @Override
    public final int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return name;
    }
}
