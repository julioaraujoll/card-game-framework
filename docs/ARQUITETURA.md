# Arquitetura do Framework de Jogos de Cartas

## 1. Visão geral

O framework separa, em toda decisão de projeto, **o que é invariante em qualquer jogo
de cartas** do **que varia de um jogo para outro**.

- O invariante virou **classe concreta reutilizável**: baralho, mão, pilha da mesa,
  jogador, barramento de eventos e o motor da partida.
- O variável virou **interface (ponto de extensão)**: como criar cartas, como
  embaralhar, como distribuir, quem joga em seguida, o que pode ser feito agora, como
  se vence, o que acontece em cada fase e como o jogador decide.

O motor da partida (`AbstractMatch` + fases) nunca contém um `if` sobre qual jogo está
rodando. Ele apenas coordena abstrações. Por isso um jogo novo é escrito **sem tocar em
uma linha do núcleo**.

```
                         +----------------+
   aplicação cliente --> |   GameRules    | <-- único contrato obrigatório
                         +----------------+
                                 |  declara
       +----------+----------+---+-------+-------------+
       v          v          v           v             v
  DeckFactory DealStrategy TurnPolicy WinCondition  GameAction(s)
       |
       v
  CardFactory  ------->  Card / Deck / Hand / CardPile   (reutilizáveis)

              MatchBuilder --> Match --> GamePhase* --> EventBus --> Listeners
```

## 2. Responsabilidades das classes principais

| Classe / interface | Responsabilidade única |
|---|---|
| `Card` / `AbstractCard` | conhecer a própria identidade, visibilidade e atributos |
| `Deck` / `StandardDeck` | ser o dono das cartas ainda não distribuídas e entregar a próxima |
| `CardPile` | manter uma pilha visível na mesa (descarte, vaza, cartas comunitárias) |
| `Hand` | ser o dono das cartas de um jogador |
| `Player` | identidade, mão, pontuação e **delegação** da decisão à estratégia |
| `DecisionStrategy` | escolher uma jogada entre as legais |
| `GameAction` | representar e executar uma jogada |
| `GameRules` | reunir todas as decisões específicas do jogo |
| `GamePhase` | executar um estado da partida e indicar o próximo |
| `MatchContext` | ser o estado compartilhado da partida |
| `AbstractMatch` | conduzir o ciclo de vida (esqueleto invariante) |
| `MatchBuilder` | montar uma partida consistente |
| `EventBus` | distribuir eventos aos observadores |

## 3. Padrões GoF aplicados

### 3.1 Factory Method e Abstract Factory — `com.cardframework.factory`

**Problema.** O baralho, a distribuição e a partida precisam de cartas, mas não podem
conhecer as classes concretas de cada jogo. Se `StandardDeck` fizesse
`new StandardCard(...)`, seria impossível reaproveitá-lo em Uno ou Super Trunfo.

**Solução.** `CardFactory` isola a criação (Factory Method) e `DeckFactory` isola a
montagem do produto composto (Abstract Factory: quantas cópias do catálogo, embaralhado
ou não, qual algoritmo de embaralhamento).

**Onde aparece a geração aleatória exigida.** `AbstractCardFactory#createRandomCard()`
implementa o sorteio uma única vez, sobre o catálogo que a subclasse informa em
`createFullSet()`. Qualquer jogo ganha geração aleatória de graça. `RandomDeckFactory`
usa esse sorteio para montar montes inteiramente aleatórios, e `DuplicatedCard` garante
identificadores únicos quando o sorteio repete uma carta.

**Reprodutibilidade.** Todas as fábricas aceitam semente (`new StandardCardFactory(42L)`),
o que torna testes automatizados e replay de partidas deterministas.

### 3.2 Strategy — usado em seis eixos

É o padrão central do framework. Cada eixo de variação virou uma estratégia:

| Interface | O que varia | Implementações prontas |
|---|---|---|
| **`GamePhase`** | **os estados do jogo e o fluxo entre eles** | `SetupPhase`, `DealPhase`, `TurnPhase`, `EndPhase` |
| `DecisionStrategy` | como o jogador decide | `RandomDecisionStrategy`, `FirstLegalDecisionStrategy`, `InteractiveDecisionStrategy` |
| `DealStrategy` | como distribuir | `RoundRobinDealStrategy`, `AllAtOnceDealStrategy`, `NoDealStrategy` |
| `WinCondition` | como se vence | `FirstToEmptyHandWinCondition`, `HighestScoreWinCondition`, `ScoreThresholdWinCondition` |
| `TurnPolicy` | quem joga em seguida | `ClockwiseTurnPolicy`, `ReversibleTurnPolicy` |
| `ShuffleStrategy` | como embaralhar | `RandomShuffleStrategy`, `NoShuffleStrategy` |

**Strategy para os estados do jogo.** Cada fase é uma estratégia intercambiável que
executa seu trecho e **devolve a próxima fase**. `AbstractMatch` só sabe fazer
`fase = fase.execute(contexto)`; não conhece nenhuma fase concreta. Um jogo com fase de
apostas (Poker), de virada de carta (Truco) ou de escolha de cor (Uno) apenas fornece
suas fases via `MatchBuilder#withInitialPhase(...)`.

A alternativa — um `switch` sobre um enum de estados dentro da partida — obrigaria a
alterar o núcleo a cada jogo novo, violando o Princípio Aberto/Fechado. Optou-se por
Strategy em vez de State porque as fases não precisam alterar o objeto que as contém:
elas são funções puras do contexto que devolvem a próxima fase, e é o próprio jogo
(e não o framework) que define o conjunto de estados existentes.

### 3.3 Template Method

- `AbstractMatch`: `start()`, `step()` e `play()` são **`final`** e definem a ordem
  invariante (validar jogadores → entrar na fase inicial → executar → encerrar). Os
  ganchos são `initialPhase()` (obrigatório) e `validatePlayers()` (opcional).
- `AbstractGameAction#execute()` é `final`: valida com `isLegal()` e só então chama
  `doExecute()`. Nenhuma ação concreta consegue, por esquecimento, executar-se em estado
  inválido.
- `AbstractCardFactory#createRandomCard()`: o algoritmo de sorteio fica na base; a
  subclasse fornece apenas o catálogo.

### 3.4 Observer — `EventBus` / `GameEventListener`

Sem Observer, a partida precisaria conhecer a interface de usuário. Com ele, o motor
apenas publica (`MATCH_STARTED`, `CARDS_DEALT`, `TURN_STARTED`, `CARD_PLAYED`,
`PHASE_CHANGED`, `MATCH_ENDED`, ...) e quem escuta é configurado de fora:
`ConsoleEventListener` no jogo de console, `InMemoryEventRecorder` nos testes e no
endpoint de histórico. Uma exceção lançada por um observador é isolada, para que um erro
de apresentação não derrube a partida.

### 3.5 Command — `GameAction`

As regras precisam **oferecer** ao jogador o que ele pode fazer, e o jogador precisa
escolher sem saber como executar. Transformar a jogada em objeto permite listá-la,
exibi-la no console, serializá-la na API, validá-la e executá-la de forma uniforme.
Ações prontas: `DrawCardAction`, `PlayCardAction`, `PassAction`.

### 3.6 Builder — `MatchBuilder` e `DeckBuilder`

Montar uma partida exige combinar regras, baralho, jogadores, barramento e fase inicial,
com vários valores opcionais. Um construtor telescópico seria ilegível. O Builder
concentra a montagem, aplica os padrões (baralho vindo da fábrica declarada nas regras,
fluxo padrão de fases) e devolve um objeto já consistente.

### 3.7 Padrões de apoio

- **Null Object**: `NoDealStrategy` e `NoShuffleStrategy` evitam tratar `null` como
  "sem comportamento".
- **Iterator**: `Deck`, `Hand` e `CardPile` implementam `Iterable` sobre cópias
  imutáveis — percorre-se sem acessar a coleção interna.
- **Decorator**: `DuplicatedCard` acrescenta identidade única a uma carta repetida,
  preservando nome e atributos da original.

## 4. Princípios SOLID

- **SRP.** Cada classe da tabela da seção 2 tem um motivo único para mudar. Um exemplo
  concreto: `Hand` muda se mudar a forma de guardar cartas do jogador; `WinCondition`
  muda se mudar o critério de vitória. Antes da separação, os dois estariam em "Jogo".
- **OCP.** Adicionar Blackjack ou Uno significa **criar** classes (regras, fases, ações,
  cartas), nunca **editar** o núcleo. Os testes provam isso: dois jogos completamente
  diferentes (`TestWarRules`, por pontuação; `TestRaceRules`, por esvaziar a mão) rodam
  no mesmo motor sem qualquer alteração nele.
- **LSP.** As hierarquias substituem corretamente: qualquer `AbstractCard` funciona onde
  se espera `Card`; qualquer `Player` funciona onde se espera `Player` — inclusive porque
  `chooseAction` é `final` e valida a escolha, impedindo que uma subclasse enfraqueça a
  invariante "a ação escolhida está entre as legais".
- **ISP.** As interfaces são pequenas e coesas (`ShuffleStrategy`, `DealStrategy`,
  `WinCondition`, `TurnPolicy`, `DeckFactory` e `GameEventListener` são funcionais).
  `GameRules` é a maior por ser o ponto de configuração do jogo, mas
  `AbstractGameRules` já implementa os ganchos e os padrões, de modo que ninguém escreve
  método que não usa.
- **DIP.** O núcleo depende apenas de abstrações. `TurnPhase`, por exemplo, conversa com
  `GameRules`, `TurnPolicy`, `WinCondition`, `GameAction` e `Player` — nenhuma classe
  concreta de jogo. As dependências concretas são injetadas por construtor
  (`MatchBuilder`, fábricas, estratégias).

## 5. Princípios GRASP

- **Especialista na Informação.** Quem tem a informação faz o trabalho: `Deck` compra,
  `Hand` adiciona e remove, `Player` acumula pontos, `MatchContext` conhece o estado da
  partida, `GameRules` decide o que é legal.
- **Criador.** `MatchBuilder` cria `MatchContext` e `Match` porque agrega os dados
  necessários; `CardFactory` cria cartas; `DeckFactory` cria baralhos.
- **Baixo acoplamento.** `MatchContext` é o mediador de estado: fases, ações e
  estratégias recebem o contexto e não precisam referenciar umas às outras.
- **Alta coesão.** Cada pacote trata de um assunto (`card`, `deck`, `hand`, `player`,
  `action`, `rules`, `match`, `event`, `io`, `exception`).
- **Polimorfismo.** Toda variação de comportamento é resolvida por polimorfismo, não por
  condicionais sobre tipo de jogo.
- **Indireção / Protegido de variações.** As interfaces de estratégia e fábrica são
  exatamente os pontos onde a variação foi encapsulada.
- **Fabricação Pura.** `EventBus`, `MatchBuilder`, `DeckBuilder` e `CardComparators` não
  existem no domínio real; foram criados para melhorar coesão e reuso.

## 6. Componentes reutilizáveis × Pontos de extensão

### 6.1 Componentes reutilizáveis (prontos, não precisam ser reescritos)

| Componente | Por que é reutilizável |
|---|---|
| `StandardDeck`, `DeckBuilder`, `CardPile` | a estrutura de um monte é a mesma em todo jogo; o que muda são as cartas e o embaralhamento, e ambos são injetados |
| `Hand` | guardar cartas de um jogador é idêntico em todo jogo; o limite é parâmetro |
| `StandardCard`, `Suit`, `Rank`, `StandardCardFactory` | baralho francês serve a Poker, Blackjack e Truco sem nenhuma linha nova |
| `Player`, `HumanPlayer`, `BotPlayer` | identidade, mão e pontuação não variam; o comportamento sai por estratégia |
| `DrawCardAction`, `PlayCardAction`, `PassAction` | comprar, jogar e passar aparecem em quase todos os jogos |
| `EventBus`, `InMemoryEventRecorder`, `ConsoleEventListener` | infraestrutura de eventos independente de jogo |
| `AbstractMatch`, `DefaultMatch`, `MatchBuilder`, `MatchContext` | o ciclo de vida de uma partida é o mesmo |
| Fases padrão (`Setup`, `Deal`, `Turn`, `End`) | cobrem o fluxo típico; só jogos atípicos as substituem |
| Estratégias prontas de distribuição, vitória, turno e embaralhamento | cobrem os casos mais comuns |
| Hierarquia de exceções | tratamento de erro uniforme para console e API |

### 6.2 Pontos de extensão (o que cada jogo implementa)

O enunciado exige no mínimo cinco. O framework oferece **quinze**, marcados no Javadoc
com `PONTO DE EXTENSAO n`:

| # | Extensão | Como estender | Exemplo de uso |
|---|---|---|---|
| 1 | Tipos de carta | herdar `AbstractCard` | `UnoCard` com cor e efeito; `TrunfoCard` com atributos numéricos |
| 2 | Embaralhamento | implementar `ShuffleStrategy` | corte simples; ordem fixa para depuração |
| 3 | Criação de cartas | herdar `AbstractCardFactory` | catálogo do Uno (108 cartas) |
| 4 | Composição do baralho | implementar `DeckFactory` | Blackjack de cassino com 6 maços |
| 5 | Reação a eventos | implementar `GameEventListener` | placar em tela, log, WebSocket |
| 6 | Novas jogadas | herdar `AbstractGameAction` | "pedir truco", "gritar Uno", "parar" |
| 7 | Inteligência do jogador | implementar `DecisionStrategy` | bot que conta cartas no Blackjack |
| 8 | **Estados/fluxo do jogo** | implementar `GamePhase` | fase de apostas; fase de escolha de cor |
| 9 | Motor da partida | herdar `AbstractMatch` | melhor de três; torneio |
| 10 | Distribuição | implementar `DealStrategy` | 3 cartas + 1 virada (Truco) |
| 11 | Forma de vencer | implementar `WinCondition` | 21 sem estourar; maior mão de Poker |
| 12 | Ordem de jogada | implementar `TurnPolicy` | inversão e bloqueio do Uno |
| 13 | Regras do jogo | herdar `AbstractGameRules` | `BlackjackRules`, `UnoRules` |
| 14 | Entrada do jogador humano | implementar `InputProvider` | console, roteiro de teste, requisição HTTP |
| 15 | Estado específico do jogo | `MatchContext#putState/getState` | naipe corrente, valor da mão, aposta |

## 7. Diagrama de classes simplificado

```mermaid
classDiagram
    class Card { <<interface>> +getId() +getDisplayName() +isFaceUp() +getAttributes() }
    class AbstractCard { <<abstract>> +reveal() +hide() #buildAttributes() }
    class StandardCard
    Card <|.. AbstractCard
    AbstractCard <|-- StandardCard

    class CardFactory { <<interface>> +createCard(spec) +createRandomCard() +createFullSet() }
    class AbstractCardFactory { <<abstract>> }
    class StandardCardFactory
    class DeckFactory { <<interface>> +createDeck() }
    CardFactory <|.. AbstractCardFactory
    AbstractCardFactory <|-- StandardCardFactory
    CardFactory ..> Card : cria
    DeckFactory ..> Deck : cria
    DeckFactory o-- CardFactory

    class Deck { <<interface>> +draw() +shuffle() +getCards() }
    class StandardDeck
    class ShuffleStrategy { <<interface>> +shuffle(cards) }
    Deck <|.. StandardDeck
    StandardDeck o-- ShuffleStrategy
    Deck "1" *-- "0..*" Card

    class Hand { +add() +remove() +getCards() }
    Hand "1" *-- "0..*" Card

    class Player { <<abstract>> +chooseAction() +isHuman() }
    class HumanPlayer
    class BotPlayer
    class DecisionStrategy { <<interface>> +decide(ctx, player, actions) }
    Player <|-- HumanPlayer
    Player <|-- BotPlayer
    Player "1" *-- "1" Hand
    Player o-- DecisionStrategy

    class GameAction { <<interface>> +isLegal() +execute() }
    class AbstractGameAction { <<abstract>> #doExecute() }
    GameAction <|.. AbstractGameAction
    AbstractGameAction <|-- DrawCardAction
    AbstractGameAction <|-- PlayCardAction
    AbstractGameAction <|-- PassAction

    class GameRules { <<interface>> +getLegalActions() +onTurnEnd() }
    class AbstractGameRules { <<abstract>> }
    class DealStrategy { <<interface>> }
    class WinCondition { <<interface>> }
    class TurnPolicy { <<interface>> }
    GameRules <|.. AbstractGameRules
    GameRules o-- DeckFactory
    GameRules o-- DealStrategy
    GameRules o-- WinCondition
    GameRules o-- TurnPolicy
    GameRules ..> GameAction : oferece

    class Match { <<interface>> +start() +step() +play() }
    class AbstractMatch { <<abstract>> #initialPhase() }
    class DefaultMatch
    class MatchBuilder
    class MatchContext
    class GamePhase { <<interface>> +execute(ctx) GamePhase }
    class MatchResult
    Match <|.. AbstractMatch
    AbstractMatch <|-- DefaultMatch
    AbstractMatch "1" *-- "1" MatchContext
    AbstractMatch o-- GamePhase
    GamePhase <|.. SetupPhase
    GamePhase <|.. DealPhase
    GamePhase <|.. TurnPhase
    GamePhase <|.. EndPhase
    MatchBuilder ..> Match : cria
    MatchContext o-- GameRules
    MatchContext "1" *-- "1" Deck
    MatchContext "1" o-- "2..*" Player
    MatchContext "1" *-- "0..*" CardPile
    MatchContext --> MatchResult

    class EventBus { +subscribe() +publish() }
    class GameEventListener { <<interface>> +onEvent(e) }
    MatchContext o-- EventBus
    EventBus "1" o-- "0..*" GameEventListener
```

## 8. Encapsulamento e tratamento de exceções

**Coleções internas.** Nenhuma coleção interna é devolvida por referência.
`Deck#getCards()`, `Hand#getCards()`, `CardPile#getCards()`, `MatchContext#getPlayers()`,
`Card#getAttributes()`, `GameEvent#getPayload()` e `EventBus#getListeners()` devolvem
cópias imutáveis; a iteração (`Iterable`) também ocorre sobre a cópia. Há testes
automatizados verificando que a modificação dessas listas lança
`UnsupportedOperationException`.

**Exceções.** Toda a hierarquia deriva de `CardGameException` (não verificada, por
representar violação de regra de negócio). Cada situação tem um tipo específico:
`EmptyDeckException`, `InvalidMoveException`, `IllegalMatchStateException`,
`HandFullException`, `CardNotFoundException`, `InvalidPlayerCountException` e
`RuleConfigurationException`. Nenhum método sinaliza erro por `null` ou código de
retorno; ausência legítima é representada por `Optional`. A tabela de mapeamento para
status HTTP está em [API-ENDPOINTS.md](API-ENDPOINTS.md).

**Proteções ativas.** `Player#chooseAction` rejeita ação fora das legais;
`AbstractGameAction#execute` valida antes de agir; `TurnPhase` acusa regras que não
oferecem nenhuma ação; `AbstractMatch#play()` aborta após 100.000 passos, denunciando
condição de vitória que nunca se satisfaz.

## 9. Testes automatizados

65 testes JUnit 5, cobrindo: fábricas (inclusive reprodutibilidade do sorteio), baralho,
mão, pilhas, eventos, as três famílias de estratégias, ações, validações de ciclo de vida
e **duas partidas completas de ponta a ponta**, com jogos de regras distintas
(`TestWarRules` e `TestRaceRules`, em `src/test/java/com/cardframework/testgame/`).
Como os jogos de teste usam baralho não embaralhado e decisão determinística, o resultado
esperado é calculado à mão e verificado (vencedor, placar, número de turnos e sequência
de eventos).

```bash
mvn test
```

## 10. Próximos passos

1. Módulo `games/blackjack` — primeira aplicação cliente, em console.
2. Módulo `games/uno` — segundo jogo, com regras suficientemente diferentes
   (`ReversibleTurnPolicy`, `UnoCard`, fase de escolha de cor) para demonstrar
   extensibilidade na defesa.
3. Módulo `api` — backend REST expondo os 24 endpoints marcados, consumindo o framework
   como biblioteca.
