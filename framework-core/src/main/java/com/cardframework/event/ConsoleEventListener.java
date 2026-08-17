package com.cardframework.event;

import java.io.PrintStream;

/**
 * Observador que imprime os eventos em um fluxo de saida.
 *
 * <p>Componente reutilizavel pelos jogos de console. A saida e injetada no
 * construtor, o que permite testar a impressao sem depender de
 * {@link System#out}.</p>
 */
public class ConsoleEventListener implements GameEventListener {

    private final PrintStream output;

    /** Cria o observador escrevendo em {@link System#out}. */
    public ConsoleEventListener() {
        this(System.out);
    }

    /**
     * Cria o observador escrevendo no fluxo informado.
     *
     * @param output fluxo de saida
     * @throws IllegalArgumentException se o fluxo for nulo
     */
    public ConsoleEventListener(PrintStream output) {
        if (output == null) {
            throw new IllegalArgumentException("O fluxo de saida nao pode ser nulo.");
        }
        this.output = output;
    }

    @Override
    public void onEvent(GameEvent event) {
        output.println(event.getDescription());
    }
}
