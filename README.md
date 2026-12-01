# T3 — Kattis _Waif Until Dark_ (Fluxo Máximo)

Solução completa do Trabalho Prático 3 (T3) da disciplina **Resolução de Problemas com Grafos** (UNIFOR).

- **Problema:** Problema J* — Kattis *Waif Until Dark\* (<https://open.kattis.com/problems/waif>)
- **Classe:** Fluxo Máximo
- **Linguagem:** Java (`algs4-java` — referência: <https://github.com/carubbi/RPG/tree/main/algs4-java/algs4>)
- **Integrantes:**
  - Samuel Ribeiro Benicio — 2310281
  - Adriel Medeiros Lins — 2013246
  - Manoel Sergio Costa Lima — 2422973

---

## Acompanhamento processual (Marcos 1 a 6)

- [Marco 1 — Formulação](acompanhamento/marco-1.md)
- [Marco 2 — Escolha do algoritmo](acompanhamento/marco-2.md)
- [Marco 3 — Rastreamento manual (`algs4-java`)](acompanhamento/marco-3.md)
- [Marco 4 — Adaptação, integração e grafo residual (`algs4-java`)](acompanhamento/marco-4.md)
- [Marco 5 — Testes e análise](acompanhamento/marco-5.md)
- [Marco 6 — Submissão e apresentação](acompanhamento/marco-6.md)

---

## Estrutura do repositório

```text
kattis-waif-until-dark/
├── README.md
├── acompanhamento/
│   ├── marco-1.md
│   ├── marco-2.md
│   ├── marco-3.md
│   ├── marco-4.md
│   ├── marco-5.md
│   └── marco-6.md
├── src/
│   ├── Main.java        # Solução integrada para o Kattis usando algs4
│   └── algs4/           # Classes de referência de carubbi/RPG (FlowEdge, FlowNetwork, FordFulkerson e dependências)
├── evidencias/
│   ├── accepted.png     # Evidência da submissão Accepted no Kattis
│   └── Main.java        # Arquivo único (sem package) enviado ao juiz Kattis
└── dados/
    ├── exemplo-3-criancas-5-brinquedos.md
    ├── exemplo-desemparelhamento-categoria.md
    ├── exemplo-1-desemparelhamento-brinquedo.in
    ├── exemplo-2-desemparelhamento-categoria.in
    ├── grafo-exemplo.png
    ├── grafo-residual-desemparelhamento-brinquedo.png
    ├── grafo-residual-desemparelhamento-categoria.png
    └── rastreamento-manual-desemparelhamento-categoria.jpeg
```

---

## Como compilar e executar

A partir da raiz do repositório (JDK 11+):

```bash
javac -d out src/algs4/*.java src/Main.java
java -cp out Main < dados/exemplo-1-desemparelhamento-brinquedo.in   # saída esperada: 3
java -cp out Main < dados/exemplo-2-desemparelhamento-categoria.in   # saída esperada: 2
```

No PowerShell (Windows):

```powershell
javac -d out src/algs4/*.java src/Main.java
Get-Content dados/exemplo-1-desemparelhamento-brinquedo.in | java -cp out Main
Get-Content dados/exemplo-2-desemparelhamento-categoria.in | java -cp out Main
```

---

## Problema e modelagem

Dado um conjunto de $n$ crianças, $m$ brinquedos (1 unidade de cada) e $p$ categorias disjuntas:

- Cada criança deseja um subconjunto de brinquedos e recebe no máximo **1 brinquedo**.
- Cada categoria $j$ limita a no máximo **$r_j$** o total de brinquedos distribuídos pertencentes a ela.
- Brinquedos fora de qualquer categoria não possuem limite de grupo (apenas o limite individual de 1 unidade).

### Modelagem em rede de fluxo

Rede direcionada $G = (V, E)$ com $V = n + m + p + 2$ vértices (`0 = S`, `1..n` crianças, `n+1..n+m` brinquedos, `n+m+1..n+m+p` categorias, `n+m+p+1 = T`):

1. $S \to \text{criança}$: capacidade `1`
2. $\text{criança} \to \text{brinquedo}$: capacidade `1` (preferências)
3. $\text{brinquedo} \to \text{categoria}$: capacidade `1` (se pertence a uma categoria)
4. $\text{categoria} \to T$: capacidade $r_j$ (se $r_j > 0$)
5. $\text{brinquedo} \to T$: capacidade `1` (se não pertence a nenhuma categoria)

---

## Algoritmo, implementação de referência e adaptações

- **Algoritmo:** **Ford-Fulkerson com BFS (Edmonds-Karp)** — garante caminhos aumentantes de menor comprimento, integralidade do fluxo (capacidades inteiras) e **desemparelhamento** via arestas reversas do grafo residual.
- **Implementação de referência (`algs4-java`):** `FlowEdge`, `FlowNetwork` e `FordFulkerson` (junto às dependências `Bag`, `Queue`, `In`, `StdIn`, `StdOut`, `StdRandom`) mantidas intactas em `src/algs4/`.
- **Alterações e justificativas (`src/Main.java`):**
  - `FastScanner` (`BufferedReader` + `StringTokenizer`) para leitura eficiente no formato do Kattis;
  - Mapeamento dos índices do problema para `0 .. V-1`;
  - Vetor `hasCategory[]` para ligar brinquedos sem categoria diretamente a `T`;
  - Omissão da aresta `catNode -> T` quando `r == 0`;
  - Conversão do fluxo `double` para inteiro via `Math.round(maxFlow.value())`.

---

## Correção esperada, complexidade e casos especiais

- **Correção esperada:** pelo Teorema da Integralidade e pelo Teorema Fluxo Máximo = Corte Mínimo, cada unidade de fluxo de $S$ até $T$ corresponde a uma atribuição válida `(criança, brinquedo)` respeitando as cotas de categoria; a terminação ocorre apenas quando não existe mais caminho aumentante no grafo residual.
- **Complexidade:**
  - **Tempo:** $O(V \cdot E^2)$ no pior caso geral de Edmonds-Karp; como $f^* \le n$ e cada BFS custa $O(V + E)$, o custo efetivo nesta modelagem é **$O(n \cdot (V + E))$**.
  - **Espaço:** **$O(V + E)$** para a rede e **$O(V)$** auxiliar para `marked[]`, `edgeTo[]` e `Queue`.
- **Casos especiais testados:** desemparelhamento de brinquedo, desemparelhamento de cota de categoria (2 reversas seguidas), categoria com limite `r = 0`, criança sem interesse (`k = 0`), ausência de categorias (`p = 0`) e categoria saturada (`r < n`).

---

## Evidência do `Accepted`

- **Submissão Kattis:** `#20958729` — **`Accepted`** (`30/30` casos de teste, `0.05 s`, `Java`).

![Evidência Accepted no Kattis](evidencias/accepted.png)

---

## Declaração de uso de IA

Este repositório utilizou assistência de IA generativa (Antigravity) para apoio na organização estrutural, documentação dos marcos. Código, modelagem, rastreamento manual e testes foram revisados, executados e validados pelos integrantes da equipe.
