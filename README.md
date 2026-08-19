# card-game-framework

# Framework de Jogos de Cartas

Mini framework orientado a objetos, reutilizável, para construção de jogos de cartas
(Blackjack, Uno, Truco, Poker, Super Trunfo, ...).

Este repositório contém o framework (`framework-core`) e a primeira aplicação
cliente construída sobre ele: um **Blackjack completo e jogável em console**
(`client`), sem nenhuma alteração no núcleo. A camada REST (`api`) ainda é um
módulo futuro.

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
├── client/                  # APLICAÇÃO CLIENTE: Blackjack em console (com.blackjack)
│   └── src/main/java/com/blackjack/
│       ├── Main.java         # ponto de entrada (console)
│       ├── model/            # BlackjackHand, BlackjackMatchState, HandStatus
│       ├── config/           # BlackjackConfig (regras configuráveis)
│       ├── action/           # BetAction, HitAction, StandAction, DoubleDownAction, SplitAction
│       ├── rules/            # BlackjackRules + fases próprias (Betting/Deal/Check/PlayerTurn/Dealer/Settlement)
│       └── strategy/         # BasicBotStrategy (DecisionStrategy do bot)
├── docs/
│   ├── ARQUITETURA.md       # Decisões de projeto, padrões, SOLID/GRASP, extensão
│   ├── API-ENDPOINTS.md     # Endpoints REST do backend (marcados)
│   └── BLACKJACK-RULES.md   # Especificação de regras do Blackjack
└── (futuro) api/            # APLICAÇÃO CLIENTE: camada REST
```

## Comandos

Compilar (todos os módulos):

```bash
mvn compile
```

Rodar os testes automatizados (77 testes: 65 do `framework-core` + 12 do Blackjack):

```bash
mvn test
```

Gerar o Javadoc da API pública:

```bash
mvn javadoc:javadoc
```

Jogar o Blackjack em console:

```bash
mvn -pl client -am compile
java -cp "framework-core/target/classes;client/target/classes" com.blackjack.Main
```

(em Linux/macOS troque `;` por `:` no classpath)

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

## Blackjack: a prova prática da arquitetura

O `client` implementa o Blackjack (regras completas em
[docs/BLACKJACK-RULES.md](docs/BLACKJACK-RULES.md)) **sem alterar uma linha do
`framework-core`**:

- `BlackjackRules extends AbstractGameRules` é o único ponto de configuração.
- Como uma rodada de Blackjack precisa de várias ações seguidas por jogador
  (e várias mãos, após um `SPLIT`) antes de passar a vez — algo que a
  `TurnPhase` genérica não faz — o jogo substitui o fluxo padrão por seis
  `GamePhase` próprias (apostas, distribuição, checagem de Blackjack, turnos
  dos jogadores, turno do dealer, liquidação), reaproveitando a `EndPhase`
  padrão do framework no final.
- Cada jogada (`Bet`, `Hit`, `Stand`, `Double`, `Split`) é um `GameAction`
  próprio, escolhido por `Player#chooseAction` através de uma
  `DecisionStrategy` (console para o humano, `BasicBotStrategy` para o bot) —
  inclusive a aposta passa por esse mesmo mecanismo.
- O estado específico do jogo (mãos, saldo, mão sendo decidida) vive em
  `MatchContext#putState`, sem o núcleo precisar conhecer esses conceitos.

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
Regras do Blackjack: [docs/BLACKJACK-RULES.md](docs/BLACKJACK-RULES.md).
