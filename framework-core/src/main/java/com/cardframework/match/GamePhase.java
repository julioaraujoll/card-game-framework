package com.cardframework.match;

/**
 * STRATEGY - representa um estado (fase) da partida e o que acontece nele.
 *
 * <p><b>PONTO DE EXTENSAO 8 - fluxo da partida.</b> Cada fase e uma estrategia
 * intercambiavel que executa seu trecho do jogo e devolve a proxima fase. O
 * motor da partida ({@link AbstractMatch}) nao conhece nenhuma fase concreta:
 * apenas executa a fase corrente e segue para a que ela indicar.</p>
 *
 * <p>Problema resolvido: o fluxo varia muito entre jogos. Blackjack tem
 * apostas, distribuicao, turnos e apuracao; Uno tem distribuicao, turnos com
 * efeitos especiais e virada de carta; Truco tem rodadas e pedidos de aumento.
 * Codificar esse fluxo em um {@code switch} dentro da partida quebraria o
 * Principio Aberto/Fechado a cada novo jogo. Com fases como estrategias, um
 * jogo novo apenas fornece as suas.</p>
 *
 * <p>Fases padrao oferecidas pelo framework: {@link SetupPhase},
 * {@link DealPhase}, {@link TurnPhase} e {@link EndPhase}.</p>
 */
public interface GamePhase {

    /**
     * @return nome da fase, publicado em eventos e na API
     */
    String getName();

    /**
     * Gancho executado ao entrar na fase.
     *
     * @param context estado da partida
     */
    default void onEnter(MatchContext context) {
        // Sem comportamento padrao.
    }

    /**
     * Executa um passo desta fase.
     *
     * @param context estado da partida
     * @return a proxima fase; devolver {@code this} mantem a partida na mesma
     *         fase (caso tipico de uma fase de turnos), e devolver
     *         {@code null} encerra a execucao
     */
    GamePhase execute(MatchContext context);

    /**
     * Gancho executado ao sair da fase.
     *
     * @param context estado da partida
     */
    default void onExit(MatchContext context) {
        // Sem comportamento padrao.
    }
}
