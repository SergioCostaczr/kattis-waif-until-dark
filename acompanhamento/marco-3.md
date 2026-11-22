# Marco 3 — Rastreamento manual (`algs4-java`)

**Problema:** [Kattis Waif Until Dark](https://open.kattis.com/problems/waif) (Problema J* — Fluxo Máximo).  
Continuação dos [Marco 1](marco-1.md) e [Marco 2](marco-2.md).

## Estruturas de dados e estados iniciais (`algs4`)

Na biblioteca `algs4-java` (a única do repositório com classes de fluxo máximo), utilizamos `FlowNetwork`, `FlowEdge` e `FordFulkerson`.  
Para a instância pequena (`V = 12`, `E = 15`), os índices são: `0 = S`, `1..3 = C1..C3`, `4..8 = B1..B5`, `9..10 = Cat1..Cat2`, `11 = T`.

- **`FlowNetwork G`:** mantém `V = 12`, `E = 15` e o vetor `Bag<FlowEdge>[] adj`. Ao chamar `addEdge(e)`, a mesma referência `e` é inserida tanto em `adj[e.from()]` quanto em `adj[e.to()]`.
- **`FlowEdge`:** cada uma das 15 arestas inicia com `flow = 0.0` e `capacity = 1.0`.
- **`FordFulkerson`:**
  - `value = 0.0` (fluxo acumulado inicial via `excess(G, t)`).
  - `marked = new boolean[12]` (reiniciado com `false` em cada chamada de `hasAugmentingPath`).
  - `edgeTo = new FlowEdge[12]` (reiniciado com `null` em cada chamada de `hasAugmentingPath`).
  - `Queue<Integer> queue` (fila FIFO usada pela BFS).

## Rastreamento das operações e atualização das estruturas

| Iteração (`hasAugmentingPath`) | Caminho aumentante encontrado (`edgeTo`) | Gargalo (`bottle`) | Arestas atualizadas (`flow: 0.0 -> 1.0`) | `value` acumulado |
| --- | --- | ---: | --- | ---: |
| **1 (BFS 1)** | `0(S) -> 3(C3) -> 8(B5) -> 11(T)` | `1.0` | `(0->3)`, `(3->8)`, `(8->11)` | `1.0` |
| **2 (BFS 2)** | `0(S) -> 1(C1) -> 4(B1) -> 9(Cat1) -> 11(T)` | `1.0` | `(0->1)`, `(1->4)`, `(4->9)`, `(9->11)` | `2.0` |
| **3 (BFS 3)** | `0(S) -> 2(C2) -> 6(B3) -> 10(Cat2) -> 11(T)` | `1.0` | `(0->2)`, `(2->6)`, `(6->10)`, `(10->11)` | `3.0` |
| **4 (BFS 4)** | Nenhum (`0->1`, `0->2`, `0->3` saturadas) | — | Nenhuma (`marked[11] == false`) | `3.0` (fim) |

**Detalhamento das atualizações na BFS:**
- Na **Iteração 2**, `0->3` já possui `residualCapacityTo(3) = 1.0 - 1.0 = 0.0`, então `3` não é enfileirado.
- Na **Iteração 3**, `9->11` está saturada (`0.0`); `Cat1` chega a observar a aresta reversa `4->9` (`residualCapacityTo(4) = flow = 1.0`), mas enquanto isso `10(Cat2)` alcança `11(T)` via `10->11` e encerra a BFS.
- Na **Iteração 4**, todas as arestas saindo de `0 (S)` têm capacidade residual `0.0`, a fila esvazia e `hasAugmentingPath` retorna `false`.

## Justificativa das decisões e resultado

- A BFS escolhe caminhos aumentantes com menor número de arestas (Edmonds-Karp), evitando laços e garantindo convergência polinomial.
- Quando `Cat1` atinge o limite `1` na iteração 2, o fluxo por `B2 -> Cat1 -> T` fica bloqueado na iteração 3, direcionando `C2` para `B3 -> Cat2 -> T`.
- Ao final, apenas `{S}` é alcançável a partir da fonte na rede residual, formando o corte mínimo $(\{S\}, V \setminus \{S\})$ de capacidade `3`, o que prova que `value = 3` é ótimo.

## Explicação de uma etapa no código `algs4`

Etapa analisada: **busca de caminho aumentante e atualização residual** em `FordFulkerson.java`:

1. **`hasAugmentingPath(FlowNetwork G, int s, int t)`:**
   - Reinicia `edgeTo[]` e `marked[]`, enfileira `s` com `marked[s] = true` e executa a BFS enquanto `!queue.isEmpty() && !marked[t]`.
   - Para cada aresta `e` em `G.adj(v)` com outro extremo `w = e.other(v)`, verifica `e.residualCapacityTo(w) > 0`:
     - Se `w == e.to()` (sentido direto), retorna `capacity - flow`.
     - Se `w == e.from()` (sentido reverso), retorna `flow`.
2. **Cálculo do gargalo e aumento do fluxo (construtor de `FordFulkerson`):**
   - Caminha de `t` até `s` por `edgeTo[v].other(v)` para achar o menor resíduo `bottle`.
   - Caminha novamente de `t` até `s` chamando `edgeTo[v].addResidualFlowTo(v, bottle)` (soma `bottle` ao `flow` em arestas diretas; subtrai `bottle` em arestas reversas) e soma `bottle` a `value`.
