import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

/**
 * Árvore AVL (Adelson-Velsky e Landis, 1962).
 *
 * É uma Árvore Binária de Busca (BST) que se auto-balanceia:
 * para TODO nó, a diferença entre a altura da subárvore esquerda e a
 * da subárvore direita (o "fator de balanceamento") fica sempre em -1, 0 ou +1.
 *
 * Isso garante altura O(log n) e, portanto, busca, inserção e remoção
 * em O(log n) no PIOR caso — ao contrário da BST comum, que pode virar
 * uma "lista ligada" e cair para O(n).
 *
 * Convenção de sinais usada aqui:
 *   FB = altura(esquerda) - altura(direita)
 *   FB > +1  -> pesada à ESQUERDA  -> precisa girar para a DIREITA
 *   FB < -1  -> pesada à DIREITA   -> precisa girar para a ESQUERDA
 */
public class ArvoreAVL {

    private No raiz;
    private int tamanho = 0;

    // Contadores e "modo narrador" para a demonstração no vídeo
    private int totalRotacoes = 0;
    private boolean modoNarrador = false;
    private int ultimasComparacoes = 0;

    // ------------------------------------------------------------------
    // Funções auxiliares: altura e fator de balanceamento
    // ------------------------------------------------------------------

    /** Altura de um nó. Tratamos null como altura 0 para evitar NullPointerException. */
    private int altura(No n) {
        return (n == null) ? 0 : n.altura;
    }

    /** Fator de balanceamento: altura(esq) - altura(dir). Custo O(1) porque a altura fica guardada no nó. */
    private int fatorBalanceamento(No n) {
        return (n == null) ? 0 : altura(n.esquerda) - altura(n.direita);
    }

    /** Recalcula a altura de um nó a partir das alturas dos filhos. */
    private void atualizarAltura(No n) {
        n.altura = 1 + Math.max(altura(n.esquerda), altura(n.direita));
    }

    // ------------------------------------------------------------------
    // Rotações
    // ------------------------------------------------------------------

    /**
     * Rotação simples à DIREITA em torno de y.
     *
     *         y                x
     *        / \              / \
     *       x   T3   ==>    T1   y
     *      / \                  / \
     *    T1   T2              T2   T3
     *
     * O filho esquerdo (x) sobe e vira a nova raiz da subárvore.
     * A subárvore T2 (maiores que x, menores que y) muda de dono: passa a ser filha esquerda de y.
     * A ordem da BST (T1 < x < T2 < y < T3) continua valendo.
     */
    private No rotacaoDireita(No y) {
        narrar("   > Rotação simples à DIREITA no nó " + y.valor);
        No x = y.esquerda;
        No t2 = x.direita;

        x.direita = y;      // y desce e vira filho direito de x
        y.esquerda = t2;    // T2 "troca de pai"

        // Atualiza primeiro y (agora mais baixo) e depois x (agora em cima)
        atualizarAltura(y);
        atualizarAltura(x);

        totalRotacoes++;
        return x; // nova raiz desta subárvore
    }

    /**
     * Rotação simples à ESQUERDA em torno de x (espelho da anterior).
     *
     *       x                    y
     *      / \                  / \
     *    T1   y      ==>       x   T3
     *        / \              / \
     *      T2   T3          T1   T2
     */
    private No rotacaoEsquerda(No x) {
        narrar("   > Rotação simples à ESQUERDA no nó " + x.valor);
        No y = x.direita;
        No t2 = y.esquerda;

        y.esquerda = x;     // x desce e vira filho esquerdo de y
        x.direita = t2;     // T2 "troca de pai"

        atualizarAltura(x);
        atualizarAltura(y);

        totalRotacoes++;
        return y;
    }

    /**
     * Verifica o fator de balanceamento de n e aplica a rotação certa, se precisar.
     * É chamada na "volta" da recursão, de baixo para cima, depois de cada inserção/remoção.
     *
     * Os 4 casos:
     *   FB = +2 e filho esquerdo com FB >= 0  -> Caso Esquerda-Esquerda -> rotação simples à direita
     *   FB = +2 e filho esquerdo com FB <  0  -> Caso Esquerda-Direita  -> rotação dupla (esq no filho, dir no nó)
     *   FB = -2 e filho direito  com FB <= 0  -> Caso Direita-Direita   -> rotação simples à esquerda
     *   FB = -2 e filho direito  com FB >  0  -> Caso Direita-Esquerda  -> rotação dupla (dir no filho, esq no nó)
     */
    private No balancear(No n) {
        atualizarAltura(n);
        int fb = fatorBalanceamento(n);

        if (fb > 1) { // pesada à esquerda
            if (fatorBalanceamento(n.esquerda) < 0) {
                // O "joelho" aponta para dentro (zigue-zague): uma rotação só não resolve.
                narrar("   !! Nó " + n.valor + " com FB = +2 -> caso ESQUERDA-DIREITA (rotação dupla)");
                n.esquerda = rotacaoEsquerda(n.esquerda); // 1º: endireita o joelho
            } else {
                narrar("   !! Nó " + n.valor + " com FB = +2 -> caso ESQUERDA-ESQUERDA");
            }
            return rotacaoDireita(n);
        }

        if (fb < -1) { // pesada à direita
            if (fatorBalanceamento(n.direita) > 0) {
                narrar("   !! Nó " + n.valor + " com FB = -2 -> caso DIREITA-ESQUERDA (rotação dupla)");
                n.direita = rotacaoDireita(n.direita);
            } else {
                narrar("   !! Nó " + n.valor + " com FB = -2 -> caso DIREITA-DIREITA");
            }
            return rotacaoEsquerda(n);
        }

        return n; // já está balanceado: nada a fazer
    }

    // ------------------------------------------------------------------
    // Inserção — O(log n)
    // ------------------------------------------------------------------

    /** Insere um valor. Retorna false se o valor já existia (não aceitamos duplicatas). */
    public boolean inserir(int valor) {
        narrar(">> Inserindo " + valor);
        int antes = tamanho;
        raiz = inserir(raiz, valor);
        return tamanho > antes;
    }

    private No inserir(No n, int valor) {
        // 1) Inserção igual à da BST comum: desce comparando até achar um lugar vazio
        if (n == null) {
            tamanho++;
            return new No(valor);
        }
        if (valor < n.valor) {
            n.esquerda = inserir(n.esquerda, valor);
        } else if (valor > n.valor) {
            n.direita = inserir(n.direita, valor);
        } else {
            narrar("   (valor " + valor + " já existe - ignorado)");
            return n;
        }
        // 2) Na volta da recursão, cada ancestral atualiza a altura e se rebalanceia se precisar
        return balancear(n);
    }

    // ------------------------------------------------------------------
    // Remoção — O(log n)
    // ------------------------------------------------------------------

    /** Remove um valor. Retorna false se o valor não estava na árvore. */
    public boolean remover(int valor) {
        narrar(">> Removendo " + valor);
        int antes = tamanho;
        raiz = remover(raiz, valor);
        if (tamanho == antes) narrar("   (valor " + valor + " não encontrado)");
        return tamanho < antes;
    }

    private No remover(No n, int valor) {
        if (n == null) return null; // não achou

        if (valor < n.valor) {
            n.esquerda = remover(n.esquerda, valor);
        } else if (valor > n.valor) {
            n.direita = remover(n.direita, valor);
        } else {
            // Achamos o nó. Três casos, como na BST:
            if (n.esquerda == null || n.direita == null) {
                // Caso 1 (folha) e Caso 2 (um filho): o filho (ou null) ocupa o lugar do nó
                tamanho--;
                return (n.esquerda != null) ? n.esquerda : n.direita;
            }
            // Caso 3 (dois filhos): copia o SUCESSOR (menor valor da subárvore direita)
            // e depois remove o sucessor lá embaixo, que tem no máximo um filho.
            No sucessor = menorNo(n.direita);
            narrar("   Nó " + valor + " tem dois filhos -> substituído pelo sucessor " + sucessor.valor);
            n.valor = sucessor.valor;
            n.direita = remover(n.direita, sucessor.valor);
        }
        // Na remoção, o desequilíbrio pode subir por vários níveis, por isso rebalanceamos em todo o caminho
        return balancear(n);
    }

    private No menorNo(No n) {
        while (n.esquerda != null) n = n.esquerda;
        return n;
    }

    // ------------------------------------------------------------------
    // Busca — O(log n), versão iterativa
    // ------------------------------------------------------------------

    /** Busca igual à da BST: esquerda se menor, direita se maior. Guarda quantas comparações fez. */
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

    // ------------------------------------------------------------------
    // Percursos
    // ------------------------------------------------------------------

    /** Em ordem (esq, raiz, dir): devolve os valores ORDENADOS. */
    public List<Integer> emOrdem() {
        List<Integer> lista = new ArrayList<>();
        emOrdem(raiz, lista);
        return lista;
    }

    private void emOrdem(No n, List<Integer> lista) {
        if (n == null) return;
        emOrdem(n.esquerda, lista);
        lista.add(n.valor);
        emOrdem(n.direita, lista);
    }

    /** Pré-ordem (raiz, esq, dir): útil para copiar/serializar a árvore. */
    public List<Integer> preOrdem() {
        List<Integer> lista = new ArrayList<>();
        preOrdem(raiz, lista);
        return lista;
    }

    private void preOrdem(No n, List<Integer> lista) {
        if (n == null) return;
        lista.add(n.valor);
        preOrdem(n.esquerda, lista);
        preOrdem(n.direita, lista);
    }

    /** Pós-ordem (esq, dir, raiz): útil para liberar/apagar a árvore. */
    public List<Integer> posOrdem() {
        List<Integer> lista = new ArrayList<>();
        posOrdem(raiz, lista);
        return lista;
    }

    private void posOrdem(No n, List<Integer> lista) {
        if (n == null) return;
        posOrdem(n.esquerda, lista);
        posOrdem(n.direita, lista);
        lista.add(n.valor);
    }

    /** Em nível (largura): visita nível por nível usando uma FILA. */
    public List<Integer> emNivel() {
        List<Integer> lista = new ArrayList<>();
        if (raiz == null) return lista;
        Queue<No> fila = new ArrayDeque<>();
        fila.add(raiz);
        while (!fila.isEmpty()) {
            No n = fila.poll();
            lista.add(n.valor);
            if (n.esquerda != null) fila.add(n.esquerda);
            if (n.direita != null) fila.add(n.direita);
        }
        return lista;
    }

    // ------------------------------------------------------------------
    // Verificação: prova que a árvore é uma AVL válida
    // ------------------------------------------------------------------

    /**
     * Confere, nó por nó, as três regras:
     *  1) ordem da BST (esquerda < nó < direita, com limites herdados dos ancestrais);
     *  2) altura guardada no nó está correta;
     *  3) |fator de balanceamento| <= 1.
     */
    public boolean estaBalanceada() {
        return verificar(raiz, Long.MIN_VALUE, Long.MAX_VALUE) >= 0;
    }

    /** Devolve a altura real da subárvore, ou -1 se encontrou alguma violação. */
    private int verificar(No n, long min, long max) {
        if (n == null) return 0;
        if (n.valor <= min || n.valor >= max) return -1;          // quebrou a ordem da BST
        int he = verificar(n.esquerda, min, n.valor);
        int hd = verificar(n.direita, n.valor, max);
        if (he < 0 || hd < 0) return -1;
        if (Math.abs(he - hd) > 1) return -1;                     // desbalanceado
        if (n.altura != 1 + Math.max(he, hd)) return -1;          // altura guardada errada
        return 1 + Math.max(he, hd);
    }

    // ------------------------------------------------------------------
    // Utilidades para a demonstração
    // ------------------------------------------------------------------

    /** Mostra, em ordem, cada nó com sua altura e seu fator de balanceamento. */
    public String tabelaFatores() {
        StringBuilder sb = new StringBuilder("   valor | altura | FB\n");
        tabela(raiz, sb);
        return sb.toString();
    }

    private void tabela(No n, StringBuilder sb) {
        if (n == null) return;
        tabela(n.esquerda, sb);
        sb.append(String.format("   %5d | %6d | %+d%n", n.valor, n.altura, fatorBalanceamento(n)));
        tabela(n.direita, sb);
    }

    private void narrar(String msg) {
        if (modoNarrador) System.out.println(msg);
    }

    public void setModoNarrador(boolean ligado) { this.modoNarrador = ligado; }
    public int altura()               { return altura(raiz); }
    public int tamanho()              { return tamanho; }
    public int getTotalRotacoes()     { return totalRotacoes; }
    public int getUltimasComparacoes(){ return ultimasComparacoes; }
    public String desenhar()          { return ImpressoraArvore.desenhar(raiz); }
}
