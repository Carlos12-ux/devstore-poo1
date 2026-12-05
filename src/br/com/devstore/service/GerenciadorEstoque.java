package br.com.devstore.service;

import br.com.devstore.exception.CodigoInvalidoException;
import br.com.devstore.exception.EstoqueEsgotadoException;
import br.com.devstore.model.Produto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * RF04 / RF05 / RF09 - Controla o estoque da DevStore.
 *
 * Histórico (Módulos 1 e 6): a primeira versão usava um vetor fixo
 * (Produto[] com contador de posições ocupadas). No Módulo 6 ele foi
 * substituído por ArrayList<Produto>, que cresce sozinho, eliminando o
 * limite de capacidade e a necessidade de "empurrar" elementos ao remover.
 *
 *   Vetor:     produtos[total++] = p;      ->  ArrayList: produtos.add(p);
 *   Vetor:     total                       ->  ArrayList: produtos.size();
 *   Vetor:     deslocar itens p/ remover   ->  ArrayList: produtos.remove(p);
 *
 * Esta classe isola as coleções da interface com o usuário: o main nunca
 * mexe na lista diretamente, só chama os métodos daqui.
 */
public class GerenciadorEstoque {

    private final ArrayList<Produto> produtos;
    private final GalpaoEstoque galpao;

    public GerenciadorEstoque(int corredores, int prateleiras) {
        this.produtos = new ArrayList<>(); // "<>" (diamond): o Java deduz o tipo <Produto>
        this.galpao = new GalpaoEstoque(corredores, prateleiras);
    }

    // ------------------------------------------------------------------
    // Cadastro, busca, remoção e contagem
    // ------------------------------------------------------------------

    /**
     * Cadastra um produto.
     *
     * @throws CodigoInvalidoException se o código já estiver em uso
     */
    public void cadastrarProduto(Produto p) throws CodigoInvalidoException {
        if (p == null) {
            throw new IllegalArgumentException("Produto nulo.");
        }
        if (procurar(p.getCodigo()) != null) {
            throw new CodigoInvalidoException(p.getCodigo(),
                    "Já existe um produto cadastrado com o código " + p.getCodigo() + ".");
        }
        produtos.add(p);
    }

    /**
     * Varredura (busca) LINEAR: olha os produtos um a um, do início ao fim,
     * até achar o código. Retorna null se não achar (uso interno).
     */
    private Produto procurar(int codigo) {
        for (Produto p : produtos) {
            if (p.getCodigo() == codigo) {
                return p;
            }
        }
        return null;
    }

    /**
     * Módulo 1 / 7 - Busca por código.
     * Em vez de devolver null (que pode causar NullPointerException em quem
     * chamou), lança uma exceção com mensagem clara.
     *
     * @throws CodigoInvalidoException se o código não existir
     */
    public Produto buscarProdutoPorCodigo(int codigo) throws CodigoInvalidoException {
        Produto p = procurar(codigo);
        if (p == null) {
            throw new CodigoInvalidoException(codigo,
                    "Nenhum produto encontrado com o código " + codigo + ".");
        }
        return p;
    }

    /**
     * Módulo 6 - Remove pelo código. Também libera a posição no galpão,
     * senão a matriz continuaria apontando para um produto que não existe mais.
     */
    public Produto removerProdutoPorCodigo(int codigo) throws CodigoInvalidoException {
        Produto p = buscarProdutoPorCodigo(codigo); // já lança exceção se não existir
        // Atenção: produtos.remove(p) remove o OBJETO. Se passássemos um int
        // (produtos.remove(codigo)), o Java removeria pelo ÍNDICE — outro método!
        produtos.remove(p);
        galpao.liberarProduto(codigo);
        return p;
    }

    public int getQuantidadeProdutos() {
        return produtos.size();
    }

    /**
     * Devolve uma visão SOMENTE LEITURA da lista. Quem chamar pode percorrer,
     * mas um add/remove lançará UnsupportedOperationException. Assim ninguém
     * altera o estoque "por fora", sem passar pelas validações desta classe
     * (encapsulamento também vale para coleções!).
     */
    public List<Produto> getProdutos() {
        return Collections.unmodifiableList(produtos);
    }

    /** Copia a lista para um vetor Produto[] (usado na ordenação e no Módulo 4). */
    public Produto[] getProdutosComoVetor() {
        // toArray(new Produto[0]) cria um vetor do tamanho certo e do tipo certo.
        return produtos.toArray(new Produto[0]);
    }

    // ------------------------------------------------------------------
    // Vendas
    // ------------------------------------------------------------------

    /**
     * Vende unidades de um produto e devolve o valor total da venda.
     * Pode lançar as DUAS exceções personalizadas.
     */
    public double venderProduto(int codigo, int quantidade)
            throws CodigoInvalidoException, EstoqueEsgotadoException {
        Produto p = buscarProdutoPorCodigo(codigo);
        p.vender(quantidade);
        return p.calcularPrecoFinal() * quantidade;
    }

    /** Valor total do estoque (preço final x quantidade de cada produto). */
    public double calcularValorTotalEstoque() {
        double total = 0;
        for (Produto p : produtos) {
            total += p.calcularPrecoFinal() * p.getQuantidade(); // polimorfismo
        }
        return total;
    }

    // ------------------------------------------------------------------
    // Ordenação (Módulo 3)
    // ------------------------------------------------------------------

    /*
     * Os algoritmos do OrdenadorEstoque trabalham com VETOR (requisito do
     * Módulo 3). Então: 1) copiamos a lista para um vetor, 2) ordenamos o
     * vetor, 3) recolocamos os itens na lista já na nova ordem.
     */
    public void ordenarPorPreco() {
        Produto[] vetor = getProdutosComoVetor();
        OrdenadorEstoque.ordenarEstoquePorPreco(vetor);
        substituirConteudo(vetor);
    }

    public void ordenarPorNome() {
        Produto[] vetor = getProdutosComoVetor();
        OrdenadorEstoque.ordenarEstoquePorNome(vetor);
        substituirConteudo(vetor);
    }

    private void substituirConteudo(Produto[] vetor) {
        produtos.clear();
        Collections.addAll(produtos, vetor);
    }

    // ------------------------------------------------------------------
    // Galpão (Módulo 2)
    // ------------------------------------------------------------------

    /** Índices de corredor/prateleira começando em 0. */
    public boolean alocarNoGalpao(int codigo, int corredor, int prateleira)
            throws CodigoInvalidoException {
        Produto p = buscarProdutoPorCodigo(codigo);
        return galpao.alocarProduto(p, corredor, prateleira);
    }

    /** @return {corredor, prateleira} em base 0, ou null se não estiver alocado */
    public int[] localizarNoGalpao(int codigo) {
        return galpao.localizarProduto(codigo);
    }

    public GalpaoEstoque getGalpao() {
        return galpao;
    }
}
