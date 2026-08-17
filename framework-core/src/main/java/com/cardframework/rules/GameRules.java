package com.cardframework.rules;

import com.cardframework.action.GameAction;
import com.cardframework.factory.DeckFactory;
import com.cardframework.match.MatchContext;
import com.cardframework.match.MatchResult;
import com.cardframework.player.Player;
import java.util.List;

/**
 * Regras de um jogo concreto: a interface central da API publica do framework.
 *
 * <p>E o principal contrato que uma aplicacao cliente implementa. Reune, em um
 * unico lugar, todas as decisoes especificas de um jogo, e cada uma delas e
 * delegada a uma abstracao propria (FACADE de configuracao sobre estrategias e
 * fabricas):</p>
 * <ul>
 *   <li>quais cartas existem: {@link #getDeckFactory()};</li>
 *   <li>como distribuir: {@link #getDealStrategy()};</li>
 *   <li>quem joga em seguida: {@link #getTurnPolicy()};</li>
 *   <li>o que pode ser feito agora: {@link #getLegalActions(MatchContext, Player)};</li>
 *   <li>como se vence: {@link #getWinCondition()};</li>
 *   <li>o que acontece em cada momento: ganchos {@code onMatchStart},
 *       {@code onTurnStart}, {@code onTurnEnd} e {@code onMatchEnd}.</li>
 * </ul>
 *
 * <p><b>PONTO DE EXTENSAO 13 - regras do jogo.</b> Normalmente implementado via
 * {@link AbstractGameRules}, que ja fornece os padroes.</p>
 *
 * @see AbstractGameRules
 */
public interface GameRules {

    /**
     * @return nome do jogo, exibido ao usuario e usado como identificador na API
     */
    String getGameName();

    /**
     * @return quantidade minima de jogadores aceita
     */
    int getMinPlayers();

    /**
     * @return quantidade maxima de jogadores aceita
     */
    int getMaxPlayers();

    /**
     * @return fabrica que monta o baralho inicial da partida
     */
    DeckFactory getDeckFactory();

    /**
     * @return estrategia de distribuicao inicial
     */
    DealStrategy getDealStrategy();

    /**
     * @return condicao de encerramento e vitoria
     */
    WinCondition getWinCondition();

    /**
     * @return politica de ordem dos turnos
     */
    TurnPolicy getTurnPolicy();

    /**
     * Lista as jogadas legais para o jogador da vez.
     *
     * <p>E o coracao das regras: o motor da partida nao decide nada, apenas
     * apresenta esta lista ao jogador e executa a escolha. A lista nunca deve
     * ser vazia - inclua uma acao de passar quando nao houver alternativa.</p>
     *
     * @param context estado corrente da partida
     * @param player  jogador da vez
     * @return lista de acoes legais, preferencialmente imutavel
     */
    List<GameAction> getLegalActions(MatchContext context, Player player);

    /**
     * Gancho executado na preparacao da partida.
     *
     * @param context estado da partida
     */
    void onMatchStart(MatchContext context);

    /**
     * Gancho executado no inicio de cada turno.
     *
     * @param context estado da partida
     * @param player  jogador da vez
     */
    void onTurnStart(MatchContext context, Player player);

    /**
     * Gancho executado ao fim de cada turno, antes da avaliacao da condicao de
     * vitoria. Local tipico para atualizar pontuacoes.
     *
     * @param context estado da partida
     * @param player  jogador que acabou de jogar
     */
    void onTurnEnd(MatchContext context, Player player);

    /**
     * Gancho executado no encerramento da partida.
     *
     * @param context estado da partida
     * @param result  resultado apurado
     */
    void onMatchEnd(MatchContext context, MatchResult result);
}
