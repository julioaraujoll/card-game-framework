/**
 * Regras do jogo e estrategias associadas (distribuicao, ordem de turnos e
 * condicao de vitoria).
 *
 * <p>Pontos de extensao: {@link com.cardframework.rules.GameRules} (via
 * {@link com.cardframework.rules.AbstractGameRules}),
 * {@link com.cardframework.rules.DealStrategy},
 * {@link com.cardframework.rules.WinCondition} e
 * {@link com.cardframework.rules.TurnPolicy}.</p>
 *
 * <p>Componentes reutilizaveis: as implementacoes prontas de cada estrategia
 * ({@link com.cardframework.rules.RoundRobinDealStrategy},
 * {@link com.cardframework.rules.AllAtOnceDealStrategy},
 * {@link com.cardframework.rules.NoDealStrategy},
 * {@link com.cardframework.rules.FirstToEmptyHandWinCondition},
 * {@link com.cardframework.rules.HighestScoreWinCondition},
 * {@link com.cardframework.rules.ScoreThresholdWinCondition},
 * {@link com.cardframework.rules.ClockwiseTurnPolicy} e
 * {@link com.cardframework.rules.ReversibleTurnPolicy}).</p>
 */
package com.cardframework.rules;
