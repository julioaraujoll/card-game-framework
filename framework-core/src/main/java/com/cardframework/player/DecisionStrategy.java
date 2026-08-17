package com.cardframework.player;

import com.cardframework.action.GameAction;
import com.cardframework.match.MatchContext;
import java.util.List;

/**
 * STRATEGY - politica de tomada de decisao de um jogador.
 *
 * <p><b>PONTO DE EXTENSAO 7 - inteligencia do jogador.</b> Trocando a
 * estrategia trocamos o comportamento sem criar novas subclasses de
 * {@link Player}: jogador humano via console, bot aleatorio, bot guloso, bot
 * com heuristica especifica do jogo ou jogador remoto controlado pela API.</p>
 *
 * <p>Problema resolvido: se a decisao fosse escrita dentro de
 * {@code HumanPlayer} e {@code BotPlayer}, cada nova politica exigiria uma nova
 * classe de jogador e a combinacao "tipo de jogador x nivel de dificuldade"
 * explodiria. A composicao mantem a hierarquia rasa (favorecer composicao sobre
 * heranca).</p>
 */
public interface DecisionStrategy {

    /**
     * Escolhe uma acao entre as legais.
     *
     * @param context      estado corrente da partida (somente leitura, na
     *                     pratica)
     * @param player       jogador que decide
     * @param legalActions acoes legais, nunca vazia
     * @return uma das acoes recebidas
     */
    GameAction decide(MatchContext context, Player player, List<GameAction> legalActions);

    /**
     * @return nome da estrategia, util em log e na API
     */
    default String getName() {
        return getClass().getSimpleName();
    }
}
