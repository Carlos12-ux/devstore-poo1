package br.com.devstore.interfaces;

/**
 * RF08 - Contrato de promoção.
 *
 * Só os produtos que aceitam cupom implementam esta interface (na DevStore,
 * apenas Vestuario). No main usamos "instanceof Promocional" para descobrir,
 * em tempo de execução, se um produto aceita ou não o cupom.
 */
public interface Promocional {

    /*
     * Atributos declarados em interface são AUTOMATICAMENTE
     * "public static final" (constantes), mesmo sem escrever essas palavras.
     */
    double DESCONTO_MAXIMO = 70.0;

    /**
     * Aplica um cupom de desconto percentual (ex: 10 = 10%).
     *
     * @throws IllegalArgumentException se o percentual for inválido
     */
    void aplicarCupomDesconto(double percentual);
}
