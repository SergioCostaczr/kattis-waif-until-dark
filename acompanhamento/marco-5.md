# Marco 5 — Testes e análise

**Problema:** [Kattis Waif Until Dark](https://open.kattis.com/problems/waif) (Problema J* — Fluxo Máximo).  
Continuação dos [Marco 1](marco-1.md), [Marco 2](marco-2.md), [Marco 3](marco-3.md) e [Marco 4](marco-4.md).

## Bateria de testes executada

Todos os casos foram executados com `javac -d out src/algs4/*.java src/Main.java` (e validados também na versão de submissão única para o Kattis):

| Caso | Descrição | Entrada resumida | Esperado | Obtido | Status |
| --- | --- | --- | ---: | ---: | --- |
| **1 — Instância oficial (brinquedo)** | Exemplo 1 do Kattis com ordem LIFO forçando aresta reversa `B2 → C2` | `dados/exemplo-1-desemparelhamento-brinquedo.in` | `3` | `3` | PASS |
| **2 — Desemparelhamento de categoria** | Transferência de cota de `Cat1` via 2 arestas reversas (`Cat1 → B1 → C2`) | `dados/exemplo-2-desemparelhamento-categoria.in` | `2` | `2` | PASS |
| **3 — Limite `0` (impossibilidade parcial)** | Categoria com limite `r = 0` bloqueia `B1`; apenas `C2` recebe `B2` | `2 2 1` / `1 1` / `1 2` / `1 1 0` | `1` | `1` | PASS |
| **4 — Impossibilidade total (`k = 0`)** | Nenhuma criança lista brinquedos de interesse | `2 3 1` / `0` / `0` / `2 1 2 2` | `0` | `0` | PASS |
| **5 — Sem categorias (`p = 0`)** | Todos os brinquedos ligam diretamente ao sorvedouro `T` | `3 2 0` / `2 1 2` / `1 1` / `1 2` | `2` | `2` | PASS |
| **6 — Categoria saturada (`r < n`)** | 4 crianças disputam 4 brinquedos na mesma categoria com limite `2` | `4 4 1` / ... / `4 1 2 3 4 2` | `2` | `2` | PASS |

## Diagnóstico de divergências

- Não houve divergências entre os resultados esperados e os produzidos pela implementação.
- **Detalhe de submissão no Kattis:** o juiz online do Kattis para Java compila arquivos no pacote padrão (não aceita `package algs4;` em submissão de arquivo único). Por isso, no repositório mantemos `src/Main.java` + `src/algs4/*.java` fiéis à estrutura da disciplina, e para o envio no Kattis reunimos as mesmas classes em um único `Main.java` sem declaração de `package` (sem alterar a lógica do algoritmo).

## Revisão de complexidade (tempo e memória)

Nos limites do problema no Kattis ($n \le 100$, $m \le 100$, $p \le 100$):
- **Vértices:** $V = n + m + p + 2 \le 302$.
- **Arestas:** $E \le n + n \cdot m + m + p \le 10\,300$.
- **Tempo:**
  - Pior caso geral de Edmonds-Karp: $O(V \cdot E^2)$.
  - Limite real nesta modelagem: como cada aresta `S -> criança` tem capacidade `1`, o fluxo máximo é $f^* \le n \le 100$. Cada BFS custa $O(V + E)$ e aumenta o fluxo em ao menos `1` unidade, resultando em **$O(n \cdot (V + E))$** ($\approx 10^6$ operações no pior caso — executa em poucos milissegundos).
- **Memória:** **$O(V + E)$** para `FlowNetwork` (`Bag<FlowEdge>[]` e objetos `FlowEdge`) e **$O(V)$** auxiliar para `marked[]`, `edgeTo[]` e `Queue`.
