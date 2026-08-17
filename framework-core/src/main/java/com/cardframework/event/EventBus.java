package com.cardframework.event;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * OBSERVER - sujeito (subject) que distribui eventos aos observadores
 * registrados.
 *
 * <p>Mantem baixo acoplamento entre o motor da partida e tudo o que reage a
 * ela: o motor apenas publica; quem escuta e configurado de fora, na montagem
 * da partida.</p>
 *
 * <p>Uma falha em um observador e isolada (capturada e ignorada) para que a
 * partida nao seja interrompida por um problema de apresentacao ou log.</p>
 */
public class EventBus {

    private final List<GameEventListener> listeners = new CopyOnWriteArrayList<>();

    /**
     * Registra um observador.
     *
     * @param listener observador a registrar
     * @throws IllegalArgumentException se o observador for nulo
     */
    public void subscribe(GameEventListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("O observador nao pode ser nulo.");
        }
        listeners.add(listener);
    }

    /**
     * Remove um observador previamente registrado.
     *
     * @param listener observador a remover
     * @return {@code true} se o observador estava registrado
     */
    public boolean unsubscribe(GameEventListener listener) {
        return listeners.remove(listener);
    }

    /**
     * Publica um evento para todos os observadores, na ordem de registro.
     *
     * @param event evento a publicar
     * @throws IllegalArgumentException se o evento for nulo
     */
    public void publish(GameEvent event) {
        if (event == null) {
            throw new IllegalArgumentException("O evento publicado nao pode ser nulo.");
        }
        for (GameEventListener listener : listeners) {
            try {
                listener.onEvent(event);
            } catch (RuntimeException ex) {
                // Um observador defeituoso nao pode derrubar a partida.
                continue;
            }
        }
    }

    /**
     * @return lista imutavel dos observadores registrados (encapsulamento da
     *         colecao interna)
     */
    public List<GameEventListener> getListeners() {
        return List.copyOf(listeners);
    }

    /** Remove todos os observadores. */
    public void clear() {
        listeners.clear();
    }
}
