# T3 — Kattis _Waif Until Dark_ (Fluxo Máximo)

Repositório de acompanhamento do Trabalho Prático 3 (T3) da disciplina **Resolução de Problemas com Grafos** (UNIFOR).

- **Problema:** Problema J* — Kattis *Waif Until Dark* (<https://open.kattis.com/problems/waif>)
- **Classe:** Fluxo Máximo
- **Linguagem escolhida:** Java (`algs4-java` — referência: <https://github.com/carubbi/RPG/tree/main/algs4-java/algs4>)
- **Integrantes:**
  - Samuel Ribeiro Benicio - 2310281
  - Adriel Medeiros Lins - 2013246
  - Manoel Sergio Costa Lima - 2422973

---

## Status do acompanhamento

Atualmente o projeto encontra-se na fase de **formulação, escolha do algoritmo, rastreamento manual e adaptação/integração com `algs4-java` (Marcos 1 a 4)**. A bateria final de testes, submissão no Kattis (`Accepted`) e apresentação pertencem às próximas etapas (Marcos 5 e 6).

- [Marco 1 — Formulação](acompanhamento/marco-1.md)
- [Marco 2 — Escolha do algoritmo](acompanhamento/marco-2.md)
- [Marco 3 — Rastreamento manual (`algs4-java`)](acompanhamento/marco-3.md)
- [Marco 4 — Adaptação, integração e grafo residual (`algs4-java`)](acompanhamento/marco-4.md)

---

## Estrutura do repositório

```text
kattis-waif-until-dark/
├── README.md
├── acompanhamento/
│   ├── marco-1.md
│   ├── marco-2.md
│   ├── marco-3.md
│   └── marco-4.md
├── src/
│   ├── Main.java        # Solução integrada para o Kattis usando algs4
│   └── algs4/           # Classes de referência de carubbi/RPG (FlowEdge, FlowNetwork, FordFulkerson e dependências)
├── evidencias/          # Reservado para accepted.png / accepted.pdf (Marco 6)
└── dados/
    ├── exemplo-3-criancas-5-brinquedos.md
    ├── exemplo-desemparelhamento-categoria.md
    ├── exemplo-1-desemparelhamento-brinquedo.in
    ├── exemplo-2-desemparelhamento-categoria.in
    ├── grafo-exemplo.png
    ├── grafo-residual-desemparelhamento-brinquedo.png
    └── grafo-residual-desemparelhamento-categoria.png
```

---

## Resumo da modelagem e estratégia (Marcos 1 a 3)

- **Problema:** maximizar o número de crianças (dentre $n$) que recebem 1 brinquedo desejado (dentre $m$ brinquedos únicos), respeitando o limite máximo $r_j$ de cada uma das $p$ categorias disjuntas.
- **Modelagem em rede de fluxo:** grafo direcionado com $V = n + m + p + 2$ vértices (`S`, crianças, brinquedos, categorias e `T`):
  1. $S \to \text{criança}$ (capacidade `1`)
  2. $\text{criança} \to \text{brinquedo}$ (capacidade `1`)
  3. $\text{brinquedo} \to \text{categoria}$ (capacidade `1`, quando pertence a uma categoria)
  4. $\text{categoria} \to T$ (capacidade $r_j$)
  5. $\text{brinquedo} \to T$ (capacidade `1`, quando não pertence a nenhuma categoria)
- **Algoritmo escolhido:** **Ford-Fulkerson com BFS (Edmonds-Karp)** utilizando as classes de referência `FlowEdge`, `FlowNetwork` e `FordFulkerson` de `algs4-java`.
- **Complexidade prevista:** $O(V \cdot E^2)$ no pior caso geral de Edmonds-Karp e $O(n \cdot (V + E))$ considerando $f^* \le n$; espaço $O(V + E)$.
