# Exemplo Visual — 3 Crianças, 5 Brinquedos e 2 Categorias

## Entrada (Exemplo 1 do Kattis)

```text
3 5 2
2 1 2
2 2 3
1 5
2 1 2 1
2 3 4 1
```

- **Crianças (`n = 3`):** `C1` quer `{B1, B2}` · `C2` quer `{B2, B3}` · `C3` quer `{B5}`
- **Categorias (`p = 2`):** `Cat1 = {B1, B2}` (limite `1`) · `Cat2 = {B3, B4}` (limite `1`)
- **Sem categoria:** `B5` (liga direto em `T`)

---

## Grafo Visual

![Rede de Fluxo — 3 Crianças, 5 Brinquedos e 2 Categorias](grafo-exemplo.png)

---

## Caminhos do Fluxo Máximo (`3`) — visão ilustrativa

1. `S → C3 → B5 → T` (`+1`)
2. `S → C1 → B1 → Cat1 → T` (`+1`, satura `Cat1`)
3. `S → C2 → B3 → Cat2 → T` (`+1`, `C2` desvia de `B2` porque `Cat1` já saturou)

*(Nota: acima temos uma decomposição ilustrativa dos 3 caminhos disjuntos. Na execução real do `algs4`, como `Bag` percorre arestas em ordem LIFO, a ordem de visitação depende da ordem de inserção na entrada — o que exploramos abaixo para disparar o desemparelhamento real.)*

---

## Grafo Residual e Desemparelhamento de Brinquedo (`B2 → C2`)

Ao listar os mesmos brinquedos de `C2` na ordem `2 3 2` ([exemplo-1-desemparelhamento-brinquedo.in](exemplo-1-desemparelhamento-brinquedo.in)), o `Bag` (LIFO) do `algs4` faz `C2` escolher `B2` na Iteração 2 (`S → C2 → B2 → Cat1 → T`), saturando `Cat1`.

**Como ler o grafo residual abaixo (estado após a Iteração 2):**
- As **7 arestas saturadas** nas Iterações 1 e 2 (`S→C3→B5→T` e `S→C2→B2→Cat1→T`) somem no sentido direto (`resíduo = 0`) e aparecem **invertidas (tracejadas)** com resíduo `1`.
- As **8 arestas livres** restantes continuam no sentido direto (sólidas): 5 formam os trechos diretos do Caminho 3 (vermelho) e 3 ficam sem uso nesta iteração (`C1→B1`, `B1→Cat1`, `B4→Cat2`, em cinza).

![Grafo Residual — Desemparelhamento de Brinquedo](grafo-residual-desemparelhamento-brinquedo.png)

1. **Iteração 1 (`+1`, fluxo = `1`):** `S → C3 → B5 → T`
2. **Iteração 2 (`+1`, fluxo = `2`):** `S → C2 → B2 → Cat1 → T` (satura `B2` e `Cat1`)
3. **Iteração 3 (`+1`, fluxo = `3`):** `S → C1 → B2 → [REV] C2 → B3 → Cat2 → T` (a aresta reversa `B2 → C2` desfaz `(C2, B2)`, atribui `B2` a `C1` e realoca `C2` para `B3`)
