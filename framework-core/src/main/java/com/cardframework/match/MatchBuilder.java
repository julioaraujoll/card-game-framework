package com.cardframework.match;

import com.cardframework.deck.Deck;
import com.cardframework.event.EventBus;
import com.cardframework.event.GameEventListener;
import com.cardframework.player.Player;
import com.cardframework.rules.GameRules;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * BUILDER - ponto de entrada da API publica para criar partidas.
 *
 * <p>Problema resolvido: montar uma partida exige combinar regras, baralho,
 * jogadores, barramento de eventos e fase inicial, com varias combinacoes
 * opcionais e valores padrao. O Builder reune essa montagem em um unico lugar,
 * aplica os padroes (baralho vindo da fabrica declarada nas regras, fluxo
 * padrao de fases) e devolve uma partida ja consistente.</p>
 *
 * <p>Exemplo de uso, tal como uma aplicacao cliente escreveria:</p>
 * <pre>
 * Match match = MatchBuilder.forGame(new BlackjackRules())
 *         .withPlayer(new HumanPlayer("p1", "Ana", new ConsoleInputProvider()))
 *         .withPlayer(new BotPlayer("p2", "Dealer"))
 *         .withListener(new ConsoleEventListener())
 *         .build();
 *
 * MatchResult result = match.play();
 * </pre>
 */
public final class MatchBuilder {

    private final GameRules rules;
    private final List<Player> players = new ArrayList<>();
    private final List<GameEventListener> listeners = new ArrayList<>();
    private Deck deck;
    private EventBus eventBus;
    private Supplier<GamePhase> initialPhaseSupplier;

    private MatchBuilder(GameRules rules) {
        this.rules = Objects.requireNonNull(rules, "As regras do jogo nao podem ser nulas.");
    }

    /**
     * Ponto de entrada do builder.
     *
     * @param rules regras do jogo a ser jogado
     * @return novo builder
     */
    public static MatchBuilder forGame(GameRules rules) {
        return new MatchBuilder(rules);
    }

    /**
     * Adiciona um jogador na proxima posicao de assento.
     *
     * @param player jogador participante
     * @return este builder
     * @throws IllegalArgumentException se o jogador for nulo ou repetido
     */
    public MatchBuilder withPlayer(Player player) {
        if (player == null) {
            throw new IllegalArgumentException("O jogador nao pode ser nulo.");
        }
        if (players.contains(player)) {
            throw new IllegalArgumentException(
                    "O jogador " + player.getId() + " ja foi adicionado a partida.");
        }
        players.add(player);
        return this;
    }

    /**
     * Adiciona varios jogadores, preservando a ordem.
     *
     * @param newPlayers jogadores participantes
     * @return este builder
     */
    public MatchBuilder withPlayers(Collection<? extends Player> newPlayers) {
        if (newPlayers == null) {
            throw new IllegalArgumentException("A colecao de jogadores nao pode ser nula.");
        }
        newPlayers.forEach(this::withPlayer);
        return this;
    }

    /**
     * Define um baralho especifico, ignorando a fabrica das regras.
     *
     * <p>Util para testes deterministicos e para retomar uma partida salva.</p>
     *
     * @param deck baralho a utilizar
     * @return este builder
     */
    public MatchBuilder withDeck(Deck deck) {
        this.deck = deck;
        return this;
    }

    /**
     * Define o barramento de eventos.
     *
     * @param eventBus barramento a utilizar
     * @return este builder
     */
    public MatchBuilder withEventBus(EventBus eventBus) {
        this.eventBus = eventBus;
        return this;
    }

    /**
     * Registra um observador de eventos da partida.
     *
     * @param listener observador
     * @return este builder
     * @throws IllegalArgumentException se o observador for nulo
     */
    public MatchBuilder withListener(GameEventListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("O observador nao pode ser nulo.");
        }
        listeners.add(listener);
        return this;
    }

    /**
     * Define a fase inicial, substituindo o fluxo padrao do framework.
     *
     * @param initialPhaseSupplier fornecedor da fase inicial
     * @return este builder
     */
    public MatchBuilder withInitialPhase(Supplier<GamePhase> initialPhaseSupplier) {
        this.initialPhaseSupplier = initialPhaseSupplier;
        return this;
    }

    /**
     * Monta a partida, aplicando os valores padrao ausentes.
     *
     * @return partida pronta para {@link Match#start()}
     * @throws com.cardframework.exception.RuleConfigurationException se a
     *         fabrica de baralho declarada pelas regras devolver {@code null}
     * @throws IllegalArgumentException se nenhum jogador tiver sido informado
     */
    public Match build() {
        if (players.isEmpty()) {
            throw new IllegalArgumentException("A partida precisa de ao menos um jogador.");
        }
        EventBus bus = eventBus != null ? eventBus : new EventBus();
        listeners.forEach(bus::subscribe);

        Deck matchDeck = deck != null ? deck : rules.getDeckFactory().createDeck();
        if (matchDeck == null) {
            throw new com.cardframework.exception.RuleConfigurationException(
                    "A fabrica de baralho de " + rules.getGameName() + " devolveu um baralho nulo.");
        }

        MatchContext context = new MatchContext(rules, matchDeck, players, bus);
        return initialPhaseSupplier != null
                ? new DefaultMatch(context, initialPhaseSupplier)
                : new DefaultMatch(context);
    }
}
