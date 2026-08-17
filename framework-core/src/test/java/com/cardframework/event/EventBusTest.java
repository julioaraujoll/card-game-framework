package com.cardframework.event;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Barramento de eventos (padrao Observer)")
class EventBusTest {

    @Test
    @DisplayName("notifica todos os observadores registrados")
    void notifiesAllListeners() {
        EventBus bus = new EventBus();
        InMemoryEventRecorder first = new InMemoryEventRecorder();
        InMemoryEventRecorder second = new InMemoryEventRecorder();
        bus.subscribe(first);
        bus.subscribe(second);

        bus.publish(GameEvent.of(GameEventType.MATCH_STARTED, "inicio"));

        assertEquals(1, first.getEvents().size());
        assertEquals(1, second.getEvents().size());
    }

    @Test
    @DisplayName("deixa de notificar apos remocao do observador")
    void stopsNotifyingAfterUnsubscribe() {
        EventBus bus = new EventBus();
        InMemoryEventRecorder recorder = new InMemoryEventRecorder();
        bus.subscribe(recorder);

        assertTrue(bus.unsubscribe(recorder));
        bus.publish(GameEvent.of(GameEventType.TURN_STARTED, "turno"));

        assertTrue(recorder.getEvents().isEmpty());
    }

    @Test
    @DisplayName("uma falha de observador nao interrompe a publicacao")
    void isolatesFailingListener() {
        EventBus bus = new EventBus();
        InMemoryEventRecorder recorder = new InMemoryEventRecorder();
        bus.subscribe(event -> {
            throw new IllegalStateException("observador defeituoso");
        });
        bus.subscribe(recorder);

        bus.publish(GameEvent.of(GameEventType.CUSTOM, "evento"));

        assertEquals(1, recorder.getEvents().size());
    }

    @Test
    @DisplayName("rejeita observador e evento nulos")
    void rejectsNulls() {
        EventBus bus = new EventBus();

        assertThrows(IllegalArgumentException.class, () -> bus.subscribe(null));
        assertThrows(IllegalArgumentException.class, () -> bus.publish(null));
    }

    @Test
    @DisplayName("expoe colecoes imutaveis de observadores e de payload")
    void exposesImmutableCollections() {
        EventBus bus = new EventBus();
        bus.subscribe(new InMemoryEventRecorder());
        List<GameEventListener> listeners = bus.getListeners();

        assertThrows(UnsupportedOperationException.class,
                () -> listeners.add(new InMemoryEventRecorder()));

        GameEvent event = GameEvent.of(GameEventType.CUSTOM, "x", Map.of("k", "v"));
        assertThrows(UnsupportedOperationException.class, () -> event.getPayload().put("k2", "v2"));
    }

    @Test
    @DisplayName("registro em memoria filtra e conta por tipo")
    void recorderFiltersByType() {
        InMemoryEventRecorder recorder = new InMemoryEventRecorder();
        recorder.onEvent(GameEvent.of(GameEventType.TURN_STARTED, "a"));
        recorder.onEvent(GameEvent.of(GameEventType.TURN_STARTED, "b"));
        recorder.onEvent(GameEvent.of(GameEventType.MATCH_ENDED, "c"));

        assertEquals(2, recorder.countOf(GameEventType.TURN_STARTED));
        assertEquals(1, recorder.getEventsOfType(GameEventType.MATCH_ENDED).size());
    }
}
