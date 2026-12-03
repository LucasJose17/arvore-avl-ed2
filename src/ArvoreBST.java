import java.util.ArrayDeque;
import java.util.Queue;

/**
 * Árvore Binária de Busca (BST) comum, SEM balanceamento.
 * Serve de "vilã" na comparação com a AVL.
 *
 * Observação importante: a inserção aqui é ITERATIVA de propósito.
 * Se inserirmos 20.000 valores já ordenados, a árvore vira uma "lista"
 * com 20.000 níveis. Uma inserção recursiva empilharia 20.000 chamadas
 * na pilha de execução (call stack) e poderia causar StackOverflowError.
 */
public class ArvoreBST {

    private No raiz;
    private int tamanho = 0;
    private int ultimasComparacoes = 0;

    /** Inserção iterativa: desce pela árvore até achar a posição vazia. */
    public boolean inserir(int valor) {
        No novo = new No(valor);
        if (raiz == null) {
            raiz = novo;
            tamanho++;
            return true;
        }
        No atual = raiz;
        while (true) {
            if (valor < atual.valor) {
                if (atual.esquerda == null) { atual.esquerda = novo; break; }
                atual = atual.esquerda;
            } else if (valor > atual.valor) {
                if (atual.direita == null) { atual.direita = novo; break; }
                atual = atual.direita;
            } else {
                return false; // duplicata
            }
        }
        tamanho++;
        return true;
    }

    /** Busca iterativa, contando as comparações. */
    public boolean contem(int valor) {
        ultimasComparacoes = 0;
        No atual = raiz;
        while (atual != null) {
            ultimasComparacoes++;
            if (valor == atual.valor) return true;
            atual = (valor < atual.valor) ? atual.esquerda : atual.direita;
        }
        return false;
    }

    /** Altura calculada nível a nível (BFS), sem recursão, pelo mesmo motivo da inserção. */
    public int altura() {
        if (raiz == null) return 0;
        int niveis = 0;
        Queue<No> fila = new ArrayDeque<>();
        fila.add(raiz);
        while (!fila.isEmpty()) {
            int nesteNivel = fila.size();
            for (int i = 0; i < nesteNivel; i++) {
                No n = fila.poll();
                if (n.esquerda != null) fila.add(n.esquerda);
                if (n.direita != null) fila.add(n.direita);
            }
            niveis++;
        }
        return niveis;
    }

    public int tamanho()               { return tamanho; }
    public int getUltimasComparacoes() { return ultimasComparacoes; }
    public String desenhar()           { return ImpressoraArvore.desenhar(raiz); }
}
