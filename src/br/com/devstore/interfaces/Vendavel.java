package br.com.devstore.interfaces;

/**
 * RF08 - Contrato de venda.
 *
 * Qualquer classe que possa ser vendida pela DevStore deve saber
 * calcular o seu preço final e emitir uma nota fiscal.
 *
 * Por que interface e não só herança? Porque no futuro uma classe que NÃO
 * herda de Produto (ex: um "Servico" de instalação) também poderia ser
 * vendável, bastando implementar este contrato.
 */
public interface Vendavel {

    /** Calcula o preço de venda final (com impostos, descontos etc.). */
    double calcularPrecoFinal();

    /** Gera o texto da nota fiscal do item. */
    String gerarNotaFiscal();
}
