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

## Caminhos do Fluxo Máximo (`3`)

1. `S → C3 → B5 → T` (`+1`)
2. `S → C1 → B1 → Cat1 → T` (`+1`, satura `Cat1`)
3. `S → C2 → B3 → Cat2 → T` (`+1`, `C2` desvia de `B2` porque `Cat1` já saturou)
