/**
 * Motor da partida: ciclo de vida, contexto compartilhado e fases (estados).
 *
 * <p>Pontos de extensao: {@link com.cardframework.match.GamePhase} (fluxo do
 * jogo) e {@link com.cardframework.match.AbstractMatch} (motor alternativo).</p>
 *
 * <p>Componentes reutilizaveis:
 * {@link com.cardframework.match.MatchBuilder},
 * {@link com.cardframework.match.DefaultMatch},
 * {@link com.cardframework.match.MatchContext} e as fases padrao
 * {@link com.cardframework.match.SetupPhase},
 * {@link com.cardframework.match.DealPhase},
 * {@link com.cardframework.match.TurnPhase} e
 * {@link com.cardframework.match.EndPhase}.</p>
 */
package com.cardframework.match;
