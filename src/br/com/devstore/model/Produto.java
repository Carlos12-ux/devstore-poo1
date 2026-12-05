package br.com.devstore.model;

import br.com.devstore.exception.EstoqueEsgotadoException;
import br.com.devstore.interfaces.Vendavel;

/**
 * RF01 / RF07 / RF08 - Superclasse de todos os itens do catálogo.
 *
 * É ABSTRATA (Módulo 5): não faz sentido existir um "produto genérico";
 * todo produto real é um Eletronico ou um Vestuario. Por isso
 * "new Produto(...)" não compila.
 *
 * Implementa Vendavel, mas NÃO implementa os métodos da interface:
 * uma classe abstrata pode "passar a obrigação" para as subclasses
 * concretas, que são forçadas pelo compilador a implementá-los.
 */
public abstract class Produto implements Vendavel {

    // RNF01 - todos os atributos são private; acesso só via getters/setters.
    private int codigo;
    private String nome;
    private double precoBase;
    private int quantidade;

    /*
     * Construtor "protected": só as subclasses (e o próprio pacote) o enxergam.
     * Note que ele chama os SETTERS em vez de atribuir direto nos campos;
     * assim as validações valem também na criação do objeto.
     *
     * Por isso os setters são "final": se uma subclasse pudesse sobrescrever
     * um setter, ele rodaria ANTES de a subclasse terminar de ser construída
     * (seus atributos ainda estariam vazios) — um bug difícil de achar.
     */
    protected Produto(int codigo, String nome, double precoBase, int quantidade) {
        setCodigo(codigo);
        setNome(nome);
        setPrecoBase(precoBase);
        setQuantidade(quantidade);
    }

    // ------------------------------------------------------------------
    // Métodos abstratos: cada subclasse DEVE implementar (polimorfismo).
    // ------------------------------------------------------------------

    /** Ex.: "ELETRONICO" ou "VESTUARIO". Usado em listagens e no arquivo. */
    public abstract String getTipo();

    /**
     * Redeclarado aqui apenas para documentar: o cálculo é polimórfico (RF07).
     * Quando fazemos produto.calcularPrecoFinal() com uma referência do tipo
     * Produto, a JVM decide EM TEMPO DE EXECUÇÃO qual versão rodar
     * (a de Eletronico ou a de Vestuario), conforme o objeto real.
     * Isso se chama "ligação dinâmica" (dynamic binding).
     */
    @Override
    public abstract double calcularPrecoFinal();

    // ------------------------------------------------------------------
    // Regras de negócio comuns
    // ------------------------------------------------------------------

    /**
     * Baixa unidades do estoque.
     *
     * @throws EstoqueEsgotadoException se não houver unidades suficientes
     */
    public void vender(int qtd) throws EstoqueEsgotadoException {
        if (qtd <= 0) {
            throw new IllegalArgumentException("A quantidade vendida deve ser maior que zero.");
        }
        if (qtd > quantidade) {
            throw new EstoqueEsgotadoException(nome, quantidade, qtd);
        }
        quantidade -= qtd;
    }

    /**
     * Cabeçalho comum das notas fiscais. É "protected" para ser reaproveitado
     * pelas subclasses dentro de gerarNotaFiscal(), evitando código repetido.
     */
    protected String montarCabecalhoNota() {
        return "========== NOTA FISCAL - DEVSTORE ==========\n"
                + String.format("Código.....: %d%n", codigo)
                + String.format("Produto....: %s (%s)%n", nome, getTipo())
                + String.format("Preço base.: R$ %.2f%n", precoBase);
    }

    // ------------------------------------------------------------------
    // Getters e setters com validação (RNF01)
    // ------------------------------------------------------------------

    public int getCodigo() {
        return codigo;
    }

    public final void setCodigo(int codigo) {
        if (codigo <= 0) {
            throw new IllegalArgumentException("O código deve ser um número positivo.");
        }
        this.codigo = codigo;
    }

    public String getNome() {
        return nome;
    }

    public final void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do produto não pode ser vazio.");
        }
        this.nome = nome.trim();
    }

    public double getPrecoBase() {
        return precoBase;
    }

    public final void setPrecoBase(double precoBase) {
        // Cuidado: NaN (Not a Number) NÃO é "<= 0" (qualquer comparação com NaN
        // dá false), por isso ele precisa ser verificado separadamente.
        if (precoBase <= 0 || Double.isNaN(precoBase) || Double.isInfinite(precoBase)) {
            throw new IllegalArgumentException("O preço base deve ser maior que zero.");
        }
        this.precoBase = precoBase;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public final void setQuantidade(int quantidade) {
        if (quantidade < 0) {
            throw new IllegalArgumentException("A quantidade não pode ser negativa.");
        }
        this.quantidade = quantidade;
    }

    @Override
    public String toString() {
        // %-12s = texto alinhado à esquerda ocupando 12 colunas (tabela alinhada)
        return String.format("#%-5d %-11s %-28s Base: R$ %9.2f | Final: R$ %9.2f | Qtd: %d",
                codigo, getTipo(), nome, precoBase, calcularPrecoFinal(), quantidade);
    }
}
