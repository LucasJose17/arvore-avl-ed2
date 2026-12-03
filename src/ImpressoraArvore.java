import java.util.ArrayList;
import java.util.List;

/**
 * Desenha uma árvore binária "em pé" no terminal, por exemplo:
 *
 *         ___20___
 *        /        \
 *       10       _40_
 *               /    \
 *              30    50
 *
 * Ideia: a coluna de cada nó é a sua posição no percurso EM ORDEM
 * (então os valores ficam ordenados da esquerda para a direita),
 * e a linha é a sua profundidade.
 * Feito para árvores pequenas (até umas 30 chaves), que cabem na tela do vídeo.
 */
public class ImpressoraArvore {

    /** Guarda a posição calculada de cada nó. */
    private static class Posicao {
        No no;
        int coluna;       // índice no percurso em ordem
        int profundidade; // nível (raiz = 0)
        Posicao(No no, int coluna, int profundidade) {
            this.no = no; this.coluna = coluna; this.profundidade = profundidade;
        }
    }

    public static String desenhar(No raiz) {
        if (raiz == null) return "   (árvore vazia)\n";

        List<Posicao> posicoes = new ArrayList<>();
        int[] contador = {0};
        coletar(raiz, 0, contador, posicoes);

        // Largura de cada "célula" = maior número de dígitos + 2 de folga
        int maiorTexto = 1, maiorProf = 0;
        for (Posicao p : posicoes) {
            maiorTexto = Math.max(maiorTexto, String.valueOf(p.no.valor).length());
            maiorProf = Math.max(maiorProf, p.profundidade);
        }
        int cel = maiorTexto + 2;
        int largura = posicoes.size() * cel + 1;

        StringBuilder sb = new StringBuilder();
        for (int prof = 0; prof <= maiorProf; prof++) {
            char[] linhaValores = vazia(largura);
            char[] linhaGalhos = vazia(largura);
            boolean temGalho = false;

            for (Posicao p : posicoes) {
                if (p.profundidade != prof) continue;
                String txt = String.valueOf(p.no.valor);
                int centro = centro(p.coluna, cel);
                int inicio = centro - txt.length() / 2;
                txt.getChars(0, txt.length(), linhaValores, inicio);

                Posicao esq = buscar(posicoes, p.no.esquerda);
                Posicao dir = buscar(posicoes, p.no.direita);
                if (esq != null) {
                    int c = centro(esq.coluna, cel);
                    for (int i = c + 1; i < inicio; i++) linhaValores[i] = '_';
                    linhaGalhos[c] = '/';
                    temGalho = true;
                }
                if (dir != null) {
                    int c = centro(dir.coluna, cel);
                    for (int i = inicio + txt.length(); i < c; i++) linhaValores[i] = '_';
                    linhaGalhos[c] = '\\';
                    temGalho = true;
                }
            }
            sb.append("   ").append(semEspacoFinal(linhaValores)).append('\n');
            if (temGalho) sb.append("   ").append(semEspacoFinal(linhaGalhos)).append('\n');
        }
        return sb.toString();
    }

    /** Percurso em ordem que numera as colunas. */
    private static void coletar(No n, int prof, int[] contador, List<Posicao> saida) {
        if (n == null) return;
        coletar(n.esquerda, prof + 1, contador, saida);
        saida.add(new Posicao(n, contador[0]++, prof));
        coletar(n.direita, prof + 1, contador, saida);
    }

    private static Posicao buscar(List<Posicao> lista, No alvo) {
        if (alvo == null) return null;
        for (Posicao p : lista) if (p.no == alvo) return p;
        return null;
    }

    private static int centro(int coluna, int cel) { return coluna * cel + cel / 2; }

    private static char[] vazia(int largura) {
        char[] c = new char[largura];
        java.util.Arrays.fill(c, ' ');
        return c;
    }

    private static String semEspacoFinal(char[] c) {
        return new String(c).replaceAll("\\s+$", "");
    }
}
