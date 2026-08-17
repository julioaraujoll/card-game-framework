package com.cardframework.card;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Implementacao base reutilizavel de {@link Card}.
 *
 * <p>Concentra o que e comum a qualquer carta: identidade, controle de face
 * (virada para cima/baixo) e encapsulamento do mapa de atributos. Jogos
 * concretos herdam desta classe e implementam apenas o que varia.</p>
 *
 * <p><b>PONTO DE EXTENSAO 1 - novos tipos de carta.</b> Subclasses devem
 * implementar {@link Card#getDisplayName()} e, opcionalmente, sobrescrever
 * {@link #buildAttributes()}.</p>
 *
 * <p>Exemplo de uso:</p>
 * <pre>
 * public class UnoCard extends AbstractCard {
 *     private final String color;
 *     private final int value;
 *
 *     public UnoCard(String id, String color, int value) {
 *         super(id);
 *         this.color = color;
 *         this.value = value;
 *     }
 *
 *     public String getDisplayName() { return color + " " + value; }
 *
 *     protected Map&lt;String, Object&gt; buildAttributes() {
 *         Map&lt;String, Object&gt; attrs = super.buildAttributes();
 *         attrs.put("color", color);
 *         attrs.put("value", value);
 *         return attrs;
 *     }
 * }
 * </pre>
 */
public abstract class AbstractCard implements Card {

    private final String id;
    private boolean faceUp;

    /**
     * Cria a carta virada para baixo.
     *
     * @param id identificador unico da carta
     * @throws IllegalArgumentException se o id for nulo ou em branco
     */
    protected AbstractCard(String id) {
        this(id, false);
    }

    /**
     * Cria a carta definindo sua visibilidade inicial.
     *
     * @param id     identificador unico da carta
     * @param faceUp {@code true} para iniciar virada para cima
     * @throws IllegalArgumentException se o id for nulo ou em branco
     */
    protected AbstractCard(String id, boolean faceUp) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("O id da carta nao pode ser nulo ou vazio.");
        }
        this.id = id;
        this.faceUp = faceUp;
    }

    @Override
    public final String getId() {
        return id;
    }

    @Override
    public final boolean isFaceUp() {
        return faceUp;
    }

    /** Vira a carta para cima. */
    public final void reveal() {
        this.faceUp = true;
    }

    /** Vira a carta para baixo. */
    public final void hide() {
        this.faceUp = false;
    }

    /** Inverte a visibilidade atual da carta. */
    public final void flip() {
        this.faceUp = !this.faceUp;
    }

    /**
     * {@inheritDoc}
     *
     * <p>A colecao devolvida e sempre imutavel (requisito de encapsulamento de
     * colecoes internas). Subclasses nao sobrescrevem este metodo: elas
     * contribuem atributos em {@link #buildAttributes()}.</p>
     */
    @Override
    public final Map<String, Object> getAttributes() {
        return Collections.unmodifiableMap(buildAttributes());
    }

    /**
     * Gancho (hook) para que subclasses publiquem seus atributos.
     *
     * @return mapa mutavel, ja preenchido com os atributos da superclasse
     */
    protected Map<String, Object> buildAttributes() {
        return new LinkedHashMap<>();
    }

    /**
     * Igualdade baseada exclusivamente no {@link #getId()}.
     *
     * @param obj objeto comparado
     * @return {@code true} se for uma carta de mesmo id
     */
    @Override
    public final boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Card other)) {
            return false;
        }
        return id.equals(other.getId());
    }

    @Override
    public final int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return getDisplayName();
    }
}
