# Exemplo Visual — Desemparelhamento de Cota de Categoria (`2` Crianças, `3` Brinquedos, `2` Categorias)

## Entrada (`exemplo-2-desemparelhamento-categoria.in`)

```text
2 3 2
1 2
2 3 1
2 1 2 1
1 3 1
```

- **Crianças (`n = 2`):** `C1` quer `{B2}` · `C2` quer `{B3, B1}` (nesta ordem na entrada; como o `Bag` do `algs4` é LIFO, `B1` é inspecionado antes de `B3`)
- **Categorias (`p = 2`):** `Cat1 = {B1, B2}` (limite `1`) · `Cat2 = {B3}` (limite `1`)

---

## Grafo Residual (após Iteração 1, antes da Iteração 2)

**Como ler este grafo residual (instância compacta `2 3 2`, com 10 arestas no total):**
- Na Iteração 1 (`S → C2 → B1 → Cat1 → T`), **4 arestas ficam saturadas** (`fluxo = 1/1`): elas somem no sentido direto e surgem **invertidas (tracejadas)** no grafo residual (`C2→S`, `B1→C2`, `Cat1→B1`, `T→Cat1`).
- As outras **6 arestas livres** continuam no sentido direto (sólidas) e todas participam do Caminho Aumentante 2 (em vermelho), por isso não há arestas cinzas nesta figura.

![Grafo Residual — Desemparelhamento de Cota de Categoria](grafo-residual-desemparelhamento-categoria.png)

---

## Evolução do Fluxo e Desemparelhamento (`2`)

1. **Iteração 1 (`+1`, fluxo = `1`):** `S → C2 → B1 → Cat1 → T`
   - Satura `Cat1 → T` (limite $r_1 = 1$ atingido) e cria as arestas reversas `T → Cat1 → B1 → C2 → S` no grafo residual.
2. **Iteração 2 (`+1`, fluxo = `2`):** `S → C1 → B2 → Cat1 → [REV] B1 → [REV] C2 → B3 → Cat2 → T`
   - `B2` está livre, mas `Cat1 → T` está saturada. A BFS entra em `Cat1` e percorre **duas arestas reversas seguidas** (`Cat1 → B1` e `B1 → C2`), **desemparelhando** `(C2, B1)`.
   - Na prática, `Cat1 → T` continua com fluxo `1/1` (conservação de fluxo: `+1` entra por `B2 → Cat1` e `-1` cancela `B1 → Cat1`), transferindo a única vaga da cota de `Cat1` de `C2` para `C1`, enquanto `C2` é realocada para `B3` (`Cat2`).
3. **Iteração 3:** sem caminhos aumentantes — **fluxo máximo = `2`**.
