package br.com.devstore.model;

import br.com.devstore.interfaces.Promocional;

/**
 * RF03 / RF07 / RF08 - Peça de vestuário.
 *
 * Herda de Produto (extends) E implementa Promocional (implements).
 * Em Java uma classe só pode estender UMA classe, mas pode implementar
 * VÁRIAS interfaces. Como Produto já implementa Vendavel, Vestuario é
 * ao mesmo tempo Produto, Vendavel e Promocional.
 *
 * Regra de preço: preço base - desconto promocional (%).
 */
public class Vestuario extends Produto implements Promocional {

    private static final String[] TAMANHOS_VALIDOS = {"PP", "P", "M", "G", "GG"};

    private String tamanho;
    private String material;
    private double descontoPromocional; // em %, de 0 até DESCONTO_MAXIMO

    public Vestuario(int codigo, String nome, double precoBase, int quantidade,
                     String tamanho, String material, double descontoPromocional) {
        super(codigo, nome, precoBase, quantidade);
        setTamanho(tamanho);
        setMaterial(material);
        setDescontoPromocional(descontoPromocional);
    }

    @Override
    public String getTipo() {
        return "VESTUARIO";
    }

    public double getValorDesconto() {
        return getPrecoBase() * descontoPromocional / 100.0;
    }

    /** RF07 - Versão do Vestuario do cálculo polimórfico. */
    @Override
    public double calcularPrecoFinal() {
        return getPrecoBase() - getValorDesconto();
    }

    /**
     * RF08 - Implementação do contrato Promocional.
     *
     * O cupom SOMA ao desconto atual, mas o total nunca passa de
     * DESCONTO_MAXIMO (70%), para a loja não vender com prejuízo.
     * Ex.: desconto atual 10% + cupom 15% = 25%.
     *      desconto atual 60% + cupom 20% = 70% (limitado).
     */
    @Override
    public void aplicarCupomDesconto(double percentual) {
        if (percentual <= 0 || percentual > 100 || Double.isNaN(percentual)) {
            throw new IllegalArgumentException("O cupom deve ser maior que 0% e no máximo 100%.");
        }
        double novoDesconto = Math.min(descontoPromocional + percentual, DESCONTO_MAXIMO);
        setDescontoPromocional(novoDesconto);
    }

    /** Método EXCLUSIVO desta subclasse (usado no exemplo de downcasting). */
    public boolean isEmPromocao() {
        return descontoPromocional > 0;
    }

    @Override
    public String gerarNotaFiscal() {
        return montarCabecalhoNota()
                + String.format("Tamanho....: %s%n", tamanho)
                + String.format("Material...: %s%n", material)
                + String.format("Desconto %.1f%%: - R$ %.2f%n", descontoPromocional, getValorDesconto())
                + String.format("PREÇO FINAL: R$ %.2f%n", calcularPrecoFinal())
                + "============================================";
    }

    public String getTamanho() {
        return tamanho;
    }

    public final void setTamanho(String tamanho) {
        if (tamanho == null) {
            throw new IllegalArgumentException("Informe o tamanho.");
        }
        String t = tamanho.trim().toUpperCase();
        for (String valido : TAMANHOS_VALIDOS) {
            if (valido.equals(t)) {
                this.tamanho = t;
                return; // encontrou um tamanho válido: sai do método
            }
        }
        throw new IllegalArgumentException("Tamanho inválido. Use PP, P, M, G ou GG.");
    }

    public String getMaterial() {
        return material;
    }

    public final void setMaterial(String material) {
        if (material == null || material.trim().isEmpty()) {
            throw new IllegalArgumentException("O material não pode ser vazio.");
        }
        this.material = material.trim();
    }

    public double getDescontoPromocional() {
        return descontoPromocional;
    }

    public final void setDescontoPromocional(double descontoPromocional) {
        if (descontoPromocional < 0 || descontoPromocional > DESCONTO_MAXIMO
                || Double.isNaN(descontoPromocional)) {
            throw new IllegalArgumentException(
                    "O desconto deve estar entre 0% e " + DESCONTO_MAXIMO + "%.");
        }
        this.descontoPromocional = descontoPromocional;
    }
}
