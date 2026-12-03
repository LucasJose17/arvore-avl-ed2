# 🌳 Árvores AVL — Trabalho de Estruturas de Dados 2

**Trabalho de Estruturas de Dados 2 — Unipê (Centro Universitário de João Pessoa)**
**Professor:** Edkallenn (Ed)
**Autor:** Lucas José da Silva
**Tema:** 5 — Árvores AVL (fator de balanceamento, rotações simples e duplas e comparação com BST)

🎥 **Vídeo:** https://youtu.be/v0oaUaye-S4

---

## 📖 Sobre o tema

Uma **Árvore Binária de Busca (BST)** comum é ótima quando os dados chegam embaralhados, mas, se eles chegarem **já ordenados** (10, 20, 30, 40, 50...), ela vira uma "lista ligada" e a busca cai para **O(n)**.

A **Árvore AVL** (Adelson-Velsky e Landis, 1962) resolve isso: depois de cada inserção ou remoção, ela confere o **fator de balanceamento** de cada nó no caminho e, se algum sair do intervalo **[-1, +1]**, aplica uma **rotação**. Assim, a altura fica sempre em **O(log n)**.

```
FB(nó) = altura(subárvore esquerda) − altura(subárvore direita)
```

| FB do nó | FB do filho | Caso | Correção |
|---|---|---|---|
| +2 | ≥ 0 (filho esquerdo) | Esquerda-Esquerda | Rotação simples à direita |
| +2 | < 0 (filho esquerdo) | Esquerda-Direita | Rotação dupla: esquerda no filho, direita no nó |
| −2 | ≤ 0 (filho direito) | Direita-Direita | Rotação simples à esquerda |
| −2 | > 0 (filho direito) | Direita-Esquerda | Rotação dupla: direita no filho, esquerda no nó |

### Complexidade

| Operação | BST (pior caso) | AVL (pior caso) |
|---|---|---|
| Busca | O(n) | **O(log n)** |
| Inserção | O(n) | **O(log n)** |
| Remoção | O(n) | **O(log n)** |
| Uma rotação | — | O(1) |
| Espaço | O(n) | O(n) |

A altura de uma AVL com *n* nós é no máximo **≈ 1,44 · log₂(n)**.

---

## 📁 Estrutura do repositório

```
arvore-avl-ed2/
├── README.md
└── src/
    ├── No.java               → o nó (valor, altura, esquerda, direita)
    ├── ArvoreAVL.java        → a AVL: rotações, balanceamento, inserção, remoção, busca, percursos
    ├── ArvoreBST.java        → BST comum, sem balanceamento (para comparação)
    ├── ImpressoraArvore.java → desenha a árvore "em pé" no terminal
    ├── Main.java             → demonstração em 6 partes + modo interativo
    └── TesteAVL.java         → 17 testes automáticos (inclui 100.000 operações aleatórias)
```

---

## ▶️ Como compilar e executar

**Pré-requisito:** Java (JDK) 17 ou mais recente. Confira com `java -version`.

Na pasta do projeto (`arvore-avl-ed2`):

```bash
# 1. Compilar (gera os .class na pasta bin)
javac -encoding UTF-8 -d bin src/*.java

# 2. Rodar a demonstração completa (aperte ENTER entre as partes)
java -cp bin Main

# 3. Rodar só uma parte (1 a 6)
java -cp bin Main 6

# 4. Modo interativo (para testar ao vivo)
java -cp bin Main interativo

# 5. Rodar os testes automáticos
java -cp bin TesteAVL
```

> **Windows:** se os acentos aparecerem estranhos no terminal, rode `chcp 65001` antes, ou use `java -Dstdout.encoding=UTF-8 -cp bin Main` (Java 19+).

### As 6 partes da demonstração

| Parte | O que mostra |
|---|---|
| 1 | BST comum recebendo 10, 20, 30, 40, 50 → vira uma lista (altura 5) |
| 2 | A mesma sequência na AVL, passo a passo, com as rotações narradas (altura 3) |
| 3 | Os 4 casos de rotação (antes na BST × depois na AVL) |
| 4 | Remoção: folha, nó com dois filhos (sucessor) e rebalanceamento |
| 5 | Percursos: em ordem, pré-ordem, pós-ordem e em nível |
| 6 | Batalha: 20.000 números ordenados na BST × na AVL |

### Comandos do modo interativo

| Comando | Exemplo | O que faz |
|---|---|---|
| `i` | `i 10 20 30` | insere um ou mais valores |
| `r` | `r 20` | remove um ou mais valores |
| `b` | `b 30` | busca e mostra quantas comparações fez |
| `d` | `d` | desenha a árvore e mostra tamanho, altura e se é válida |
| `t` | `t` | tabela com altura e fator de balanceamento de cada nó |
| `p` | `p` | mostra os 4 percursos |
| `l` | `l` | limpa a árvore |
| `s` | `s` | sai |

---

## 📊 Resultado da batalha (Parte 6)

Inserindo 1, 2, 3, ..., 20.000 em ordem:

| | BST comum | AVL |
|---|---|---|
| Altura da árvore | 20.000 | **15** |
| Comparações para achar o 20.000 | 20.000 | **15** |
| Média de comparações por busca | 10.000,5 | **13,4** |

(Os tempos em milissegundos variam de máquina para máquina; altura e comparações são sempre iguais.)

---

## ✅ Testes

`TesteAVL` confere os 4 casos de rotação, inserção ordenada (1..1023 gera uma árvore perfeita de altura 10), duplicatas, os 3 casos de remoção e, por fim, faz **100.000 operações aleatórias** comparando o conteúdo com o `TreeSet` do Java e verificando, a cada 10.000 operações, que a árvore continua sendo uma AVL válida (ordem de BST, alturas corretas e |FB| ≤ 1 em todos os nós).

---

## 📚 Referências

- G. M. Adelson-Velsky e E. M. Landis, *An algorithm for the organization of information*, 1962.
- Cormen, Leiserson, Rivest e Stein, *Algoritmos: Teoria e Prática*.
- [VisuAlgo — AVL Tree](https://visualgo.net/en/bst)
- [USFCA Data Structure Visualizations — AVL Tree](https://www.cs.usfca.edu/~galles/visualization/AVLtree.html)
