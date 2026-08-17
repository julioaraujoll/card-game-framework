/**
 * Mini framework orientado a objetos para construcao de jogos de cartas.
 *
 * <h2>API publica</h2>
 * <p>Uma aplicacao cliente interage com o framework por tres portas apenas:</p>
 * <ol>
 *   <li>implementar {@link com.cardframework.rules.GameRules} (normalmente
 *       herdando de {@link com.cardframework.rules.AbstractGameRules});</li>
 *   <li>montar a partida com
 *       {@link com.cardframework.match.MatchBuilder};</li>
 *   <li>executa-la por {@link com.cardframework.match.Match#play()} (console)
 *       ou {@link com.cardframework.match.Match#step()} (backend REST).</li>
 * </ol>
 *
 * <h2>Abstracoes exigidas pelo enunciado</h2>
 * <ul>
 *   <li>Carta: {@link com.cardframework.card.Card}</li>
 *   <li>Baralho: {@link com.cardframework.deck.Deck}</li>
 *   <li>Jogador: {@link com.cardframework.player.Player}</li>
 *   <li>Mao de cartas: {@link com.cardframework.hand.Hand}</li>
 *   <li>Regras: {@link com.cardframework.rules.GameRules}</li>
 *   <li>Partida: {@link com.cardframework.match.Match}</li>
 * </ul>
 *
 * <h2>Padroes GoF aplicados</h2>
 * <ul>
 *   <li><b>Factory Method / Abstract Factory</b>:
 *       {@link com.cardframework.factory.CardFactory} e
 *       {@link com.cardframework.factory.DeckFactory}</li>
 *   <li><b>Strategy</b>: {@link com.cardframework.match.GamePhase} (estados da
 *       partida), {@link com.cardframework.player.DecisionStrategy},
 *       {@link com.cardframework.rules.DealStrategy},
 *       {@link com.cardframework.rules.WinCondition},
 *       {@link com.cardframework.rules.TurnPolicy} e
 *       {@link com.cardframework.deck.ShuffleStrategy}</li>
 *   <li><b>Template Method</b>: {@link com.cardframework.match.AbstractMatch},
 *       {@link com.cardframework.action.AbstractGameAction} e
 *       {@link com.cardframework.factory.AbstractCardFactory}</li>
 *   <li><b>Observer</b>: {@link com.cardframework.event.EventBus} e
 *       {@link com.cardframework.event.GameEventListener}</li>
 *   <li><b>Command</b>: {@link com.cardframework.action.GameAction}</li>
 *   <li><b>Builder</b>: {@link com.cardframework.match.MatchBuilder} e
 *       {@link com.cardframework.deck.DeckBuilder}</li>
 * </ul>
 */
package com.cardframework;
