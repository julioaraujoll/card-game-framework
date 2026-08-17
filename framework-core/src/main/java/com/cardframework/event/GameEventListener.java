package com.cardframework.event;

/**
 * OBSERVER - interface do observador de eventos da partida.
 *
 * <p><b>PONTO DE EXTENSAO 5 - reacao a eventos.</b> Permite acoplar
 * comportamentos sem tocar no motor da partida: exibicao em console, log,
 * gravacao para replay, estatisticas, notificacao via WebSocket na camada REST
 * ou regras de jogo que reagem a eventos.</p>
 *
 * <p>Problema resolvido: sem Observer, a partida precisaria conhecer a
 * interface do usuario, violando o Principio da Responsabilidade Unica e
 * impedindo que o mesmo jogo rode em console e em API.</p>
 */
@FunctionalInterface
public interface GameEventListener {

    /**
     * Notifica a ocorrencia de um evento.
     *
     * <p>Implementacoes nao devem lancar excecoes: falhas de um observador nao
     * podem interromper a partida.</p>
     *
     * @param event evento ocorrido
     */
    void onEvent(GameEvent event);
}
