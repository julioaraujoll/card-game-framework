# Endpoints do backend

> **Estado atual:** nesta etapa foi entregue **apenas o framework** (`framework-core`),
> que é uma biblioteca pura, sem dependência de framework web. Os endpoints abaixo
> estão **marcados e especificados**, cada um já mapeado para o método da API pública
> que irá atendê-lo. A implementação entra no módulo `api` (Spring Boot), que será um
> módulo cliente do framework — o núcleo não muda para expô-los.

Prefixo: `/api/v1`
Formato: JSON (`application/json`)

---

## 1. Catálogo de jogos

| # | Método | Endpoint | Descrição | Mapeia para |
|---|---|---|---|---|
| 1 | `GET` | `/games` | Lista os jogos registrados no backend | `GameRules#getGameName()` de cada implementação registrada |
| 2 | `GET` | `/games/{gameId}` | Metadados do jogo: mínimo/máximo de jogadores, estratégias configuradas | `GameRules#getMinPlayers()`, `#getMaxPlayers()`, `#getDealStrategy()`, `#getWinCondition()` |

---

## 2. Ciclo de vida da partida

| # | Método | Endpoint | Descrição | Mapeia para |
|---|---|---|---|---|
| 3 | `POST` | `/matches` | Cria uma partida. Corpo: `gameId` e lista de jogadores (`name`, `type` = `HUMAN`/`BOT`, `strategy`). Responde `201` com `matchId` | `MatchBuilder.forGame(...).withPlayer(...).build()` |
| 4 | `GET` | `/matches` | Lista as partidas em memória | registro de partidas do módulo `api` |
| 5 | `GET` | `/matches/{matchId}` | Estado completo: status, fase, jogador da vez, turno, tamanho do baralho, placar | `Match#getStatus()`, `#getCurrentPhaseName()`, `MatchContext` |
| 6 | `POST` | `/matches/{matchId}/start` | Inicia a partida (executa a fase de preparação) | `Match#start()` |
| 7 | `POST` | `/matches/{matchId}/step` | Avança **um** passo da fase corrente e devolve o novo estado | `Match#step()` |
| 8 | `POST` | `/matches/{matchId}/play` | Executa a partida até o fim (válido quando todos os jogadores são bots) | `Match#play()` |
| 9 | `DELETE` | `/matches/{matchId}` | Abandona a partida | `Match#abort()` |
| 10 | `GET` | `/matches/{matchId}/result` | Resultado final: vencedores, motivo e placar. `409` se ainda não terminou | `Match#getResult()` → `MatchResult` |
| 11 | `GET` | `/matches/{matchId}/phase` | Fase (estado) corrente da partida | `Match#getCurrentPhaseName()`, `MatchStatus` |

O par **`/start` + `/step`** é o motivo pelo qual `Match` expõe execução passo a passo:
uma requisição HTTP avança exatamente um turno e devolve o controle, sem thread bloqueada.

---

## 3. Jogadores, mão e jogadas

| # | Método | Endpoint | Descrição | Mapeia para |
|---|---|---|---|---|
| 12 | `GET` | `/matches/{matchId}/players` | Jogadores da partida: id, nome, tipo, pontuação, nº de cartas | `MatchContext#getPlayers()` |
| 13 | `GET` | `/matches/{matchId}/players/{playerId}/hand` | Mão do jogador (cartas viradas para baixo dos oponentes são omitidas) | `Player#getHand()` → `Hand#getCards()`, `Card#isFaceUp()` |
| 14 | `GET` | `/matches/{matchId}/players/{playerId}/legal-actions` | Jogadas legais no momento, com `name`, `description` e `cardId` | `GameRules#getLegalActions(MatchContext, Player)` |
| 15 | `POST` | `/matches/{matchId}/players/{playerId}/actions` | Envia a jogada escolhida. Corpo: `actionIndex` (ou `actionName` + `cardId`). Enfileira a decisão e avança o turno | `ScriptedInputProvider#queueChoice(int)` + `Match#step()` |

O endpoint 15 é exatamente o motivo da abstração `InputProvider`: o jogador humano
não sabe se a decisão veio do teclado ou de uma requisição HTTP.

---

## 4. Mesa (baralho e pilhas)

| # | Método | Endpoint | Descrição | Mapeia para |
|---|---|---|---|---|
| 16 | `GET` | `/matches/{matchId}/deck` | Quantidade de cartas restantes (nunca a composição, para não vazar informação) | `Deck#size()`, `Deck#isEmpty()` |
| 17 | `GET` | `/matches/{matchId}/piles` | Pilhas existentes na mesa e seus tamanhos | `MatchContext#getPiles()` |
| 18 | `GET` | `/matches/{matchId}/piles/{pileName}` | Conteúdo visível de uma pilha (topo do descarte, cartas comunitárias) | `CardPile#peek()`, `CardPile#getCards()` |

---

## 5. Eventos (padrão Observer)

| # | Método | Endpoint | Descrição | Mapeia para |
|---|---|---|---|---|
| 19 | `GET` | `/matches/{matchId}/events` | Histórico de eventos da partida. Parâmetro `since` devolve apenas os posteriores ao índice informado (polling incremental) | `InMemoryEventRecorder#getEvents()` |
| 20 | `GET` | `/matches/{matchId}/events?type=CARD_PLAYED` | Filtra por tipo de evento | `InMemoryEventRecorder#getEventsOfType(GameEventType)` |

O registro é feito assinando um `InMemoryEventRecorder` no `MatchBuilder` da partida.

---

## 6. Cartas e baralhos (padrão Factory)

| # | Método | Endpoint | Descrição | Mapeia para |
|---|---|---|---|---|
| 21 | `GET` | `/cards/factories` | Fábricas de carta registradas | `CardFactory#getFactoryName()` |
| 22 | `POST` | `/cards/random` | **Gera cartas aleatórias.** Corpo: `factory`, `quantity`, `seed` (opcional, para reprodutibilidade) | `CardFactory#createRandomCard()` / `#createRandomCards(int)` |
| 23 | `GET` | `/cards/{specification}` | Cria uma carta específica, ex.: `/cards/ACE-SPADES` | `CardFactory#createCard(String)` |
| 24 | `POST` | `/decks` | Gera um baralho avulso. Corpo: `factory`, `copies`, `shuffled`, `seed` | `DeckFactory#createDeck()` (`StandardDeckFactory` / `RandomDeckFactory`) |

O endpoint 22 é a exposição direta do requisito **"Factory para gerar cartas aleatórias"**.

---

## 7. Tratamento de erros

A hierarquia de exceções do framework já é o mapa de status HTTP do backend
(um único `@RestControllerAdvice` cobre toda a API):

| Exceção | Status HTTP | Situação |
|---|---|---|
| `InvalidMoveException` | `422 Unprocessable Entity` | jogada ilegal para o estado atual |
| `IllegalMatchStateException` | `409 Conflict` | operação fora do ciclo de vida (ex.: `step` antes de `start`) |
| `InvalidPlayerCountException` | `400 Bad Request` | quantidade de jogadores fora dos limites das regras |
| `CardNotFoundException` | `404 Not Found` | carta/especificação inexistente |
| `EmptyDeckException` | `409 Conflict` | compra em baralho vazio |
| `HandFullException` | `422 Unprocessable Entity` | limite da mão excedido |
| `RuleConfigurationException` | `500 Internal Server Error` | regras do jogo mal configuradas |
| `CardGameException` (demais) | `500 Internal Server Error` | erro de domínio não previsto |
| `IllegalArgumentException` | `400 Bad Request` | argumento inválido na requisição |

---

## Resumo

**24 endpoints** distribuídos em 6 grupos. Nenhum deles exige alteração no
`framework-core`: todos consomem métodos que já existem na API pública. É a
demonstração prática de que o framework é independente da interface — o mesmo núcleo
atende ao jogo de console e a este backend.
