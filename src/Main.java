import java.util.Scanner;

/**
 * Demonstração da Árvore AVL para o vídeo de Estruturas de Dados 2.
 *
 * Como rodar (a partir da pasta do projeto):
 *   java -cp bin Main               -> roda as 6 partes, pausando entre elas (ENTER)
 *   java -cp bin Main 3             -> roda só a parte 3 (bom para gravar por partes)
 *   java -cp bin Main interativo    -> modo interativo: você digita os comandos ao vivo
 *   java -cp bin Main --sem-pausa   -> roda tudo direto, sem esperar ENTER
 */
public class Main {

    private static boolean pausar = true;
    private static final Scanner entrada = new Scanner(System.in);

    public static void main(String[] args) {
        int parte = 0; // 0 = todas

        for (String a : args) {
            if (a.equalsIgnoreCase("interativo")) { modoInterativo(); return; }
            if (a.equalsIgnoreCase("--sem-pausa")) pausar = false;
            else if (a.matches("[1-6]")) parte = Integer.parseInt(a);
        }
        // Se não há terminal interativo (ex.: saída redirecionada), não pausa.
        if (System.console() == null) pausar = false;

        if (parte == 0 || parte == 1) parte1Problema();
        if (parte == 0 || parte == 2) parte2AvlResolve();
        if (parte == 0 || parte == 3) parte3QuatroRotacoes();
        if (parte == 0 || parte == 4) parte4Remocao();
        if (parte == 0 || parte == 5) parte5Percursos();
        if (parte == 0 || parte == 6) parte6Batalha();
    }

    // ------------------------------------------------------------------
    // PARTE 1 — O problema: BST comum com dados já ordenados
    // ------------------------------------------------------------------
    private static void parte1Problema() {
        titulo("PARTE 1 - O problema: BST comum recebendo 10, 20, 30, 40, 50");
        ArvoreBST bst = new ArvoreBST();
        for (int v : new int[]{10, 20, 30, 40, 50}) bst.inserir(v);

        System.out.print(bst.desenhar());
        System.out.println();
        System.out.println("   Altura: " + bst.altura() + " níveis para apenas " + bst.tamanho() + " elementos.");
        bst.contem(50);
        System.out.println("   Buscar o 50 custou " + bst.getUltimasComparacoes()
                + " comparações -> virou uma LISTA LIGADA. Busca O(n).");
        pausa();
    }

    // ------------------------------------------------------------------
    // PARTE 2 — A mesma sequência na AVL, passo a passo
    // ------------------------------------------------------------------
    private static void parte2AvlResolve() {
        titulo("PARTE 2 - A mesma sequência na Árvore AVL");
        ArvoreAVL avl = new ArvoreAVL();
        avl.setModoNarrador(true);

        for (int v : new int[]{10, 20, 30, 40, 50}) {
            avl.inserir(v);
            System.out.print(avl.desenhar());
            System.out.println();
        }
        System.out.println("   Altura: " + avl.altura() + " (a BST tinha 5). Rotações feitas: " + avl.getTotalRotacoes());
        System.out.println("   Fatores de balanceamento de cada nó:");
        System.out.print(avl.tabelaFatores());
        System.out.println("   É uma AVL válida? " + simNao(avl.estaBalanceada()));
        pausa();
    }

    // ------------------------------------------------------------------
    // PARTE 3 — Os 4 casos de rotação
    // ------------------------------------------------------------------
    private static void parte3QuatroRotacoes() {
        titulo("PARTE 3 - Os 4 casos de desbalanceamento");
        demoCaso("Caso 1: ESQUERDA-ESQUERDA -> rotação simples à direita", 30, 20, 10);
        demoCaso("Caso 2: DIREITA-DIREITA -> rotação simples à esquerda", 10, 20, 30);
        demoCaso("Caso 3: ESQUERDA-DIREITA -> rotação dupla (esquerda e depois direita)", 30, 10, 20);
        demoCaso("Caso 4: DIREITA-ESQUERDA -> rotação dupla (direita e depois esquerda)", 10, 30, 20);
        pausa();
    }

    private static void demoCaso(String nome, int a, int b, int c) {
        System.out.println("\n * " + nome);
        System.out.println("   Sequência inserida: " + a + ", " + b + ", " + c);

        // Mostra como ficaria SEM balanceamento (BST comum)
        ArvoreBST bst = new ArvoreBST();
        bst.inserir(a); bst.inserir(b); bst.inserir(c);
        System.out.println("   Antes (BST comum, desbalanceada):");
        System.out.print(bst.desenhar());

        // E como a AVL corrige
        ArvoreAVL avl = new ArvoreAVL();
        avl.inserir(a); avl.inserir(b);
        avl.setModoNarrador(true);
        avl.inserir(c);
        System.out.println("   Depois (AVL):");
        System.out.print(avl.desenhar());
    }

    // ------------------------------------------------------------------
    // PARTE 4 — Remoção também pode desbalancear
    // ------------------------------------------------------------------
    private static void parte4Remocao() {
        titulo("PARTE 4 - Remoção (também rebalanceia!)");
        ArvoreAVL avl = new ArvoreAVL();
        for (int v : new int[]{50, 30, 70, 20, 40, 60, 80, 10, 25}) avl.inserir(v);
        System.out.println("   Árvore inicial:");
        System.out.print(avl.desenhar());
        avl.setModoNarrador(true);

        for (int v : new int[]{80, 70, 30}) {
            System.out.println();
            avl.remover(v);
            System.out.print(avl.desenhar());
        }
        System.out.println("\n   É uma AVL válida? " + simNao(avl.estaBalanceada()));
        pausa();
    }

    // ------------------------------------------------------------------
    // PARTE 5 — Percursos
    // ------------------------------------------------------------------
    private static void parte5Percursos() {
        titulo("PARTE 5 - Percursos");
        ArvoreAVL avl = new ArvoreAVL();
        for (int v : new int[]{40, 20, 60, 10, 30, 50, 70}) avl.inserir(v);
        System.out.print(avl.desenhar());
        System.out.println();
        System.out.println("   Em ordem  (esq, raiz, dir): " + avl.emOrdem() + "  <- sai ORDENADO!");
        System.out.println("   Pré-ordem (raiz, esq, dir): " + avl.preOrdem());
        System.out.println("   Pós-ordem (esq, dir, raiz): " + avl.posOrdem());
        System.out.println("   Em nível  (por andares)   : " + avl.emNivel());
        pausa();
    }

    // ------------------------------------------------------------------
    // PARTE 6 — Batalha: BST x AVL com 20.000 números ordenados
    // ------------------------------------------------------------------
    private static void parte6Batalha() {
        final int N = 20_000;
        titulo("PARTE 6 - Batalha: BST x AVL inserindo 1, 2, 3, ..., " + formatar(N));

        ArvoreBST bst = new ArvoreBST();
        long t0 = System.nanoTime();
        for (int i = 1; i <= N; i++) bst.inserir(i);
        long tempoBst = System.nanoTime() - t0;

        ArvoreAVL avl = new ArvoreAVL();
        t0 = System.nanoTime();
        for (int i = 1; i <= N; i++) avl.inserir(i);
        long tempoAvl = System.nanoTime() - t0;

        // Busca pelo pior caso (o último inserido) e por um valor que não existe
        bst.contem(N);      int bstUltimo = bst.getUltimasComparacoes();
        avl.contem(N);      int avlUltimo = avl.getUltimasComparacoes();
        bst.contem(N + 1);  int bstAusente = bst.getUltimasComparacoes();
        avl.contem(N + 1);  int avlAusente = avl.getUltimasComparacoes();

        // Média de comparações buscando todos os valores
        long somaBst = 0, somaAvl = 0;
        for (int i = 1; i <= N; i++) {
            bst.contem(i); somaBst += bst.getUltimasComparacoes();
            avl.contem(i); somaAvl += avl.getUltimasComparacoes();
        }

        double log2 = Math.log(N) / Math.log(2);
        System.out.println();
        System.out.printf("   %-34s %12s %12s%n", "", "BST comum", "AVL");
        System.out.printf("   %-34s %12s %12s%n", "Altura da árvore", formatar(bst.altura()), formatar(avl.altura()));
        System.out.printf("   %-34s %12s %12s%n", "Tempo para inserir tudo",
                String.format("%.1f ms", tempoBst / 1e6), String.format("%.1f ms", tempoAvl / 1e6));
        System.out.printf("   %-34s %12s %12s%n", "Comparações p/ achar " + formatar(N), formatar(bstUltimo), formatar(avlUltimo));
        System.out.printf("   %-34s %12s %12s%n", "Comparações p/ valor inexistente", formatar(bstAusente), formatar(avlAusente));
        System.out.printf("   %-34s %12.1f %12.1f%n", "Média de comparações por busca", (double) somaBst / N, (double) somaAvl / N);
        System.out.println();
        System.out.printf("   log2(%s) ~ %.1f  -> a AVL ficou perto disso (limite teórico: 1,44*log2 n ~ %.1f)%n",
                formatar(N), log2, 1.44 * log2);
        System.out.println("   Rotações feitas pela AVL: " + formatar(avl.getTotalRotacoes()));
        System.out.println("   AVL válida? " + simNao(avl.estaBalanceada()));
        System.out.println("   (Os tempos variam de computador para computador; as alturas e comparações, não.)");
    }

    // ------------------------------------------------------------------
    // Modo interativo — para demonstrar ao vivo no vídeo
    // ------------------------------------------------------------------
    private static void modoInterativo() {
        ArvoreAVL avl = new ArvoreAVL();
        avl.setModoNarrador(true);
        System.out.println("=== Árvore AVL - modo interativo ===");
        ajuda();

        while (true) {
            System.out.print("\navl> ");
            if (!entrada.hasNextLine()) break;
            String[] p = entrada.nextLine().trim().split("\\s+");
            if (p.length == 0 || p[0].isEmpty()) continue;
            String cmd = p[0].toLowerCase();

            try {
                switch (cmd) {
                    case "i": // aceita vários: i 10 20 30
                        for (int k = 1; k < p.length; k++) avl.inserir(Integer.parseInt(p[k]));
                        System.out.print(avl.desenhar());
                        break;
                    case "r":
                        for (int k = 1; k < p.length; k++) avl.remover(Integer.parseInt(p[k]));
                        System.out.print(avl.desenhar());
                        break;
                    case "b":
                        int v = Integer.parseInt(p[1]);
                        boolean achou = avl.contem(v);
                        System.out.println("   " + v + (achou ? " ENCONTRADO" : " NÃO encontrado")
                                + " em " + avl.getUltimasComparacoes() + " comparação(ões)");
                        break;
                    case "t":
                        System.out.print(avl.tabelaFatores());
                        break;
                    case "p":
                        System.out.println("   Em ordem : " + avl.emOrdem());
                        System.out.println("   Pré-ordem: " + avl.preOrdem());
                        System.out.println("   Pós-ordem: " + avl.posOrdem());
                        System.out.println("   Em nível : " + avl.emNivel());
                        break;
                    case "d":
                        System.out.print(avl.desenhar());
                        System.out.println("   tamanho=" + avl.tamanho() + "  altura=" + avl.altura()
                                + "  rotações=" + avl.getTotalRotacoes() + "  válida=" + simNao(avl.estaBalanceada()));
                        break;
                    case "l":
                        avl = new ArvoreAVL();
                        avl.setModoNarrador(true);
                        System.out.println("   Árvore limpa.");
                        break;
                    case "s":
                        System.out.println("Até mais!");
                        return;
                    default:
                        ajuda();
                }
            } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                System.out.println("   Comando inválido. Exemplo: i 10 20 30");
            }
        }
    }

    private static void ajuda() {
        System.out.println("Comandos: i <valores> (inserir) | r <valores> (remover) | b <valor> (buscar)");
        System.out.println("          d (desenhar) | t (tabela de FB) | p (percursos) | l (limpar) | s (sair)");
    }

    // ------------------------------------------------------------------
    // Auxiliares de formatação
    // ------------------------------------------------------------------
    private static void titulo(String t) {
        System.out.println();
        System.out.println("====================================================================");
        System.out.println(" " + t);
        System.out.println("====================================================================");
    }

    private static void pausa() {
        if (!pausar) return;
        System.out.print("\n   [ENTER para continuar]");
        entrada.nextLine();
    }

    private static String simNao(boolean b) { return b ? "SIM [OK]" : "NÃO [X]"; }

    private static String formatar(long n) { return String.format("%,d", n).replace(',', '.'); }
}
