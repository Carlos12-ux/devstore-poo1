package br.com.devstore.exception;

/**
 * RF10 - Lançada quando se tenta vender mais unidades do que existem
 * em estoque. Exceção checada (estende Exception).
 */
public class EstoqueEsgotadoException extends Exception {

    private static final long serialVersionUID = 1L;

    private final int quantidadeDisponivel;
    private final int quantidadeSolicitada;

    public EstoqueEsgotadoException(String nomeProduto, int disponivel, int solicitado) {
        // Montamos a mensagem aqui para que todo lugar que capture a
        // exceção mostre o mesmo texto claro ao usuário.
        super(String.format("Estoque insuficiente para '%s': solicitado %d, disponível %d.",
                nomeProduto, solicitado, disponivel));
        this.quantidadeDisponivel = disponivel;
        this.quantidadeSolicitada = solicitado;
    }

    public int getQuantidadeDisponivel() {
        return quantidadeDisponivel;
    }

    public int getQuantidadeSolicitada() {
        return quantidadeSolicitada;
    }
}
