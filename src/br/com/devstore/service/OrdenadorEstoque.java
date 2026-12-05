package br.com.devstore.service;

import br.com.devstore.model.Produto;

/**
 * RF06 / Módulo 3 - Algoritmos clássicos de ordenação sobre VETOR (Produto[]).
 *
 * A classe é "final" e tem construtor privado porque só possui métodos
 * static (classe utilitária): não faz sentido criar objetos dela.
 */
public final class OrdenadorEstoque {

    private OrdenadorEstoque() {
    }

    /**
     * BUBBLE SORT - ordena pelo preço FINAL (preço de venda), crescente.
     *
     * Ideia: percorre o vetor comparando vizinhos (j e j+1) e troca quando
     * estão fora de ordem. A cada passada completa, o MAIOR elemento que
     * restava "borbulha" até o fim do vetor, por isso o laço interno vai
     * só até (n - 1 - i): as últimas i posições já estão ordenadas.
     *
     * Otimização: se uma passada inteira não fizer nenhuma troca, o vetor
     * já está ordenado e podemos parar antes (variável "trocou").
     *
     * Observação: calcularPrecoFinal() é polimórfico, então um Eletronico
     * é comparado pelo preço com imposto e um Vestuario pelo preço com desconto.
     */
    public static void ordenarEstoquePorPreco(Produto[] vetor) {
        if (vetor == null) {
            return;
        }
        int n = vetor.length;
        for (int i = 0; i < n - 1; i++) {
            boolean trocou = false;
            for (int j = 0; j < n - 1 - i; j++) {
                if (vetor[j].calcularPrecoFinal() > vetor[j + 1].calcularPrecoFinal()) {
                    // Troca clássica com variável auxiliar
                    Produto aux = vetor[j];
                    vetor[j] = vetor[j + 1];
                    vetor[j + 1] = aux;
                    trocou = true;
                }
            }
            if (!trocou) {
                break; // nenhuma troca nesta passada = já está ordenado
            }
        }
    }

    /**
     * SELECTION SORT - ordena pelo nome, em ordem alfabética.
     *
     * Ideia: para cada posição i, procura o MENOR nome no restante do vetor
     * (de i até o fim) e o coloca na posição i com UMA única troca.
     * Diferente do Bubble, faz no máximo n-1 trocas.
     *
     * compareToIgnoreCase devolve:
     *   número negativo -> o primeiro nome vem ANTES no alfabeto
     *   zero            -> nomes iguais (ignorando maiúsc./minúsc.)
     *   número positivo -> o primeiro nome vem DEPOIS
     */
    public static void ordenarEstoquePorNome(Produto[] vetor) {
        if (vetor == null) {
            return;
        }
        int n = vetor.length;
        for (int i = 0; i < n - 1; i++) {
            int indiceMenor = i;
            for (int j = i + 1; j < n; j++) {
                if (vetor[j].getNome().compareToIgnoreCase(vetor[indiceMenor].getNome()) < 0) {
                    indiceMenor = j;
                }
            }
            if (indiceMenor != i) {
                Produto aux = vetor[i];
                vetor[i] = vetor[indiceMenor];
                vetor[indiceMenor] = aux;
            }
        }
    }

    /** Módulo 3 - Exibe o vetor (usado para mostrar "antes" e "depois"). */
    public static void imprimirVetor(String titulo, Produto[] vetor) {
        System.out.println("\n--- " + titulo + " ---");
        if (vetor == null || vetor.length == 0) {
            System.out.println("(estoque vazio)");
            return;
        }
        for (int i = 0; i < vetor.length; i++) {
            System.out.printf("[%d] %s%n", i, vetor[i]);
        }
    }
}
