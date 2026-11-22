# Marco 1 — Formulação

**Problema:** [Kattis Waif Until Dark](https://open.kattis.com/problems/waif) (Problema J* — Fluxo Máximo).  
Este documento registra o `acompanhamento/marco-1.md` e será retomado nos [Marco 2](marco-2.md) e [Marco 3](marco-3.md).

## Resumo do problema

Temos `n` crianças, `m` tipos de brinquedos (com 1 unidade disponível de cada tipo) e `p` categorias disjuntas de brinquedos. Cada criança possui uma lista de brinquedos pelos quais tem interesse e pode receber no máximo **1 brinquedo**. Cada categoria `j` impõe um limite máximo `r_j` de brinquedos daquela categoria que podem ser distribuídos ao todo entre as crianças. Brinquedos que não pertencem a nenhuma categoria não possuem restrição de grupo (apenas o limite individual de 1 unidade por brinquedo). O objetivo é maximizar o número total de crianças satisfeitas.

## Entrada, saída, objetivo e restrições

- **Entrada:**
  - Linha 1: três inteiros `n` (crianças), `m` (brinquedos) e `p` (categorias).
  - Próximas `n` linhas: para cada criança `i`, um inteiro `k_i` seguido de `k_i` inteiros indicando os IDs dos brinquedos desejados (`1` a `m`).
  - Próximas `p` linhas: para cada categoria `j`, um inteiro `l_j`, seguido de `l_j` inteiros (IDs dos brinquedos da categoria) e, ao final, um inteiro `r_j` indicando o limite máximo de brinquedos que podem ser entregues nessa categoria.
- **Saída:** um único inteiro representando o número máximo de crianças que podem receber um brinquedo desejado.
- **Objetivo:** maximizar a quantidade de atribuições válidas `(criança, brinquedo)`.
- **Restrições:**
  - Cada criança recebe no máximo 1 brinquedo.
  - Cada brinquedo é entregue a no máximo 1 criança.
  - Cada brinquedo pertence a no máximo 1 categoria.
  - Cada categoria `j` pode ter no máximo `r_j` brinquedos distribuídos no total.

## Modelagem em grafo (vértices, arestas, direção e capacidades)

Modelamos o problema como uma **rede de fluxo direcionada** $G = (V, E)$ com fonte $S$ e sorvedouro $T$:

- **Vértices ($V$):**
  - `0` ($S$): fonte artificial;
  - `1 .. n`: vértices das crianças ($C_1, \dots, C_n$);
  - `n+1 .. n+m`: vértices dos brinquedos ($B_1, \dots, B_m$);
  - `n+m+1 .. n+m+p`: vértices das categorias ($Cat_1, \dots, Cat_p$);
  - `n+m+p+1` ($T$): sorvedouro artificial.
  - Total: $|V| = n + m + p + 2$.
- **Arestas direcionadas ($E$) e capacidades:**
  1. $S \to C_i$ com capacidade `1` (cada criança recebe no máximo 1 brinquedo).
  2. $C_i \to B_b$ com capacidade `1` (para cada brinquedo $b$ desejado pela criança $i$).
  3. $B_b \to Cat_j$ com capacidade `1` (se $b$ pertence à categoria $j$; garante no máximo 1 uso por brinquedo).
  4. $B_b \to T$ com capacidade `1` (se $b$ não pertence a nenhuma categoria).
  5. $Cat_j \to T$ com capacidade `r_j` (impõe o limite da categoria $j$).

## Família do problema

**Fluxo Máximo (Maximum Flow)** em redes capacitadas — extensão de emparelhamento bipartido máximo com restrições de capacidade agrupadas por categorias.
