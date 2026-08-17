package com.cardframework.event;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Evento imutavel ocorrido durante a partida.
 *
 * <p>E o objeto transportado pelo {@link EventBus} aos observadores. Por ser
 * imutavel, pode ser compartilhado com seguranca entre a interface de console,
 * o registro em memoria e a camada REST.</p>
 */
public final class GameEvent {

    private final GameEventType type;
    private final String description;
    private final Map<String, Object> payload;
    private final Instant timestamp;

    private GameEvent(GameEventType type, String description, Map<String, Object> payload) {
        this.type = Objects.requireNonNull(type, "O tipo do evento nao pode ser nulo.");
        this.description = Objects.requireNonNull(description, "A descricao do evento nao pode ser nula.");
        this.payload = Map.copyOf(payload);
        this.timestamp = Instant.now();
    }

    /**
     * Cria um evento sem dados adicionais.
     *
     * @param type        tipo do evento
     * @param description texto legivel do que ocorreu
     * @return novo evento
     */
    public static GameEvent of(GameEventType type, String description) {
        return new GameEvent(type, description, Map.of());
    }

    /**
     * Cria um evento com dados adicionais.
     *
     * @param type        tipo do evento
     * @param description texto legivel do que ocorreu
     * @param payload     dados extras (ids de jogador, carta, pontuacao, ...)
     * @return novo evento
     */
    public static GameEvent of(GameEventType type, String description, Map<String, Object> payload) {
        return new GameEvent(type, description, new LinkedHashMap<>(payload));
    }

    /**
     * @return tipo do evento
     */
    public GameEventType getType() {
        return type;
    }

    /**
     * @return descricao legivel
     */
    public String getDescription() {
        return description;
    }

    /**
     * @return dados adicionais, em mapa imutavel
     */
    public Map<String, Object> getPayload() {
        return payload;
    }

    /**
     * @return instante em que o evento foi criado
     */
    public Instant getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return "[" + type + "] " + description;
    }
}
