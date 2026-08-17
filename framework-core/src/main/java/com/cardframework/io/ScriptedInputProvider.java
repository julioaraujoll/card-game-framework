package com.cardframework.io;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * Entrada pre-programada: devolve respostas de uma fila.
 *
 * <p>Componente reutilizavel para testes automatizados de jogos com jogadores
 * humanos e para a camada REST, onde a escolha chega por requisicao e e
 * enfileirada antes de avancar a partida.</p>
 *
 * <p>Quando a fila se esgota, a primeira opcao e escolhida automaticamente,
 * evitando bloqueio da partida.</p>
 */
public class ScriptedInputProvider implements InputProvider {

    private final Deque<Integer> indexes = new ArrayDeque<>();
    private final Deque<String> texts = new ArrayDeque<>();

    /**
     * Cria o provedor com escolhas ja enfileiradas.
     *
     * @param choices indices a devolver, na ordem
     */
    public ScriptedInputProvider(int... choices) {
        for (int choice : choices) {
            indexes.addLast(choice);
        }
    }

    /**
     * Enfileira uma escolha de opcao.
     *
     * @param index indice a devolver na proxima pergunta
     */
    public void queueChoice(int index) {
        indexes.addLast(index);
    }

    /**
     * Enfileira uma resposta de texto.
     *
     * @param text texto a devolver na proxima pergunta
     */
    public void queueText(String text) {
        texts.addLast(text);
    }

    /**
     * @return quantidade de escolhas ainda nao consumidas
     */
    public int pendingChoices() {
        return indexes.size();
    }

    @Override
    public int chooseIndex(String prompt, List<String> options) {
        if (options == null || options.isEmpty()) {
            throw new IllegalArgumentException("E preciso oferecer ao menos uma opcao.");
        }
        Integer next = indexes.pollFirst();
        if (next == null || next < 0 || next >= options.size()) {
            return 0;
        }
        return next;
    }

    @Override
    public String readText(String prompt) {
        String next = texts.pollFirst();
        return next == null ? "" : next;
    }
}
