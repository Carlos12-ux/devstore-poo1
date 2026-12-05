package br.com.devstore.exception;

/**
 * RF10 - Lançada quando um código de produto é inválido:
 * inexistente na busca, negativo/zero ou duplicado no cadastro.
 *
 * Estende Exception (e NÃO RuntimeException), portanto é uma exceção
 * CHECADA: o compilador obriga quem chama o método a tratar (try-catch)
 * ou a repassar (throws). Isso garante que ninguém "esqueça" o erro.
 */
public class CodigoInvalidoException extends Exception {

    // Exception implementa Serializable; o serialVersionUID evita um warning.
    private static final long serialVersionUID = 1L;

    private final int codigo;

    public CodigoInvalidoException(int codigo, String mensagem) {
        super(mensagem); // a mensagem fica disponível em getMessage()
        this.codigo = codigo;
    }

    public int getCodigo() {
        return codigo;
    }
}
