import java.util.List;
import java.util.Random;
import java.util.TreeSet;

/**
 * Testes automáticos da Árvore AVL (sem bibliotecas externas).
 *
 * Estratégia: fazemos milhares de operações aleatórias na nossa AVL e,
 * em paralelo, no TreeSet do Java (que é uma Árvore Vermelho-Preto já testada).
 * Depois de cada lote, conferimos que as duas guardam exatamente os mesmos
 * valores e que a nossa continua sendo uma AVL válida.
 *
 * Rodar: java -cp bin TesteAVL
 */
public class TesteAVL {

    private static int passou = 0, falhou = 0;

    public static void main(String[] args) {
        System.out.println("=== Testes da Árvore AVL ===\n");

        testeArvoreVazia();
        testeQuatroRotacoes();
        testeInsercaoOrdenada();
        testeDuplicatas();
        testeRemocaoTresCasos();
        testeAleatorioContraTreeSet();

        System.out.println("\nResultado: " + passou + " passaram, " + falhou + " falharam.");
        if (falhou > 0) System.exit(1);
    }

    private static void testeArvoreVazia() {
        ArvoreAVL a = new ArvoreAVL();
        verificar("Árvore vazia: altura 0", a.altura() == 0);
        verificar("Árvore vazia: buscar retorna false", !a.contem(42));
        verificar("Árvore vazia: remover retorna false", !a.remover(42));
    }

    private static void testeQuatroRotacoes() {
        int[][] casos = {{30, 20, 10}, {10, 20, 30}, {30, 10, 20}, {10, 30, 20}};
        String[] nomes = {"Esquerda-Esquerda", "Direita-Direita", "Esquerda-Direita", "Direita-Esquerda"};
        for (int i = 0; i < casos.length; i++) {
            ArvoreAVL a = new ArvoreAVL();
            for (int v : casos[i]) a.inserir(v);
            // Em todos os 4 casos, o 20 deve virar a raiz e a altura deve ser 2
            boolean ok = a.altura() == 2 && a.emNivel().get(0) == 20 && a.estaBalanceada();
            verificar("Caso " + nomes[i] + ": raiz vira 20 e altura 2", ok);
        }
    }

    private static void testeInsercaoOrdenada() {
        ArvoreAVL a = new ArvoreAVL();
        for (int i = 1; i <= 1023; i++) a.inserir(i);
        // 1023 = 2^10 - 1 -> árvore perfeita de altura 10
        verificar("1..1023 ordenados -> altura 10 (árvore perfeita)", a.altura() == 10);
        verificar("1..1023 ordenados -> AVL válida", a.estaBalanceada());
    }

    private static void testeDuplicatas() {
        ArvoreAVL a = new ArvoreAVL();
        a.inserir(5);
        verificar("Inserir duplicata retorna false", !a.inserir(5));
        verificar("Duplicata não aumenta o tamanho", a.tamanho() == 1);
    }

    private static void testeRemocaoTresCasos() {
        ArvoreAVL a = new ArvoreAVL();
        for (int v : new int[]{50, 30, 70, 20, 40, 60, 80}) a.inserir(v);
        a.remover(20); // folha
        verificar("Remover folha (20)", !a.contem(20) && a.estaBalanceada());
        a.inserir(65);
        a.remover(60); // um filho
        verificar("Remover nó com um filho (60)", !a.contem(60) && a.contem(65) && a.estaBalanceada());
        a.remover(50); // dois filhos (a raiz)
        verificar("Remover nó com dois filhos (50, a raiz)", !a.contem(50) && a.estaBalanceada());
        verificar("Em ordem continua ordenado", a.emOrdem().equals(List.of(30, 40, 65, 70, 80)));
    }

    private static void testeAleatorioContraTreeSet() {
        Random rnd = new Random(2026); // semente fixa: o teste é sempre o mesmo
        ArvoreAVL avl = new ArvoreAVL();
        TreeSet<Integer> referencia = new TreeSet<>();
        boolean tudoOk = true;

        for (int op = 1; op <= 100_000; op++) {
            int v = rnd.nextInt(5_000);
            if (rnd.nextInt(3) == 0) {
                if (avl.remover(v) != referencia.remove(v)) tudoOk = false;
            } else {
                if (avl.inserir(v) != referencia.add(v)) tudoOk = false;
            }
            if (op % 10_000 == 0) {
                boolean mesmoConteudo = avl.emOrdem().equals(List.copyOf(referencia));
                if (!mesmoConteudo || !avl.estaBalanceada() || avl.tamanho() != referencia.size()) tudoOk = false;
            }
        }
        double limite = 1.44 * Math.log(avl.tamanho() + 2) / Math.log(2);
        verificar("100.000 operações aleatórias batem com o TreeSet do Java", tudoOk);
        verificar("Altura final (" + avl.altura() + ") respeita o limite 1,44*log2(n) ~ "
                + String.format("%.1f", limite), avl.altura() <= limite);
    }

    private static void verificar(String descricao, boolean condicao) {
        if (condicao) { passou++; System.out.println("  [OK] " + descricao); }
        else          { falhou++; System.out.println("  [X] FALHOU: " + descricao); }
    }
}
