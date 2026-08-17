package com.cardframework.match;

import com.cardframework.deck.CardPile;
import com.cardframework.deck.Deck;
import com.cardframework.event.EventBus;
import com.cardframework.event.GameEvent;
import com.cardframework.exception.IllegalMatchStateException;
import com.cardframework.player.Player;
import com.cardframework.rules.GameRules;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Estado compartilhado de uma partida em andamento.
 *
 * <p>E o objeto que circula por todo o framework: fases, regras, acoes e
 * estrategias recebem o contexto e consultam nele tudo o que precisam. Essa
 * decisao evita que essas classes precisem referenciar umas as outras
 * diretamente, reduzindo drasticamente o acoplamento.</p>
 *
 * <p>Todas as colecoes expostas sao imutaveis. Alteracoes de estado passam por
 * metodos com nome de intencao ({@link #advanceTurn()},
 * {@link #setCurrentPlayer(Player)}), o que preserva as invariantes da
 * partida.</p>
 *
 * <p>O mapa de estado livre ({@link #putState(String, Object)}) e um ponto de
 * extensao deliberado: jogos guardam ali informacoes proprias - naipe corrente
 * do Uno, valor da mao de Truco, aposta do Poker - sem que o framework precise
 * conhecer esses conceitos.</p>
 */
public class MatchContext {

    /** Nome da pilha de descarte criada automaticamente em toda partida. */
    public static final String DISCARD_PILE = "descarte";

    private final GameRules rules;
    private final Deck deck;
    private final List<Player> players;
    private final Map<String, CardPile> piles = new LinkedHashMap<>();
    private final Map<String, Object> sharedState = new LinkedHashMap<>();
    private final EventBus eventBus;

    private Player currentPlayer;
    private int turnNumber;
    private int roundNumber;
    private MatchStatus status = MatchStatus.NOT_STARTED;
    private MatchResult result;
    private String currentPhaseName = "nao-iniciada";

    /**
     * Cria o contexto de uma partida.
     *
     * @param rules    regras do jogo
     * @param deck     baralho da partida
     * @param players  jogadores participantes, na ordem de assento
     * @param eventBus barramento de eventos
     * @throws NullPointerException     se algum argumento for nulo
     * @throws IllegalArgumentException se a lista de jogadores estiver vazia
     */
    public MatchContext(GameRules rules, Deck deck, List<Player> players, EventBus eventBus) {
        this.rules = Objects.requireNonNull(rules, "As regras do jogo nao podem ser nulas.");
        this.deck = Objects.requireNonNull(deck, "O baralho nao pode ser nulo.");
        this.eventBus = Objects.requireNonNull(eventBus, "O barramento de eventos nao pode ser nulo.");
        Objects.requireNonNull(players, "A lista de jogadores nao pode ser nula.");
        if (players.isEmpty()) {
            throw new IllegalArgumentException("A partida precisa de ao menos um jogador.");
        }
        this.players = List.copyOf(players);
        this.piles.put(DISCARD_PILE, new CardPile(DISCARD_PILE));
    }

    /**
     * @return regras do jogo em execucao
     */
    public GameRules getRules() {
        return rules;
    }

    /**
     * @return baralho da partida
     */
    public Deck getDeck() {
        return deck;
    }

    /**
     * @return lista imutavel de jogadores, na ordem de assento
     */
    public List<Player> getPlayers() {
        return players;
    }

    /**
     * Busca um jogador pelo identificador.
     *
     * @param playerId identificador procurado
     * @return o jogador, se participar da partida
     */
    public Optional<Player> findPlayer(String playerId) {
        return players.stream().filter(player -> player.getId().equals(playerId)).findFirst();
    }

    /**
     * @return jogador da vez, ou {@code null} antes do primeiro turno
     */
    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    /**
     * Define o jogador da vez.
     *
     * @param currentPlayer jogador que passa a jogar
     * @throws IllegalArgumentException se o jogador nao participar da partida
     */
    public void setCurrentPlayer(Player currentPlayer) {
        if (currentPlayer != null && !players.contains(currentPlayer)) {
            throw new IllegalArgumentException(
                    "O jogador " + currentPlayer.getName() + " nao participa desta partida.");
        }
        this.currentPlayer = currentPlayer;
    }

    /**
     * Recupera uma pilha da mesa, criando-a na primeira utilizacao.
     *
     * @param name nome da pilha
     * @return pilha correspondente
     * @throws IllegalArgumentException se o nome for nulo ou em branco
     */
    public CardPile getPile(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("O nome da pilha nao pode ser nulo ou vazio.");
        }
        return piles.computeIfAbsent(name, CardPile::new);
    }

    /**
     * @return pilha de descarte padrao da partida
     */
    public CardPile getDiscardPile() {
        return getPile(DISCARD_PILE);
    }

    /**
     * @return mapa imutavel com todas as pilhas da mesa
     */
    public Map<String, CardPile> getPiles() {
        return Map.copyOf(piles);
    }

    /**
     * Guarda uma informacao especifica do jogo no contexto.
     *
     * @param key   chave do dado
     * @param value valor do dado
     * @throws IllegalArgumentException se a chave for nula ou em branco
     */
    public void putState(String key, Object value) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("A chave do estado nao pode ser nula ou vazia.");
        }
        sharedState.put(key, value);
    }

    /**
     * Recupera uma informacao especifica do jogo, com conversao de tipo segura.
     *
     * @param key  chave do dado
     * @param type tipo esperado
     * @param <T>  tipo esperado
     * @return o valor, se presente e do tipo informado
     */
    public <T> Optional<T> getState(String key, Class<T> type) {
        Object value = sharedState.get(key);
        if (type.isInstance(value)) {
            return Optional.of(type.cast(value));
        }
        return Optional.empty();
    }

    /**
     * Recupera uma informacao especifica do jogo com valor padrao.
     *
     * @param key          chave do dado
     * @param type         tipo esperado
     * @param defaultValue valor devolvido quando a chave nao existe
     * @param <T>          tipo esperado
     * @return o valor armazenado ou o padrao
     */
    public <T> T getStateOrDefault(String key, Class<T> type, T defaultValue) {
        return getState(key, type).orElse(defaultValue);
    }

    /**
     * @return mapa imutavel com todo o estado especifico do jogo
     */
    public Map<String, Object> getSharedState() {
        return Map.copyOf(sharedState);
    }

    /**
     * @return numero do turno atual, iniciando em zero antes do primeiro turno
     */
    public int getTurnNumber() {
        return turnNumber;
    }

    /**
     * @return numero da rodada atual
     */
    public int getRoundNumber() {
        return roundNumber;
    }

    /** Avanca o contador de turnos. */
    public void advanceTurn() {
        this.turnNumber++;
    }

    /** Avanca o contador de rodadas. */
    public void advanceRound() {
        this.roundNumber++;
    }

    /**
     * @return situacao macro da partida
     */
    public MatchStatus getStatus() {
        return status;
    }

    /**
     * Atualiza a situacao da partida.
     *
     * @param status nova situacao
     * @throws NullPointerException se o status for nulo
     */
    public void setStatus(MatchStatus status) {
        this.status = Objects.requireNonNull(status, "O status da partida nao pode ser nulo.");
    }

    /**
     * @return nome da fase corrente
     */
    public String getCurrentPhaseName() {
        return currentPhaseName;
    }

    /**
     * Registra a fase corrente.
     *
     * @param currentPhaseName nome da fase
     */
    public void setCurrentPhaseName(String currentPhaseName) {
        this.currentPhaseName = currentPhaseName;
    }

    /**
     * @return resultado da partida, se ja encerrada
     */
    public Optional<MatchResult> getResult() {
        return Optional.ofNullable(result);
    }

    /**
     * Registra o resultado da partida.
     *
     * @param result resultado apurado pela condicao de vitoria
     * @throws IllegalMatchStateException se o resultado ja tiver sido definido
     */
    public void setResult(MatchResult result) {
        if (this.result != null) {
            throw new IllegalMatchStateException("O resultado desta partida ja foi definido.");
        }
        this.result = Objects.requireNonNull(result, "O resultado nao pode ser nulo.");
    }

    /**
     * Publica um evento no barramento da partida.
     *
     * @param event evento a publicar
     */
    public void publish(GameEvent event) {
        eventBus.publish(event);
    }

    /**
     * @return barramento de eventos da partida
     */
    public EventBus getEventBus() {
        return eventBus;
    }
}
