/**
 * Nó de uma árvore binária.
 *
 * Usamos a mesma classe de nó para a BST comum e para a AVL.
 * Na AVL, o campo "altura" é o que permite calcular o fator de
 * balanceamento em O(1), sem precisar percorrer a subárvore inteira.
 */
public class No {

    int valor;       // a chave guardada no nó
    int altura;      // altura do nó: folha = 1, árvore vazia (null) = 0
    No esquerda;     // filho esquerdo: só valores MENORES que "valor"
    No direita;      // filho direito: só valores MAIORES que "valor"

    No(int valor) {
        this.valor = valor;
        this.altura = 1; // todo nó nasce como folha
    }
}
