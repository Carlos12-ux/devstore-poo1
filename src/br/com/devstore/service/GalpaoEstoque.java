package br.com.devstore.service;

import br.com.devstore.model.Produto;

/**
 * RF05 / Módulo 2 - Mapa físico do galpão usando uma MATRIZ 2D.
 *
 * Pense na matriz como uma tabela:
 *   - a LINHA é o corredor       -> posicoes[corredor]
 *   - a COLUNA é a prateleira    -> posicoes[corredor][prateleira]
 * Uma posição com null está LIVRE; com um Produto está OCUPADA.
 *
 * IMPORTANTE: internamente os índices começam em 0 (padrão do Java).
 * Para o usuário mostramos a partir de 1 (Corredor 1, Prateleira 1).
 * A conversão (+1 / -1) é feita somente na exibição e no menu.
 */
public class GalpaoEstoque {

    public static final String LIVRE = "[LIVRE]";
    public static final String OCUPADO = "[OCUPADO]";

    private final Produto[][] posicoes;

    public GalpaoEstoque(int corredores, int prateleiras) {
        if (corredores <= 0 || prateleiras <= 0) {
            throw new IllegalArgumentException("O galpão precisa ter ao menos 1 corredor e 1 prateleira.");
        }
        // Cria a matriz; o Java preenche tudo com null (todas as posições livres).
        this.posicoes = new Produto[corredores][prateleiras];
    }

    public int getQtdCorredores() {
        return posicoes.length;            // número de linhas
    }

    public int getQtdPrateleiras() {
        return posicoes[0].length;         // número de colunas (todas as linhas têm o mesmo tamanho)
    }

    /** Evita ArrayIndexOutOfBoundsException validando os índices antes de usar. */
    private void validarPosicao(int corredor, int prateleira) {
        if (corredor < 0 || corredor >= getQtdCorredores()
                || prateleira < 0 || prateleira >= getQtdPrateleiras()) {
            throw new IllegalArgumentException(String.format(
                    "Posição inexistente. Corredores: 1 a %d | Prateleiras: 1 a %d.",
                    getQtdCorredores(), getQtdPrateleiras()));
        }
    }

    /**
     * Aloca um produto em uma posição (índices começando em 0).
     *
     * @return true se alocou; false se a posição já estava ocupada por OUTRO produto
     */
    public boolean alocarProduto(Produto p, int corredor, int prateleira) {
        if (p == null) {
            throw new IllegalArgumentException("Produto nulo.");
        }
        validarPosicao(corredor, prateleira);

        Produto ocupante = posicoes[corredor][prateleira];
        if (ocupante == p) {
            return true;  // já está exatamente ali, nada a fazer
        }
        if (ocupante != null) {
            return false; // posição ocupada por outro produto
        }

        // Um produto fica em um único lugar: se já estava alocado em outra
        // posição, liberamos a antiga antes (é uma "mudança de lugar").
        liberarProduto(p.getCodigo());
        posicoes[corredor][prateleira] = p;
        return true;
    }

    /**
     * Procura o produto percorrendo a matriz com dois laços aninhados:
     * o externo anda pelos corredores (linhas) e o interno pelas
     * prateleiras (colunas) de cada corredor.
     *
     * @return {corredor, prateleira} (base 0) ou null se não estiver no galpão
     */
    public int[] localizarProduto(int codigo) {
        for (int c = 0; c < posicoes.length; c++) {
            for (int p = 0; p < posicoes[c].length; p++) {
                if (posicoes[c][p] != null && posicoes[c][p].getCodigo() == codigo) {
                    return new int[]{c, p};
                }
            }
        }
        return null;
    }

    /** Remove o produto do galpão (ex.: quando ele é excluído do estoque). */
    public boolean liberarProduto(int codigo) {
        int[] pos = localizarProduto(codigo);
        if (pos == null) {
            return false;
        }
        posicoes[pos[0]][pos[1]] = null;
        return true;
    }

    public int contarPosicoesLivres() {
        int livres = 0;
        for (Produto[] corredor : posicoes) {      // for-each na matriz: cada item é uma LINHA (vetor)
            for (Produto item : corredor) {        // for-each na linha: cada item é uma CÉLULA
                if (item == null) {
                    livres++;
                }
            }
        }
        return livres;
    }

    /** Módulo 2 - Imprime o mapa do galpão no console. */
    public void exibirMapaGalpao() {
        System.out.println("\n================ MAPA DO GALPÃO ================");

        // Cabeçalho com o número de cada prateleira
        System.out.print("            ");
        for (int p = 0; p < getQtdPrateleiras(); p++) {
            System.out.printf("%-11s", "Prat. " + (p + 1));
        }
        System.out.println();

        // Uma linha impressa para cada corredor
        for (int c = 0; c < posicoes.length; c++) {
            System.out.printf("Corredor %-2d ", c + 1);
            for (int p = 0; p < posicoes[c].length; p++) {
                System.out.printf("%-11s", posicoes[c][p] == null ? LIVRE : OCUPADO);
            }
            System.out.println();
        }

        // Legenda: quem está em cada posição ocupada
        System.out.println("\nPosições ocupadas:");
        boolean algum = false;
        for (int c = 0; c < posicoes.length; c++) {
            for (int p = 0; p < posicoes[c].length; p++) {
                if (posicoes[c][p] != null) {
                    algum = true;
                    System.out.printf("  C%d-P%d -> #%d %s%n", c + 1, p + 1,
                            posicoes[c][p].getCodigo(), posicoes[c][p].getNome());
                }
            }
        }
        if (!algum) {
            System.out.println("  (nenhuma)");
        }
        System.out.printf("Livres: %d de %d posições.%n", contarPosicoesLivres(),
                getQtdCorredores() * getQtdPrateleiras());
    }
}
