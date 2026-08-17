# card-game-framework

# Framework de Jogos de Cartas

Mini framework orientado a objetos, reutilizável, para construção de jogos de cartas
(Blackjack, Uno, Truco, Poker, Super Trunfo, ...).

Este repositório contém, nesta etapa, **apenas o framework** (`framework-core`).
Os jogos concretos e a camada REST entram como módulos separados, garantindo o
requisito de separação entre código da solução e código das aplicações cliente.

## Estrutura

```
Framework-Cartas/
├── pom.xml                  # POM pai (multi-módulo)
├── framework-core/          # A SOLUÇÃO: framework puro, sem dependências externas
│   └── src/main/java/com/cardframework/
│       ├── card/            # Carta, AbstractCard, StandardCard, Suit, Rank
│       ├── deck/            # Deck, StandardDeck, DeckBuilder, CardPile, ShuffleStrategy
│       ├── factory/         # CardFactory, DeckFactory (padrão Factory)
│       ├── hand/            # Hand
│       ├── player/          # Player, HumanPlayer, BotPlayer, DecisionStrategy
│       ├── action/          # GameAction e ações prontas (padrão Command)
│       ├── rules/           # GameRules + DealStrategy, WinCondition, TurnPolicy
│       ├── match/           # Match, MatchBuilder, MatchContext, GamePhase (estados)
│       ├── event/           # EventBus, GameEvent (padrão Observer)
│       ├── io/              # InputProvider (console / roteiro / REST)
│       └── exception/       # Hierarquia de exceções
├── docs/
│   ├── ARQUITETURA.md       # Decisões de projeto, padrões, SOLID/GRASP, extensão
│   └── API-ENDPOINTS.md     # Endpoints REST do backend (marcados)
└── (futuro) games/ e api/   # APLICAÇÕES CLIENTE: jogos e camada REST
```

## Comandos

Compilar:

```bash
mvn compile
```

Rodar os testes automatizados (65 testes):

```bash
mvn test
```

Gerar o Javadoc da API pública:

```bash
mvn javadoc:javadoc
```

## Como criar um jogo com o framework

Três passos, nada além disso:

```java
// 1. Descrever o jogo implementando GameRules
public class MeuJogoRules extends AbstractGameRules {

    public String getGameName() { return "Meu Jogo"; }

    public DeckFactory getDeckFactory() {
        return new StandardDeckFactory(new StandardCardFactory());
    }

    public DealStrategy getDealStrategy() { return new RoundRobinDealStrategy(5); }

    public WinCondition getWinCondition() { return new FirstToEmptyHandWinCondition(); }

    public List<GameAction> getLegalActions(MatchContext ctx, Player player) {
        List<GameAction> actions = new ArrayList<>();
        for (Card card : player.getHand()) {
            actions.add(new PlayCardAction(player, card));
        }
        actions.add(new DrawCardAction(player));
        return List.copyOf(actions);
    }
}

// 2. Montar a partida
Match match = MatchBuilder.forGame(new MeuJogoRules())
        .withPlayer(new HumanPlayer("p1", "Ana", new ConsoleInputProvider()))
        .withPlayer(new BotPlayer("p2", "Bot"))
        .withListener(new ConsoleEventListener())
        .build();

// 3. Executar
MatchResult resultado = match.play();          // console: roda até o fim
// ou, no backend REST: match.start() + match.step() a cada requisição
```

## Padrões GoF utilizados

| Padrão                                | Onde                                                                                                                   | Para quê                                                                                              |
| ------------------------------------- | ---------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------- |
| **Factory Method / Abstract Factory** | `CardFactory`, `AbstractCardFactory`, `DeckFactory`, `StandardDeckFactory`, `RandomDeckFactory`                        | criar cartas (inclusive **aleatórias**) e montar baralhos sem que o núcleo conheça os tipos concretos |
| **Strategy**                          | `GamePhase` (**estados do jogo**), `DecisionStrategy`, `DealStrategy`, `WinCondition`, `TurnPolicy`, `ShuffleStrategy` | trocar comportamento variável sem alterar o motor da partida                                          |
| **Template Method**                   | `AbstractMatch`, `AbstractGameAction`, `AbstractCardFactory`                                                           | fixar o esqueleto invariante e abrir só os ganchos                                                    |
| **Observer**                          | `EventBus`, `GameEventListener`                                                                                        | desacoplar a partida da interface (console, log, REST)                                                |
| **Command**                           | `GameAction` e subclasses                                                                                              | jogadas como objetos: listáveis, validáveis, serializáveis                                            |
| **Builder**                           | `MatchBuilder`, `DeckBuilder`                                                                                          | montagem fluente e validada de partidas e baralhos                                                    |

Detalhamento, justificativas e pontos de extensão: [docs/ARQUITETURA.md](docs/ARQUITETURA.md).
Endpoints do backend: [docs/API-ENDPOINTS.md](docs/API-ENDPOINTS.md).
