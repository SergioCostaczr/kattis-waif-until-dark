# Marco 2 — Escolha do algoritmo

**Problema:** [Kattis Waif Until Dark](https://open.kattis.com/problems/waif) (Problema J* — Fluxo Máximo).  
Continuação do [Marco 1](marco-1.md).

## Justificativa do algoritmo (Ford-Fulkerson / Edmonds-Karp)

- Como todas as capacidades da rede são **inteiras**, pelo **Teorema da Integralidade**, o fluxo máximo é inteiro e cada unidade de fluxo de $S$ até $T$ corresponde exatamente à atribuição de 1 brinquedo a 1 criança.
- O algoritmo de **Ford-Fulkerson** com busca em largura (BFS) para encontrar caminhos aumentantes (**Edmonds-Karp**, implementado em `FordFulkerson.java` do `algs4`) garante:
  1. **Terminação e otimalidade** em tempo polinomial.
  2. **Reversão de escolhas subótimas** por meio das arestas reversas da rede residual (por exemplo, trocar o brinquedo escolhido por uma criança para liberar cota de uma categoria para outra criança).

## Representação da instância pequena

Utilizamos o exemplo oficial do Kattis (`n = 3`, `m = 5`, `p = 2`):

```text
3 5 2
2 1 2
2 2 3
1 5
2 1 2 1
2 3 4 1
```

- Crianças: $C_1 \to \{B_1, B_2\}$, $C_2 \to \{B_2, B_3\}$, $C_3 \to \{B_5\}$.
- Categorias: $Cat_1 = \{B_1, B_2\}$ (limite `1`), $Cat_2 = \{B_3, B_4\}$ (limite `1`).
- Brinquedo sem categoria: $B_5$.

Rede construída (`V = 12`, `E = 15`, todas as arestas com capacidade `1` neste exemplo):
- $S \to C_1(1)$, $S \to C_2(1)$, $S \to C_3(1)$
- $C_1 \to B_1(1)$, $C_1 \to B_2(1)$, $C_2 \to B_2(1)$, $C_2 \to B_3(1)$, $C_3 \to B_5(1)$
- $B_1 \to Cat_1(1)$, $B_2 \to Cat_1(1)$, $B_3 \to Cat_2(1)$, $B_4 \to Cat_2(1)$
- $Cat_1 \to T(1)$, $Cat_2 \to T(1)$, $B_5 \to T(1)$

## Validação de entrada e saída esperada

1. Caminho aumentante 1: $S \to C_1 \to B_1 \to Cat_1 \to T$ (fluxo `+1`; satura $Cat_1 \to T$).
2. Caminho aumentante 2: $S \to C_2 \to B_3 \to Cat_2 \to T$ (fluxo `+1`; $C_2$ não pode usar $B_2$ pois $Cat_1$ já atingiu o limite `1`, então usa $B_3$ via $Cat_2$).
3. Caminho aumentante 3: $S \to C_3 \to B_5 \to T$ (fluxo `+1`; $B_5$ vai direto para $T$).

Não há mais caminhos aumentantes de $S$ para $T$.  
**Saída esperada:** `3`.

## Complexidade de pior caso (tempo e espaço)

Sejam $V = n + m + p + 2$ e $E$ o número de arestas direcionadas:
- **Tempo:** **$O(V \cdot E^2)$** no caso geral de Edmonds-Karp. Como todas as arestas saindo de $S$ têm capacidade `1`, o fluxo máximo $f^*$ é limitado por $f^* \le n$. Cada BFS aumenta o fluxo em ao menos `1` unidade e custa $O(V + E)$, resultando em **$O(n \cdot (V + E))$** para este problema.
- **Espaço:** **$O(V + E)$** para armazenar a rede de fluxo (listas de adjacência `Bag<FlowEdge>[]` e objetos `FlowEdge`) e os vetores auxiliares da BFS (`marked[]`, `edgeTo[]` e `Queue`).
