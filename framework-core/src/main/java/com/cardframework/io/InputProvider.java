package com.cardframework.io;

import java.util.List;

/**
 * Fonte de entrada de um jogador humano.
 *
 * <p>Abstrai de onde vem a decisao: teclado (console), roteiro fixo (testes) ou
 * requisicao HTTP (camada REST). Sem esta abstracao, jogadores humanos ficariam
 * presos ao console e o framework nao poderia ser exposto como backend.</p>
 *
 * @see ConsoleInputProvider
 * @see ScriptedInputProvider
 */
public interface InputProvider {

    /**
     * Solicita a escolha de uma opcao.
     *
     * @param prompt  pergunta apresentada ao jogador
     * @param options rotulos das opcoes disponiveis, na ordem
     * @return indice da opcao escolhida, iniciando em zero
     */
    int chooseIndex(String prompt, List<String> options);

    /**
     * Solicita a digitacao de um texto livre.
     *
     * @param prompt pergunta apresentada ao jogador
     * @return texto informado
     */
    String readText(String prompt);
}
