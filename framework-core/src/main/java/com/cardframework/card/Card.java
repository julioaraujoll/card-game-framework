package com.cardframework.card;

import java.util.Map;

/**
 * Abstracao central do framework: uma carta de jogo.
 *
 * <p>A interface e propositalmente minima para servir a jogos muito diferentes
 * (baralho frances, Uno, Truco, Super Trunfo). Qualquer informacao especifica de
 * um jogo e exposta como atributo em {@link #getAttributes()}, o que permite que
 * componentes genericos (comparadores, serializadores da camada REST, mecanismos
 * de pontuacao) leiam cartas de qualquer jogo sem conhecer seu tipo concreto.</p>
 *
 * <p><b>Ponto de extensao:</b> jogos concretos criam seus proprios tipos de
 * carta estendendo {@link AbstractCard}.</p>
 *
 * @see AbstractCard
 * @see StandardCard
 */
public interface Card {

    /**
     * Identificador unico e estavel da carta dentro de uma partida.
     *
     * <p>E a identidade da carta: duas instancias com o mesmo id sao
     * consideradas a mesma carta. Baralhos com cartas repetidas (Uno, por
     * exemplo) devem gerar ids distintos, como {@code RED_5#1} e
     * {@code RED_5#2}.</p>
     *
     * @return identificador nao nulo e nao vazio
     */
    String getId();

    /**
     * Nome legivel da carta, usado em console e em respostas da API.
     *
     * @return rotulo de exibicao (por exemplo {@code AS})
     */
    String getDisplayName();

    /**
     * Indica se a carta esta virada para cima (visivel aos demais jogadores).
     *
     * @return {@code true} se a face esta visivel
     */
    boolean isFaceUp();

    /**
     * Atributos especificos do jogo, em formato generico.
     *
     * <p>Exemplos: naipe, valor e peso para o baralho frances; cor e poder para
     * um Super Trunfo.</p>
     *
     * @return mapa imutavel de atributos; nunca {@code null}
     */
    Map<String, Object> getAttributes();
}
