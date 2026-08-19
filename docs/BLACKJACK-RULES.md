# Especificação de Regras — Blackjack para Implementação em Framework Java

## 1. Objetivo

Implemente uma partida de **Blackjack** seguindo as regras padrão do jogo.

O jogo deve possuir **um ou mais jogadores contra um único dealer (banca)**. Cada jogador joga individualmente contra o dealer. Os jogadores não competem entre si.

O objetivo de cada mão é obter uma pontuação **mais próxima de 21 do que o dealer, sem ultrapassar 21**.

A implementação deve representar explicitamente:

- baralho;
- descarte;
- mãos dos jogadores;
- mão do dealer;
- apostas;
- turnos;
- ações legais;
- cálculo de pontuação;
- estados da rodada;
- resolução das mãos;
- pagamentos;
- condições de vitória;
- condições de derrota;
- condições de empate.

A implementação deve utilizar as extensões disponibilizadas pelo framework e **não deve modificar diretamente o `framework-core`**.

Devem ser utilizados, quando apropriado, os mecanismos fornecidos pelo framework, especialmente:

- `AbstractGameRules`;
- `GameAction`;
- `MatchBuilder`;
- `CardFactory`;
- `DecisionStrategy`;
- `GameEventListener`.

---

# 2. Conceitos fundamentais

## 2.1 Participantes

Existem dois tipos de participante:

### Player

Representa o jogador humano ou um jogador controlado por uma `DecisionStrategy`.

Cada jogador deve possuir:

- saldo;
- aposta atual;
- uma ou mais mãos;
- estado de cada mão;
- ações disponíveis.

### Dealer

Representa a banca.

O dealer possui uma única mão principal durante uma rodada.

O dealer não pode escolher livremente suas ações. Ele deve seguir a regra padrão do Blackjack:

- comprar cartas enquanto sua pontuação for menor que 17;
- parar quando sua pontuação for 17 ou maior.

Nesta implementação, o dealer deve **parar em qualquer 17, inclusive soft 17**.

Exemplo:

```text
Dealer:
A + 6 = 17

Resultado:
STAND
```

---

# 3. Baralho

O jogo deve utilizar um baralho padrão de **52 cartas**.

O baralho deve possuir quatro naipes:

- paus;
- ouros;
- copas;
- espadas.

Cada naipe deve possuir os seguintes valores:

- Ás;
- 2;
- 3;
- 4;
- 5;
- 6;
- 7;
- 8;
- 9;
- 10;
- Valete;
- Dama;
- Rei.

O framework deve ser responsável pelas abstrações de cartas e pelo embaralhamento sempre que essas funcionalidades estiverem disponíveis.

A implementação do Blackjack deve utilizar as extensões existentes do framework, evitando duplicar mecanismos que já estejam disponíveis no `framework-core`.

A implementação inicial deve utilizar **um único baralho de 52 cartas**.

O baralho deve ser reutilizado somente após as cartas da rodada anterior terem sido descartadas e o baralho ser novamente preparado conforme o funcionamento definido pelo framework.

---

# 4. Valor das cartas

Os valores das cartas devem ser:

| Carta |         Valor |
| ----- | ------------: |
| 2–10  | Valor nominal |
| J     |            10 |
| Q     |            10 |
| K     |            10 |
| A     |       1 ou 11 |

O Ás é uma carta especial, pois pode possuir valor 1 ou 11.

A implementação deve sempre utilizar o maior valor possível do Ás sem ultrapassar 21.

---

## 4.1 Cálculo da pontuação

O cálculo da pontuação de uma mão deve seguir estas regras:

1. Inicialmente, todos os Ases devem ser considerados como 1.
2. Devem ser somados os valores das demais cartas.
3. Para cada Ás, seu valor pode ser alterado de 1 para 11, acrescentando 10 pontos, desde que isso não faça a mão ultrapassar 21.
4. A pontuação final deve ser a maior pontuação possível sem ultrapassar 21.
5. Caso todas as possibilidades resultem em uma pontuação superior a 21, a mão deve ser considerada `BUST`.

Exemplos:

```text
A + 7

= 11 + 7
= 18
```

```text
A + 7 + 9

= 1 + 7 + 9
= 17
```

```text
A + A + 9

= 11 + 1 + 9
= 21
```

```text
A + 9 + 5

= 1 + 9 + 5
= 15
```

```text
K + 8 + 7

= 10 + 8 + 7
= 25

= BUST
```

A implementação deve distinguir pelo menos os seguintes estados de pontuação:

```text
HARD
SOFT
BUST
```

Uma mão é considerada `SOFT` quando possui um Ás contabilizado atualmente como 11.

Exemplo:

```text
A + 6 = soft 17
```

Uma mão é considerada `HARD` quando sua pontuação não depende de um Ás contado como 11.

---

# 5. Início de uma rodada

Uma rodada de Blackjack deve seguir esta sequência:

```text
ROUND_START
    ↓
BETTING
    ↓
INITIAL_DEAL
    ↓
BLACKJACK_CHECK
    ↓
PLAYER_TURNS
    ↓
DEALER_TURN
    ↓
SETTLEMENT
    ↓
ROUND_END
```

A implementação pode utilizar estados equivalentes fornecidos pelo framework, mas deve preservar semanticamente essa ordem.

---

# 6. Apostas

Antes da distribuição das cartas, cada jogador deve realizar uma aposta.

A aposta deve:

- ser maior que zero;
- não exceder o saldo disponível do jogador;
- ser debitada do saldo quando confirmada.

Caso o jogador não possua saldo suficiente, ele não poderá participar da rodada.

Uma aposta inválida não deve ser aceita.

O sistema não deve iniciar a distribuição das cartas enquanto as apostas dos jogadores elegíveis não tiverem sido confirmadas.

---

# 7. Distribuição inicial

Após todas as apostas serem confirmadas, as cartas devem ser distribuídas na seguinte ordem:

1. cada jogador recebe uma carta;
2. o dealer recebe uma carta aberta;
3. cada jogador recebe uma segunda carta;
4. o dealer recebe uma segunda carta fechada.

O estado final da distribuição deve ser equivalente a:

```text
PLAYER:
[card 1] [card 2]

DEALER:
[visible card] [hidden card]
```

A carta fechada do dealer deve permanecer oculta durante os turnos dos jogadores.

O jogador deve poder visualizar suas próprias cartas e sua pontuação.

A carta fechada do dealer só poderá ser revelada quando todos os turnos dos jogadores tiverem sido encerrados ou quando uma regra de Blackjack determinar que ela deve ser revelada antecipadamente para verificar um possível Blackjack.

---

# 8. Blackjack natural

Um Blackjack natural ocorre quando um jogador recebe **exatamente duas cartas** formando 21.

As combinações possíveis são:

```text
A + 10
A + J
A + Q
A + K
```

Uma mão que atingir 21 com três ou mais cartas **não é considerada Blackjack natural**.

Exemplo:

```text
7 + 7 + 7 = 21
```

Resultado:

```text
21 normal
```

e não:

```text
BLACKJACK
```

O Blackjack natural só pode existir na mão original do jogador, antes de qualquer `HIT`, `DOUBLE` ou `SPLIT`.

---

# 9. Verificação de Blackjack

Após a distribuição inicial, o sistema deve verificar:

1. se algum jogador possui Blackjack;
2. se o dealer pode possuir Blackjack.

Caso a carta aberta do dealer seja um Ás ou uma carta de valor 10, a segunda carta do dealer deve ser verificada para determinar se existe Blackjack.

---

## 9.1 Dealer possui Blackjack

Se o dealer possuir Blackjack:

- jogador com Blackjack → `PUSH`;
- jogador sem Blackjack → `LOSS`.

Nenhuma ação adicional deve ser permitida aos jogadores.

---

## 9.2 Dealer não possui Blackjack

Se o dealer não possuir Blackjack:

- jogadores com Blackjack devem receber o pagamento especial;
- jogadores sem Blackjack continuam normalmente para seus turnos.

---

## 9.3 Jogador possui Blackjack

Se um jogador possuir Blackjack e o dealer não possuir Blackjack, o jogador vence automaticamente.

O pagamento padrão do Blackjack deve ser **3:2**.

Exemplo:

```text
Aposta = 100

BLACKJACK

Lucro = 150

Retorno total = 250
```

O lucro e o retorno total não devem ser confundidos.

---

# 10. Turno do jogador

Cada mão ativa do jogador deve possuir um conjunto de ações legais.

As ações principais do Blackjack são:

```text
HIT
STAND
DOUBLE
SPLIT
```

Uma ação só pode ser executada quando for legal para o estado atual da mão.

O sistema deve rejeitar qualquer ação que não seja permitida pelas regras.

Uma mão que tenha atingido um estado terminal não pode executar novas ações.

---

# 11. HIT

`HIT` significa solicitar uma carta adicional.

Quando o jogador executa `HIT`:

1. uma carta deve ser retirada do baralho;
2. a carta deve ser adicionada à mão;
3. a pontuação deve ser recalculada.

### Se a mão ficar abaixo de 21

O jogador pode continuar realizando ações.

### Se a mão atingir 21

A mão deve ser encerrada automaticamente.

Não deve ser permitido um novo `HIT`.

### Se a mão ultrapassar 21

A mão deve entrar no estado:

```text
BUST
```

O turno dessa mão deve terminar imediatamente.

Uma mão em `BUST` sempre perde contra o dealer.

---

# 12. STAND

`STAND` significa que o jogador decidiu não receber mais cartas.

A mão deve passar para o estado:

```text
STOOD
```

O turno dessa mão termina imediatamente.

Nenhuma nova ação pode ser executada nessa mão.

---

# 13. DOUBLE DOWN

`DOUBLE` permite que o jogador dobre sua aposta.

Ao executar `DOUBLE`:

1. a aposta original deve ser duplicada;
2. o jogador deve possuir saldo suficiente para pagar o valor adicional;
3. uma única carta deve ser adicionada à mão;
4. após receber a carta, a mão deve ser encerrada automaticamente.

Exemplo:

```text
Aposta = 100

DOUBLE

Aposta = 200

Recebe exatamente uma carta

STAND automático
```

O `DOUBLE` só pode ser realizado:

- na mão original;
- antes de qualquer `HIT`;
- enquanto a mão possuir exatamente as duas cartas iniciais.

Caso a carta recebida faça a mão ultrapassar 21, a mão será considerada `BUST` e perderá normalmente.

---

# 14. SPLIT

`SPLIT` permite dividir uma mão inicial em duas mãos.

O jogador pode realizar `SPLIT` quando suas duas cartas possuírem o mesmo valor de Blackjack.

Exemplos válidos:

```text
8 + 8
```

```text
K + Q
```

```text
10 + J
```

```text
A + A
```

A comparação para permitir o `SPLIT` deve utilizar o valor de Blackjack das cartas.

Assim:

```text
K = 10
Q = 10
J = 10
10 = 10
```

Portanto, cartas de valor 10 podem ser divididas entre si.

Após o `SPLIT`, as cartas devem formar duas mãos independentes.

Exemplo:

```text
Antes:

[8, 8]
Aposta = 100
```

Após o `SPLIT`:

```text
Mão 1:

[8, X]
Aposta = 100


Mão 2:

[8, Y]
Aposta = 100
```

A segunda mão exige uma nova aposta de valor igual à aposta original.

O jogador deve possuir saldo suficiente para realizar essa nova aposta.

---

# 15. Regras do SPLIT

O `SPLIT` deve obedecer às seguintes regras:

1. somente mãos com exatamente duas cartas podem ser divididas;
2. as duas cartas devem possuir o mesmo valor de Blackjack;
3. o jogador deve possuir saldo suficiente para realizar a segunda aposta;
4. cada nova mão deve possuir sua própria aposta;
5. cada nova mão deve ser jogada independentemente;
6. o jogador deve finalizar uma mão antes de iniciar a próxima;
7. uma mão criada pelo `SPLIT` não deve ser considerada Blackjack natural;
8. o jogador não deve possuir novas ações especiais além das permitidas para a mão resultante.

Nesta implementação, o `SPLIT` será permitido **uma única vez por mão**, sem criação de novos `RESPLIT`.

---

# 16. SPLIT de Ases

O caso de divisão de Ases deve possuir tratamento específico.

Quando o jogador possuir:

```text
A + A
```

ele poderá executar:

```text
SPLIT
```

Depois da divisão:

1. cada Ás deve formar uma nova mão;
2. cada mão deve receber exatamente uma carta adicional;
3. após receber essa carta, a mão deve ser encerrada;
4. não será permitido `HIT` adicional nessas mãos.

Exemplo:

```text
[A, A]

SPLIT

[A, K] → 21
[A, 7] → 18
```

A mão:

```text
[A, K]
```

não deve ser considerada Blackjack natural.

Ela representa apenas uma mão com pontuação 21 resultante de `SPLIT`.

---

# 17. Turnos após SPLIT

Após o `SPLIT`, cada mão deve ser jogada separadamente.

Exemplo:

```text
Mão original:

8 + 8

        ↓

     SPLIT

        ↓

Mão A:
8 + 5

        ↓

STAND

        ↓

Mão B:
8 + 10

        ↓

STAND
```

O jogador deve concluir completamente a primeira mão antes de iniciar a segunda.

O dealer só poderá iniciar seu turno depois que **todas as mãos ativas de todos os jogadores** tiverem terminado.

---

# 18. Dealer

Depois que todos os jogadores encerrarem suas mãos:

1. o dealer revela sua carta fechada;
2. sua pontuação é calculada;
3. o dealer executa sua estratégia automaticamente.

A estratégia do dealer deve ser:

```text
Pontuação < 17 → HIT

Pontuação >= 17 → STAND
```

Exemplos:

```text
Dealer = 14
→ HIT
```

```text
Dealer = 16
→ HIT
```

```text
Dealer = 17
→ STAND
```

```text
Dealer = 18
→ STAND
```

```text
Dealer = 19
→ STAND
```

```text
Dealer = 20
→ STAND
```

```text
Dealer = 21
→ STAND
```

Para esta implementação, o dealer deverá:

```text
Soft 17 → STAND
```

Exemplo:

```text
A + 6 = soft 17

→ STAND
```

O dealer não poderá realizar `DOUBLE`, `SPLIT` ou qualquer outra ação de jogador.

---

# 19. Dealer em BUST

Se o dealer ultrapassar 21:

```text
Dealer > 21
→ BUST
```

Todas as mãos dos jogadores que não estejam em `BUST` devem vencer.

Exemplo:

```text
Player = 18
Dealer = 24

Dealer → BUST

Player → WIN
```

Uma mão do jogador que já esteja em `BUST` continua perdendo.

---

# 20. Comparação das mãos

Quando o dealer terminar seu turno, cada mão do jogador deve ser resolvida individualmente.

## 20.1 Jogador em BUST

```text
Player > 21
→ LOSS
```

A mão perde independentemente da pontuação do dealer.

---

## 20.2 Dealer em BUST

Se o dealer estiver em `BUST`:

```text
Player <= 21
→ WIN
```

---

## 20.3 Ambos possuem pontuação válida

Quando jogador e dealer estiverem com pontuação igual ou inferior a 21, as pontuações devem ser comparadas.

```text
Player > Dealer
→ WIN
```

```text
Player < Dealer
→ LOSS
```

```text
Player == Dealer
→ PUSH
```

Exemplo:

```text
Player = 19
Dealer = 17

→ WIN
```

```text
Player = 17
Dealer = 19

→ LOSS
```

```text
Player = 18
Dealer = 18

→ PUSH
```

---

# 21. PUSH

`PUSH` representa um empate entre jogador e dealer.

Em caso de `PUSH`, a aposta deve ser devolvida integralmente.

Exemplo:

```text
Aposta = 100

Resultado = PUSH

Lucro = 0

Retorno = 100
```

O jogador não deve ganhar nem perder dinheiro no `PUSH`.

---

# 22. Pagamentos

A resolução do resultado da mão deve ser separada do cálculo financeiro.

Os resultados possíveis são:

```text
BLACKJACK
WIN
PUSH
LOSS
BUST
```

Os pagamentos padrão são:

| Resultado      | Pagamento |
| -------------- | --------: |
| Blackjack      |       3:2 |
| Vitória normal |       1:1 |
| Push           |       0:1 |
| Derrota        |      -1:1 |

Para uma aposta de 100:

```text
BLACKJACK
Lucro = +150
Retorno = 250
```

```text
WIN
Lucro = +100
Retorno = 200
```

```text
PUSH
Lucro = 0
Retorno = 100
```

```text
LOSS
Lucro = -100
Retorno = 0
```

O saldo final do jogador deve refletir corretamente esses valores.

---

# 23. Estado da mão

Cada mão deve possuir um estado explícito.

Uma enumeração conceitual pode ser:

```text
ACTIVE
STOOD
BUST
BLACKJACK
WIN
LOSS
PUSH
```

O framework existente deve ser utilizado sempre que possuir uma abstração equivalente.

Uma mão em estado terminal não pode receber novas cartas nem executar novas ações.

Os estados terminais são:

```text
BUST
STOOD
BLACKJACK
WIN
LOSS
PUSH
```

Uma mão `ACTIVE` é a única que pode continuar recebendo ações do jogador.

---

# 24. Estado da partida

A rodada deve possuir estados equivalentes a:

```text
WAITING_FOR_BETS
DEALING
PLAYER_TURN
DEALER_TURN
SETTLEMENT
ROUND_COMPLETE
```

As ações devem ser válidas apenas no estado correspondente.

Por exemplo:

```text
HIT
```

não pode ser executado durante:

```text
WAITING_FOR_BETS
DEALING
DEALER_TURN
SETTLEMENT
ROUND_COMPLETE
```

Da mesma forma, `PlaceBetAction` não pode ser executada durante o turno do dealer.

---

# 25. Ações legais

O mecanismo de regras deve determinar as ações permitidas para cada mão.

Conceitualmente:

```text
getLegalActions(player, hand)
```

pode retornar:

```text
[HIT, STAND]
```

ou:

```text
[HIT, STAND, DOUBLE]
```

ou:

```text
[HIT, STAND, DOUBLE, SPLIT]
```

Exemplo:

```text
Mão inicial:

8 + 8

Saldo suficiente

→ HIT
→ STAND
→ DOUBLE
→ SPLIT
```

Depois de um `HIT`:

```text
8 + 8 + 3

→ HIT
→ STAND
```

`DOUBLE` e `SPLIT` não devem mais estar disponíveis.

Após `STAND`:

```text
STOOD

→ nenhuma ação
```

Após `BUST`:

```text
BUST

→ nenhuma ação
```

Após atingir 21:

```text
21

→ nenhuma ação
```

---

# 26. Ordem completa de uma rodada

A implementação deve seguir semanticamente este fluxo:

```text
1. Criar rodada
2. Validar jogadores elegíveis
3. Receber apostas
4. Validar apostas
5. Debitar apostas
6. Preparar e embaralhar o baralho
7. Distribuir duas cartas para cada jogador
8. Distribuir duas cartas para o dealer
9. Manter uma carta do dealer oculta
10. Verificar Blackjack
11. Resolver imediatamente os casos de Blackjack do dealer
12. Resolver Blackjack dos jogadores quando aplicável
13. Executar o turno de cada jogador
14. Processar HIT
15. Processar STAND
16. Processar DOUBLE
17. Processar SPLIT
18. Encerrar mãos em BUST
19. Encerrar automaticamente mãos que atingirem 21
20. Encerrar o turno dos jogadores
21. Revelar a carta oculta do dealer
22. Executar a estratégia automática do dealer
23. Verificar BUST do dealer
24. Comparar cada mão restante contra o dealer
25. Determinar WIN, LOSS, PUSH ou BLACKJACK
26. Calcular os pagamentos
27. Atualizar os saldos
28. Emitir os eventos relevantes
29. Encerrar a rodada
```

---

# 27. Exemplo completo

Considere:

```text
Aposta do jogador: 100
```

Jogador:

```text
10 + 6 = 16
```

Dealer:

```text
9 + [oculta]
```

O jogador executa:

```text
HIT
```

Recebe:

```text
4
```

Agora:

```text
10 + 6 + 4 = 20
```

O jogador executa:

```text
STAND
```

O dealer revela sua carta:

```text
9 + 7 = 16
```

Como:

```text
16 < 17
```

o dealer executa:

```text
HIT
```

Recebe:

```text
8
```

Agora:

```text
9 + 7 + 8 = 24
```

O dealer fica:

```text
BUST
```

Resultado:

```text
Player = 20
Dealer = BUST

→ WIN
```

Com uma aposta de 100:

```text
Lucro = +100

Retorno = 200
```

---

# 28. Exemplo de SPLIT

O jogador realiza uma aposta de:

```text
100
```

Recebe:

```text
8 + 8
```

Executa:

```text
SPLIT
```

Resultado:

```text
Mão 1:
8 + 3 = 11

Mão 2:
8 + K = 18
```

As apostas passam a ser:

```text
Mão 1 = 100
Mão 2 = 100
```

As mãos são independentes.

Por exemplo:

```text
Mão 1 → LOSS
Mão 2 → WIN
```

Resultado financeiro:

```text
Mão 1:
-100

Mão 2:
+100

Resultado líquido:
0
```

---

# 29. Exemplo de Blackjack

O jogador recebe:

```text
A + K
```

A mão possui:

```text
BLACKJACK
```

O dealer possui:

```text
10 + 7
```

Resultado:

```text
Player → BLACKJACK
Dealer → 17
```

O jogador vence com pagamento de 3:2.

Com uma aposta de 100:

```text
Lucro = +150

Retorno = 250
```

---

# 30. Exemplo de empate

Jogador:

```text
10 + 8 = 18
```

Dealer:

```text
K + 8 = 18
```

Resultado:

```text
PUSH
```

A aposta de 100 é devolvida integralmente:

```text
Lucro = 0

Retorno = 100
```

---

# 31. Regras padrão do Blackjack

Nesta implementação, as regras fundamentais do jogo são fixas e devem ser respeitadas.

As seguintes regras devem ser utilizadas:

```text
Número de baralhos:
1

Blackjack:
3:2

Dealer:
STAND em 17

Dealer soft 17:
STAND

DOUBLE:
Permitido apenas na mão inicial

SPLIT:
Permitido para cartas de mesmo valor de Blackjack

RESPLIT:
Não permitido

SPLIT de Ases:
Permitido

HIT após SPLIT de Ases:
Não permitido

DOUBLE após SPLIT:
Não permitido

Número de SPLIT:
No máximo uma divisão por mão
```

Essas regras devem ser tratadas como as regras padrão desta implementação.

Não devem existir múltiplas configurações de comportamento que alterem as regras principais do jogo, salvo quando isso for estritamente necessário para atender alguma necessidade arquitetural do framework.

---

# 32. Separação entre regras e infraestrutura

O Blackjack não deve ser implementado por meio de alterações diretas no `framework-core`.

A implementação deve utilizar as abstrações existentes no framework.

## 32.1 AbstractGameRules

`AbstractGameRules` deve ser responsável, conforme a arquitetura do framework, por definir ou controlar:

- preparação do baralho;
- distribuição das cartas;
- ações legais;
- transições de estado;
- condições de término;
- resolução dos resultados.

---

## 32.2 GameAction

As ações específicas do Blackjack devem ser representadas por ações próprias quando apropriado.

Exemplos:

```text
PlaceBetAction
HitAction
StandAction
DoubleAction
SplitAction
```

Os nomes podem ser adaptados às convenções já utilizadas pelo framework.

---

## 32.3 MatchBuilder

`MatchBuilder` deve ser utilizado para montar uma partida configurada para o Blackjack.

---

## 32.4 CardFactory

`CardFactory` deve ser utilizada para criar as cartas do baralho sempre que o framework disponibilizar essa funcionalidade.

---

## 32.5 DecisionStrategy

`DecisionStrategy` pode ser utilizada para:

- jogadores controlados por inteligência artificial;
- estratégia automática do dealer.

A estratégia do dealer não pode tomar decisões arbitrárias.

Ela deve obrigatoriamente obedecer à regra:

```text
pontuação < 17
→ HIT

pontuação >= 17
→ STAND
```

---

## 32.6 GameEventListener

`GameEventListener` pode ser utilizado para eventos como:

```text
BetPlaced
CardDealt
HandSplit
PlayerBust
Blackjack
DealerReveal
DealerBust
HandResolved
RoundCompleted
```

A implementação deve utilizar o mecanismo de eventos existente no framework, evitando a criação de um sistema paralelo.

---

# 33. Requisitos de implementação

A implementação deve preservar as seguintes invariantes:

1. Uma carta retirada do baralho não pode aparecer simultaneamente em outra mão.
2. Uma carta descartada não pode ser distribuída novamente até que seja reinserida no baralho conforme as regras do sistema.
3. Uma mão em `BUST` não pode receber novas cartas.
4. Uma mão em estado terminal não pode executar novas ações.
5. O dealer não pode agir antes de todos os jogadores terminarem.
6. O dealer deve respeitar sua estratégia obrigatória.
7. Blackjack natural somente existe na mão inicial de exatamente duas cartas.
8. Uma mão que atingir 21 após `HIT` não é Blackjack.
9. Uma mão resultante de `SPLIT` não é Blackjack natural.
10. Cada mão resultante de `SPLIT` possui sua própria aposta.
11. Um `PUSH` devolve integralmente a aposta.
12. `BUST` sempre resulta em derrota.
13. Se o dealer estiver em `BUST`, todas as mãos dos jogadores que não estiverem em `BUST` vencem.
14. A carta oculta do dealer não pode ser exposta durante o turno dos jogadores, exceto na verificação necessária de Blackjack.
15. Nenhuma ação ilegal pode ser aceita.
16. A pontuação deve tratar corretamente um ou vários Ases.
17. O cálculo da pontuação não deve depender de efeitos colaterais.
18. O saldo do jogador deve ser atualizado corretamente após cada resolução.
19. O `DOUBLE` deve sempre resultar em exatamente uma carta adicional e encerramento da mão.
20. O `SPLIT` deve gerar duas mãos independentes.
21. O `SPLIT` de Ases deve resultar em exatamente uma carta adicional para cada nova mão.
22. As mãos criadas por `SPLIT` não podem ser consideradas Blackjack natural.
23. O dealer deve parar em qualquer 17.
24. Soft 17 do dealer deve resultar em `STAND`.
25. A lógica do Blackjack deve permanecer separada da infraestrutura do framework.

---

# 34. Casos de teste obrigatórios

Antes de considerar a implementação concluída, devem ser validados pelo menos os seguintes casos.

## 34.1 Pontuação

```text
A + 9 = 20

A + 9 + 5 = 15

A + A + 9 = 21

A + A + 9 + 9 = 20

K + Q + 2 = 22 → BUST
```

---

## 34.2 Blackjack

```text
A + K → BLACKJACK

A + Q → BLACKJACK

A + 10 → BLACKJACK

7 + 7 + 7 → 21, mas não BLACKJACK
```

---

## 34.3 Dealer

```text
Dealer 16 → HIT

Dealer 17 → STAND

Dealer 18 → STAND

Dealer 19 → STAND

Dealer soft 17 → STAND
```

---

## 34.4 Resultado

```text
Player 20 / Dealer 18 → WIN

Player 18 / Dealer 20 → LOSS

Player 18 / Dealer 18 → PUSH

Player BUST / Dealer qualquer → LOSS

Player 18 / Dealer BUST → WIN
```

---

## 34.5 Blackjack do dealer

```text
Player BLACKJACK / Dealer BLACKJACK
→ PUSH
```

```text
Player 20 / Dealer BLACKJACK
→ LOSS
```

```text
Player BLACKJACK / Dealer 19
→ BLACKJACK
```

---

## 34.6 Double

```text
Aposta = 100

DOUBLE

→ Aposta = 200

→ Recebe exatamente uma carta

→ Mão encerrada
```

---

## 34.7 Split

```text
8 + 8

→ SPLIT

→ Duas mãos

→ Duas apostas independentes
```

---

## 34.8 Split de Ases

```text
A + A

→ SPLIT

→ Duas mãos

→ Cada mão recebe uma carta

→ Cada mão é encerrada
```

---

## 34.9 Ações inválidas

O sistema deve rejeitar:

```text
HIT após BUST
```

```text
HIT após STAND
```

```text
DOUBLE após HIT
```

```text
SPLIT após HIT
```

```text
DOUBLE sem saldo suficiente
```

```text
SPLIT sem saldo suficiente
```

```text
Ações de jogador durante o turno do dealer
```

---

# 35. Critério de sucesso

A implementação será considerada correta somente quando o jogo conseguir representar uma rodada completa de Blackjack sem que seja necessário criar lógica especial fora do sistema de regras do framework.

O fluxo esperado é:

```text
Bet
 ↓
Deal
 ↓
Detect Blackjack
 ↓
Player Actions
 ├── Hit
 ├── Stand
 ├── Double
 └── Split
 ↓
Dealer Actions
 ↓
Compare Hands
 ↓
Calculate Payout
 ↓
Update Balance
 ↓
Emit Events
 ↓
Round Complete
```

A implementação deve garantir:

- aplicação correta das regras padrão do Blackjack;
- cálculo correto da pontuação;
- tratamento correto do Ás;
- identificação correta de Blackjack natural;
- comportamento correto do dealer;
- validação das ações;
- funcionamento correto de `HIT`;
- funcionamento correto de `STAND`;
- funcionamento correto de `DOUBLE`;
- funcionamento correto de `SPLIT`;
- tratamento específico de `SPLIT` de Ases;
- resolução correta de `WIN`;
- resolução correta de `LOSS`;
- resolução correta de `PUSH`;
- cálculo correto dos pagamentos;
- atualização correta do saldo;
- utilização adequada das abstrações do framework.

A prioridade da implementação deve ser:

1. **correção das regras do Blackjack**;
2. **determinismo das transições de estado**;
3. **validação das ações legais**;
4. **correção do cálculo de pontuação**;
5. **correção dos pagamentos**;
6. **separação entre domínio do Blackjack e infraestrutura do framework**.

Não devem ser introduzidas novas abstrações no `framework-core` sem necessidade.

Quando uma capacidade necessária já existir no framework, ela deve ser reutilizada.

Quando uma capacidade não existir, a funcionalidade deve ser implementada no módulo específico do Blackjack, seguindo os padrões arquiteturais já existentes.
