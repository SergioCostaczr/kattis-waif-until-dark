# Marco 4 — Adaptação e integração

**Problema:** [Kattis Waif Until Dark](https://open.kattis.com/problems/waif) (Problema J* — Fluxo Máximo).  
**Implementação de referência:** [`carubbi/RPG/algs4-java/algs4`](https://github.com/carubbi/RPG/tree/main/algs4-java/algs4).  
Continuação dos [Marco 1](marco-1.md), [Marco 2](marco-2.md) e [Marco 3](marco-3.md).

---

## 1. Integração da implementação de referência (`algs4-java`)

A solução em [`src/Main.java`](../src/Main.java) integra diretamente as classes de fluxo máximo da biblioteca `algs4-java` obtidas do repositório oficial da disciplina ([`carubbi/RPG/algs4-java/algs4`](https://github.com/carubbi/RPG/tree/main/algs4-java/algs4)), **sem modificar nenhuma classe da biblioteca de base**:

- `algs4.FlowNetwork`: armazena a rede direcionada de `V = n + m + p + 2` vértices em listas de adjacência (`Bag<FlowEdge>[]`). Ao inserir uma aresta `e` com `addEdge(e)`, a mesma referência é adicionada em `adj[e.from()]` e em `adj[e.to()]`, permitindo construir o **grafo residual** dinamicamente sem duplicar objetos.
- `algs4.FlowEdge`: representa cada aresta capacitada com `residualCapacityTo(w)` (`capacity - flow` no sentido direto; `flow` no sentido reverso) e `addResidualFlowTo(w, delta)` (soma no sentido direto; subtrai no sentido reverso, efetuando o desemparelhamento).
- `algs4.FordFulkerson`: executa Edmonds-Karp (BFS em `hasAugmentingPath`) sobre a `FlowNetwork`, encontra o gargalo `bottle` e atualiza o fluxo residual até não haver caminho aumentante entre `source` (`0`) e `sink` (`n + m + p + 1`).

---

## 2. Justificativa das adaptações realizadas em `src/Main.java`

Nenhuma classe de `src/algs4/` foi alterada; toda adaptação específica do problema foi isolada em [`src/Main.java`](../src/Main.java):

1. **Leitura rápida (`FastScanner` com `BufferedReader` + `StringTokenizer`):** substitui `StdIn` para reduzir sobrecarga de I/O nos casos de teste maiores do juiz online Kattis, mantendo a saída exatamente no formato exigido (um único inteiro).
2. **Mapeamento determinístico de vértices (`0 .. n + m + p + 1`):**
   - `0` → Fonte (`S`)
   - `1 .. n` → Crianças (`C1 .. Cn`)
   - `n + 1 .. n + m` → Brinquedos (`B1 .. Bm`)
   - `n + m + 1 .. n + m + p` → Categorias (`Cat1 .. Catp`)
   - `n + m + p + 1` → Sorvedouro (`T`)
3. **Categorias com limite `r = 0`:** a aresta `catNode -> sink` só é adicionada quando `r > 0`, evitando arestas de capacidade zero na rede.
4. **Brinquedos fora de categorias (`boolean[] hasCategory`):** todo brinquedo que não pertence a nenhuma das `p` categorias recebe uma aresta direta `toyNode -> sink` de capacidade `1.0`.
5. **Conversão segura da saída (`Math.round(maxFlow.value())`):** como `FordFulkerson.value()` retorna `double` e todas as capacidades são inteiras, o arredondamento garante impressão limpa como inteiro.

---

## 3. Dependências diretas mantidas no repositório

Todas as classes copiadas de [`carubbi/RPG/algs4-java/algs4`](https://github.com/carubbi/RPG/tree/main/algs4-java/algs4) estão preservadas em `src/algs4/` de forma idêntica ao original:

| Arquivo em `src/algs4/` | Papel / Dependência |
| --- | --- |
| `FordFulkerson.java` | Algoritmo de fluxo máximo (Edmonds-Karp / BFS) |
| `FlowNetwork.java` | Estrutura da rede de fluxo e grafo residual implícito |
| `FlowEdge.java` | Aresta capacitada com cálculo de capacidade residual direta e reversa |
| `Bag.java` | Lista de adjacência (pilha LIFO) usada por `FlowNetwork` |
| `Queue.java` | Fila FIFO usada pela BFS de `FordFulkerson.hasAugmentingPath` |
| `In.java`, `StdIn.java`, `StdOut.java`, `StdRandom.java` | Dependências auxiliares referenciadas nos construtores/métodos `main` das classes `algs4` |

---

## 4. Guia dos grafos, construção do grafo residual e desemparelhamento

### Para que serve cada grafo do repositório

Para facilitar a apresentação e o entendimento visual, o repositório organiza **3 grafos complementares**:

| Grafo (imagem) | Tipo / Instância | Para que serve na explicação |
| --- | --- | --- |
| [`dados/grafo-exemplo.png`](../dados/grafo-exemplo.png) | **Rede de fluxo original ($G$)** (`3 5 2`, fluxo = `0`) | Mostrar a **modelagem inicial** em camadas (`S → Crianças → Brinquedos → Categorias → T`), as capacidades iniciais (`1`) e o atalho direto `B5 → T` para brinquedos sem categoria. |
| [`dados/grafo-residual-desemparelhamento-brinquedo.png`](../dados/grafo-residual-desemparelhamento-brinquedo.png) | **Grafo residual ($G_f$)** do Cenário 1 (`3 5 2`, após Iteração 2) | Mostrar o **desemparelhamento clássico de brinquedo**: `C1` precisa de `B2`, que está com `C2`; a BFS usa **1 aresta reversa** (`B2 → C2`) para devolver `B2` e realocar `C2` para `B3`. |
| [`dados/grafo-residual-desemparelhamento-categoria.png`](../dados/grafo-residual-desemparelhamento-categoria.png) | **Grafo residual ($G_f$)** do Cenário 2 (`2 3 2`, após Iteração 1) | Mostrar o **desemparelhamento de cota de categoria** (específico do *Waif Until Dark*): `B2` está livre, mas `Cat1` atingiu $r_1 = 1$; a BFS usa **2 arestas reversas seguidas** (`Cat1 → B1 → C2`) para transferir a cota de `Cat1` de `C2` para `C1`. |

### Como o grafo residual ($G_f$) é construído a partir da rede original ($G$)

Na implementação `algs4`, cada aresta `e = (u → v)` de capacidade $c$ e fluxo atual $f$ gera arestas utilizáveis no grafo residual segundo `FlowEdge.residualCapacityTo(w)`:

1. **Aresta livre ($f = 0, c = 1$):** permanece apenas a **seta direta** $u \to v$ com resíduo $c - f = 1$ (desenhada como linha sólida cinza ou vermelha).
2. **Aresta saturada ($f = c = 1$):** a seta direta **desaparece** (`residualCapacityTo(v) = 1 - 1 = 0`) e **surge a seta reversa** $v \to u$ com resíduo $f = 1$ (`residualCapacityTo(u) = 1`, desenhada tracejada em azul ou laranja).
3. **Aresta parcialmente cheia ($0 < f < c$, ex.: categoria com $r_j > 1$):** coexistem ambas no grafo residual — direta com resíduo $c - f$ e reversa com resíduo $f$.

Quando um caminho aumentante percorre uma **seta reversa** $v \to u$, `e.addResidualFlowTo(u, 1.0)` subtrai `1` do fluxo de $u \to v$, **desfazendo (desemparelhando)** aquela escolha anterior para permitir uma combinação global melhor.

---

### Cenário 1 — Desemparelhamento de brinquedo (`B2 → C2`)

Utilizando o exemplo oficial do Kattis (`3` crianças, `5` brinquedos, `2` categorias, `15` arestas) com a linha de `C2` escrita como `2 3 2` (mesmo conjunto `{B2, B3}` — arquivo [`dados/exemplo-1-desemparelhamento-brinquedo.in`](../dados/exemplo-1-desemparelhamento-brinquedo.in)):

- **Como o grafo residual abaixo foi montado (estado após a Iteração 2):**
  - Como `Bag` em `algs4` insere no início (LIFO), `adj[S]` visita `C3, C2, C1` e `adj[C2]` visita `B2` antes de `B3`.
  - **Iteração 1 (`+1`, fluxo = `1`):** `S → C3 → B5 → T` satura 3 arestas (`C3→S`, `B5→C3`, `T→B5` viram reversas).
  - **Iteração 2 (`+1`, fluxo = `2`):** `S → C2 → B2 → Cat1 → T` satura mais 4 arestas (`C2→S`, `B2→C2`, `Cat1→B2`, `T→Cat1` viram reversas).
  - Total no retrato abaixo: **7 arestas reversas** (6 azuis + 1 laranja) e **8 arestas diretas livres** (5 vermelhas usadas no Caminho 3 + 3 cinzas não usadas: `C1→B1`, `B1→Cat1`, `B4→Cat2`).
- **Iteração 3 (`+1`, fluxo = `3`) — o desemparelhamento:** `C1` só quer `{B1, B2}`, ambos em `Cat1` (já saturada). No grafo residual, a BFS encontra o caminho aumentante usando a **aresta reversa `B2 → C2`**:

$$S \to C_1 \to B_2 \xrightarrow{\text{REV}} C_2 \to B_3 \to Cat_2 \to T$$

  - `addResidualFlowTo(C2, 1.0)` subtrai `1.0` do fluxo de `C2 → B2`, **desemparelhando** `(C2, B2)`.
  - `C1` assume `B2`, `C2` é realocada para `B3` (via `Cat2`) e o fluxo sobe de `2` para `3`.
  - *Por que a BFS não vai por `C1 → B1 → Cat1 → [REV] B2 → [REV] C2`?* Porque Edmonds-Karp escolhe o caminho com **menor número de arestas**: `B2` é alcançado diretamente a partir de `C1` (distância 2) e já fica marcado antes de `Cat1` ser expandido.
- **Iteração 4:** todas as arestas saindo de `S` estão saturadas — **fluxo máximo = `3`**.

![Grafo Residual — Cenário 1: Desemparelhamento de Brinquedo](../dados/grafo-residual-desemparelhamento-brinquedo.png)

---

### Cenário 2 — Desemparelhamento de cota de categoria (`Cat1 → B1 → C2`)

Este caso usa uma **instância compacta dedicada** (`2` crianças, `3` brinquedos, `2` categorias, `10` arestas — distinta da instância `3 5 2` do `grafo-exemplo.png`) para isolar a restrição própria do *Waif Until Dark*: um brinquedo desejado (`B2`) está **livre**, mas sua categoria (`Cat1`) já atingiu o limite $r_1 = 1$. Arquivo [`dados/exemplo-2-desemparelhamento-categoria.in`](../dados/exemplo-2-desemparelhamento-categoria.in) (detalhado em [`dados/exemplo-desemparelhamento-categoria.md`](../dados/exemplo-desemparelhamento-categoria.md)):

- **Como o grafo residual abaixo foi montado (estado após a Iteração 1):**
  - **Iteração 1 (`+1`, fluxo = `1`):** `S → C2 → B1 → Cat1 → T` satura **4 arestas**, que somem no sentido direto e surgem **invertidas** (`C2→S`, `B1→C2`, `Cat1→B1`, `T→Cat1`).
  - As outras **6 arestas livres** permanecem diretas e todas compõem o Caminho 2 (em vermelho), por isso não há arestas cinzas nesta figura.
- **Iteração 2 (`+1`, fluxo = `2`) — o desemparelhamento de cota:** `C1` quer `B2` (livre), mas `Cat1 → T` tem capacidade residual `0`. No grafo residual, a BFS entra em `Cat1` e percorre **duas arestas reversas consecutivas** (`Cat1 → B1` e `B1 → C2`):

$$S \to C_1 \to B_2 \to Cat_1 \xrightarrow{\text{REV}} B_1 \xrightarrow{\text{REV}} C_2 \to B_3 \to Cat_2 \to T$$

  - O fluxo em `B1 → Cat1` e `C2 → B1` volta para `0` (**desemparelhando** `(C2, B1)`).
  - *Por que `Cat1 → T` continua com fluxo `1/1`?* Pela conservação de fluxo em `Cat1`: `+1` entra por `B2 → Cat1` e `-1` cancela `B1 → Cat1`. Na prática, a única vaga da cota $r_1 = 1$ é **transferida** de `(C2, B1)` para `(C1, B2)`, enquanto `C2` é realocada para `B3` (via `Cat2`), elevando o fluxo total de `1` para `2`.
- **Iteração 3:** sem caminhos aumentantes — **fluxo máximo = `2`**.

![Grafo Residual — Cenário 2: Desemparelhamento de Cota de Categoria](../dados/grafo-residual-desemparelhamento-categoria.png)

---

## 5. Execução reproduzível

A partir da raiz do repositório (com JDK 11+ instalado):

```bash
# 1. Compilar a biblioteca algs4 e a classe principal
javac -d out src/algs4/*.java src/Main.java

# 2. Executar Cenário 1 (desemparelhamento de brinquedo — saída esperada: 3)
java -cp out Main < dados/exemplo-1-desemparelhamento-brinquedo.in

# 3. Executar Cenário 2 (desemparelhamento de cota de categoria — saída esperada: 2)
java -cp out Main < dados/exemplo-2-desemparelhamento-categoria.in
```

| Caso de teste | Arquivo de entrada | Saída esperada | Arestas reversas usadas |
| --- | --- | ---: | --- |
| Cenário 1 (`3 5 2`) | `dados/exemplo-1-desemparelhamento-brinquedo.in` | `3` | `B2 → C2` |
| Cenário 2 (`2 3 2`) | `dados/exemplo-2-desemparelhamento-categoria.in` | `2` | `Cat1 → B1` e `B1 → C2` |
