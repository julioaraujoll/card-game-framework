package com.cardframework.action;

import com.cardframework.exception.InvalidMoveException;
import com.cardframework.match.MatchContext;
import com.cardframework.player.Player;

/**
 * COMMAND - representa uma jogada possivel, encapsulada como objeto.
 *
 * <p>Problema resolvido: as regras precisam oferecer ao jogador a lista do que
 * ele pode fazer, e o jogador (humano ou automatizado) precisa escolher uma
 * opcao sem saber como executa-la. Transformar a jogada em objeto permite
 * lista-la, exibi-la em console, serializa-la na API, valida-la e executa-la de
 * forma uniforme.</p>
 *
 * <p><b>PONTO DE EXTENSAO 6 - novas jogadas.</b> Cada jogo cria suas acoes
 * herdando de {@link AbstractGameAction} (comprar carta, jogar carta, pedir
 * truco, parar no Blackjack, gritar Uno).</p>
 *
 * @see AbstractGameAction
 */
public interface GameAction {

    /**
     * @return nome curto da acao, usado como identificador na API
     */
    String getName();

    /**
     * @return texto legivel apresentado ao jogador no console
     */
    String getDescription();

    /**
     * @return jogador que executa a acao
     */
    Player getActor();

    /**
     * Verifica se a acao e legal no estado atual da partida.
     *
     * @param context estado corrente da partida
     * @return {@code true} se a acao pode ser executada
     */
    boolean isLegal(MatchContext context);

    /**
     * Executa a jogada, alterando o estado da partida.
     *
     * @param context estado corrente da partida
     * @throws InvalidMoveException se a acao nao for legal no momento
     */
    void execute(MatchContext context);
}
