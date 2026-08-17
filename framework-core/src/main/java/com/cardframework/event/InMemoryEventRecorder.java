package com.cardframework.event;

import java.util.ArrayList;
import java.util.List;

/**
 * Observador que guarda em memoria todos os eventos da partida.
 *
 * <p>Componente reutilizavel com dois usos principais: verificar em testes
 * automatizados que a sequencia de eventos ocorreu como esperado, e alimentar o
 * endpoint de historico da partida na API.</p>
 */
public class InMemoryEventRecorder implements GameEventListener {

    private final List<GameEvent> events = new ArrayList<>();

    @Override
    public void onEvent(GameEvent event) {
        events.add(event);
    }

    /**
     * @return lista imutavel dos eventos registrados, em ordem cronologica
     */
    public List<GameEvent> getEvents() {
        return List.copyOf(events);
    }

    /**
     * Filtra os eventos por tipo.
     *
     * @param type tipo desejado
     * @return lista imutavel dos eventos daquele tipo
     */
    public List<GameEvent> getEventsOfType(GameEventType type) {
        List<GameEvent> filtered = new ArrayList<>();
        for (GameEvent event : events) {
            if (event.getType() == type) {
                filtered.add(event);
            }
        }
        return List.copyOf(filtered);
    }

    /**
     * Conta quantos eventos de um tipo foram registrados.
     *
     * @param type tipo desejado
     * @return quantidade de ocorrencias
     */
    public int countOf(GameEventType type) {
        return getEventsOfType(type).size();
    }

    /** Descarta o historico acumulado. */
    public void clear() {
        events.clear();
    }
}
