# Marco 4 — Adaptação e integração

**Problema:** [Kattis Waif Until Dark](https://open.kattis.com/problems/waif) (Problema J* — Fluxo Máximo).  
**Implementação de referência:** [`carubbi/RPG/algs4-java/algs4`](https://github.com/carubbi/RPG/tree/main/algs4-java/algs4).  
Continuação dos [Marco 1](marco-1.md), [Marco 2](marco-2.md) e [Marco 3](marco-3.md).

## Integração e adaptação (`algs4-java`)

A solução em [`src/Main.java`](../src/Main.java) integra diretamente `FlowNetwork`, `FlowEdge` e `FordFulkerson` da biblioteca `algs4-java` do repositório da disciplina, **sem modificar nenhuma classe de `src/algs4/`**:

- `FlowNetwork` constrói o grafo direcionado (`V = n + m + p + 2`) e mantém implicitamente o **grafo residual** ao inserir cada `FlowEdge` em `adj[from]` e `adj[to]`.
- `FlowEdge` controla capacidades residuais direta (`capacity - flow`) e reversa (`flow`), permitindo desemparelhamento via `addResidualFlowTo`.
- `FordFulkerson` executa Edmonds-Karp (BFS) entre `source = 0` e `sink = n + m + p + 1` até saturar o corte mínimo.

## Justificativa das alterações realizadas

Toda adaptação ao problema foi isolada em [`src/Main.java`](../src/Main.java):

1. **Leitura rápida (`FastScanner`):** usa `BufferedReader` + `StringTokenizer` no lugar de `StdIn` para garantir desempenho de I/O no Kattis e saída limpa (apenas o inteiro do fluxo máximo).
2. **Mapeamento de vértices:** `0` (`S`), `1..n` (crianças), `n+1..n+m` (brinquedos), `n+m+1..n+m+p` (categorias) e `n+m+p+1` (`T`).
3. **Casos de borda da modelagem:** categorias com limite `r = 0` não recebem aresta para `T`; brinquedos fora de categorias (`!hasCategory[toy]`) recebem aresta direta `toy -> T` de capacidade `1.0`.
4. **Saída inteira:** `Math.round(maxFlow.value())` converte o retorno `double` de `algs4` para inteiro sem risco de erro de ponto flutuante.

## Dependências diretas mantidas

Todas as classes de referência copiadas de [`carubbi/RPG/algs4-java/algs4`](https://github.com/carubbi/RPG/tree/main/algs4-java/algs4) permanecem intactas em `src/algs4/`:

- **Núcleo de fluxo máximo:** `FordFulkerson.java`, `FlowNetwork.java`, `FlowEdge.java`.
- **Estruturas de dados usadas pelo núcleo:** `Bag.java` (listas de adjacência LIFO) e `Queue.java` (fila FIFO da BFS).
- **Utilitários referenciados pelas classes `algs4`:** `In.java`, `StdIn.java`, `StdOut.java`, `StdRandom.java`.

## Execução reproduzível e verificação do grafo residual

A partir da raiz do repositório (JDK 11+):

```bash
javac -d out src/algs4/*.java src/Main.java
java -cp out Main < dados/exemplo-1-desemparelhamento-brinquedo.in   # saída: 3
java -cp out Main < dados/exemplo-2-desemparelhamento-categoria.in   # saída: 2
```

| Cenário | Entrada | Saída | Arestas reversas (desemparelhamento) | Guia visual |
| --- | --- | ---: | --- | --- |
| **1 — Brinquedo (`3 5 2`)** | [`exemplo-1-desemparelhamento-brinquedo.in`](../dados/exemplo-1-desemparelhamento-brinquedo.in) | `3` | `B2 → C2` (realoca `C2` para `B3`) | [`exemplo-3-criancas-5-brinquedos.md`](../dados/exemplo-3-criancas-5-brinquedos.md) |
| **2 — Categoria (`2 3 2`)** | [`exemplo-2-desemparelhamento-categoria.in`](../dados/exemplo-2-desemparelhamento-categoria.in) | `2` | `Cat1 → B1 → C2` (transfere cota de `Cat1`) | [`exemplo-desemparelhamento-categoria.md`](../dados/exemplo-desemparelhamento-categoria.md) |

- **Para que serve cada grafo:** [`grafo-exemplo.png`](../dados/grafo-exemplo.png) mostra a rede inicial $G$ (fluxo `0`); [`grafo-residual-desemparelhamento-brinquedo.png`](../dados/grafo-residual-desemparelhamento-brinquedo.png) mostra o grafo residual $G_f$ no desemparelhamento de brinquedo; [`grafo-residual-desemparelhamento-categoria.png`](../dados/grafo-residual-desemparelhamento-categoria.png) mostra $G_f$ no desemparelhamento de cota de categoria.
