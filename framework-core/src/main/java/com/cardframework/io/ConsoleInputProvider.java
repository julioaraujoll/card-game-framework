package com.cardframework.io;

import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

/**
 * Entrada baseada em teclado, para jogos executados em console.
 *
 * <p>Reapresenta a pergunta enquanto a resposta for invalida, de modo que uma
 * digitacao incorreta nunca derrube a partida.</p>
 */
public class ConsoleInputProvider implements InputProvider {

    private final Scanner scanner;
    private final PrintStream output;

    /** Cria o provedor lendo de {@link System#in} e escrevendo em {@link System#out}. */
    public ConsoleInputProvider() {
        this(new Scanner(System.in), System.out);
    }

    /**
     * Cria o provedor com fluxos especificos.
     *
     * @param scanner leitor de entrada
     * @param output  fluxo de saida das perguntas
     * @throws IllegalArgumentException se algum argumento for nulo
     */
    public ConsoleInputProvider(Scanner scanner, PrintStream output) {
        if (scanner == null || output == null) {
            throw new IllegalArgumentException("Os fluxos de entrada e saida nao podem ser nulos.");
        }
        this.scanner = scanner;
        this.output = output;
    }

    @Override
    public int chooseIndex(String prompt, List<String> options) {
        if (options == null || options.isEmpty()) {
            throw new IllegalArgumentException("E preciso oferecer ao menos uma opcao.");
        }
        while (true) {
            output.println(prompt);
            for (int i = 0; i < options.size(); i++) {
                output.println("  [" + (i + 1) + "] " + options.get(i));
            }
            output.print("> ");
            String typed = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
            try {
                int choice = Integer.parseInt(typed);
                if (choice >= 1 && choice <= options.size()) {
                    return choice - 1;
                }
            } catch (NumberFormatException ignored) {
                // Entrada nao numerica: a pergunta sera repetida.
            }
            output.println("Opcao invalida. Escolha um numero entre 1 e " + options.size() + ".");
        }
    }

    @Override
    public String readText(String prompt) {
        output.println(prompt);
        output.print("> ");
        return scanner.hasNextLine() ? scanner.nextLine().trim() : "";
    }
}
