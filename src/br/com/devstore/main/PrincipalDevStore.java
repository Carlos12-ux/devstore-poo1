package br.com.devstore.main;

import br.com.devstore.exception.CodigoInvalidoException;
import br.com.devstore.exception.EstoqueEsgotadoException;
import br.com.devstore.interfaces.Promocional;
import br.com.devstore.model.Eletronico;
import br.com.devstore.model.Produto;
import br.com.devstore.model.Vestuario;
import br.com.devstore.repository.PersistenciaArquivo;
import br.com.devstore.service.GerenciadorEstoque;
import br.com.devstore.service.OrdenadorEstoque;

import java.io.IOException;
import java.util.Scanner;

/**
 * RF12 - Único ponto de entrada (main) do sistema DevStore.
 *
 * Esta classe só cuida da CONVERSA com o usuário (ler e mostrar dados).
 * Regras de negócio ficam em model/service; arquivo fica em repository.
 *
 * RNF04 - Robustez: toda leitura de número passa por lerInt/lerDouble, que
 * leem a linha inteira como texto e convertem dentro de um try-catch.
 * Assim, se o usuário digitar "abc" onde se espera um número, o sistema
 * avisa e pergunta de novo, em vez de encerrar com NumberFormatException
 * ou InputMismatchException.
 */
public class PrincipalDevStore {

    private static final int CORREDORES = 5;
    private static final int PRATELEIRAS = 4;

    private static final Scanner sc = new Scanner(System.in);
    private static final GerenciadorEstoque gerenciador = new GerenciadorEstoque(CORREDORES, PRATELEIRAS);
    private static final PersistenciaArquivo persistencia = new PersistenciaArquivo();

    public static void main(String[] args) {
        System.out.println("=============================================");
        System.out.println("   DEVSTORE - Gestão de Estoque e Vendas");
        System.out.println("=============================================");

        carregarDadosIniciais();

        int opcao;
        do {
            exibirMenu();
            opcao = lerInt("Escolha uma opção: ");

            /*
             * "Rede de segurança" final: se algum erro inesperado escapar dos
             * tratamentos específicos, ele é mostrado e o menu continua,
             * em vez de o programa fechar abruptamente.
             */
            try {
                switch (opcao) {
                    case 1:  cadastrarProduto();        break;
                    case 2:  listarProdutos();          break;
                    case 3:  buscarProduto();           break;
                    case 4:  removerProduto();          break;
                    case 5:  venderProduto();           break;
                    case 6:  aplicarCupom();            break;
                    case 7:  ordenarPorPreco();         break;
                    case 8:  ordenarPorNome();          break;
                    case 9:  alocarNoGalpao();          break;
                    case 10: gerenciador.getGalpao().exibirMapaGalpao(); break;
                    case 11: relatorioPolimorfico();    break;
                    case 12: salvarDados();             break;
                    case 0:  break;
                    default: System.out.println("Opção inválida!");
                }
            } catch (RuntimeException e) {
                System.out.println("Erro inesperado: " + e.getMessage());
            }
        } while (opcao != 0);

        salvarDados();
        System.out.println("Até logo!");
    }

    private static void exibirMenu() {
        System.out.println("\n----------------- MENU -----------------");
        System.out.println(" 1 - Cadastrar produto");
        System.out.println(" 2 - Listar produtos");
        System.out.println(" 3 - Buscar produto por código");
        System.out.println(" 4 - Remover produto");
        System.out.println(" 5 - Vender produto (gera nota fiscal)");
        System.out.println(" 6 - Aplicar cupom de desconto");
        System.out.println(" 7 - Ordenar por preço (Bubble Sort)");
        System.out.println(" 8 - Ordenar por nome (Selection Sort)");
        System.out.println(" 9 - Alocar produto no galpão");
        System.out.println("10 - Exibir mapa do galpão");
        System.out.println("11 - Relatório polimórfico");
        System.out.println("12 - Salvar dados em arquivo");
        System.out.println(" 0 - Sair (salva automaticamente)");
        System.out.println("----------------------------------------");
    }

    // ==================================================================
    // Inicialização e persistência
    // ==================================================================

    private static void carregarDadosIniciais() {
        try {
            if (persistencia.arquivoExiste()) {
                int qtd = persistencia.carregar(gerenciador);
                System.out.println(qtd + " produto(s) carregado(s) de "
                        + persistencia.getArquivo().getPath());
            } else {
                System.out.println("Arquivo de dados não encontrado. Carregando produtos de exemplo...");
                carregarExemplos();
            }
        } catch (IOException e) {
            System.out.println("Não foi possível ler o arquivo de dados: " + e.getMessage());
        }
    }

    private static void carregarExemplos() {
        try {
            gerenciador.cadastrarProduto(new Eletronico(101, "Smartphone Galaxy X", 2500.00, 10, 12, "BIVOLT"));
            gerenciador.cadastrarProduto(new Eletronico(102, "Notebook Pro 15", 5200.00, 5, 24, "BIVOLT"));
            gerenciador.cadastrarProduto(new Eletronico(103, "Air Fryer 4L", 450.00, 20, 12, "220V"));
            gerenciador.cadastrarProduto(new Vestuario(201, "Camiseta Dev Java", 79.90, 50, "M", "Algodão", 10));
            gerenciador.cadastrarProduto(new Vestuario(202, "Jaqueta Jeans", 239.90, 8, "G", "Jeans", 0));
            gerenciador.cadastrarProduto(new Vestuario(203, "Bermuda Moletom", 119.90, 15, "P", "Moletom", 20));
            gerenciador.alocarNoGalpao(101, 0, 0);
            gerenciador.alocarNoGalpao(102, 0, 1);
            gerenciador.alocarNoGalpao(201, 2, 3);
        } catch (CodigoInvalidoException e) {
            System.out.println("Erro ao carregar exemplos: " + e.getMessage());
        }
    }

    private static void salvarDados() {
        try {
            int qtd = persistencia.salvar(gerenciador);
            System.out.println(qtd + " produto(s) salvo(s) em " + persistencia.getArquivo().getPath());
        } catch (IOException e) {
            System.out.println("Erro ao salvar o arquivo: " + e.getMessage());
        }
    }

    // ==================================================================
    // Operações do menu
    // ==================================================================

    private static void cadastrarProduto() {
        System.out.println("\n--- Cadastro de Produto ---");
        int tipo = lerInt("Tipo (1 - Eletrônico | 2 - Vestuário): ");
        if (tipo != 1 && tipo != 2) {
            System.out.println("Tipo inválido.");
            return;
        }

        int codigo = lerInt("Código: ");
        String nome = lerTexto("Nome: ");
        double preco = lerDouble("Preço base (R$): ");
        int quantidade = lerInt("Quantidade em estoque: ");

        /*
         * Dois tipos de erro podem acontecer aqui:
         *  - IllegalArgumentException: lançada pelos SETTERS quando um dado é
         *    inconsistente (preço negativo, tamanho inválido...);
         *  - CodigoInvalidoException: lançada pelo gerenciador se o código
         *    já estiver cadastrado.
         */
        try {
            Produto novo;
            if (tipo == 1) {
                int garantia = lerInt("Garantia (meses, 0 a 60): ");
                String voltagem = lerTexto("Voltagem (110V / 220V / BIVOLT): ");
                novo = new Eletronico(codigo, nome, preco, quantidade, garantia, voltagem);
            } else {
                String tamanho = lerTexto("Tamanho (PP / P / M / G / GG): ");
                String material = lerTexto("Material: ");
                double desconto = lerDouble("Desconto promocional (%, 0 a 70): ");
                novo = new Vestuario(codigo, nome, preco, quantidade, tamanho, material, desconto);
            }
            gerenciador.cadastrarProduto(novo);
            System.out.println("Produto cadastrado com sucesso!");
            System.out.println(novo);
        } catch (IllegalArgumentException e) {
            System.out.println("Dados inválidos: " + e.getMessage());
        } catch (CodigoInvalidoException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private static void listarProdutos() {
        System.out.println("\n--- Estoque (" + gerenciador.getQuantidadeProdutos() + " produto(s)) ---");
        if (gerenciador.getQuantidadeProdutos() == 0) {
            System.out.println("(estoque vazio)");
            return;
        }
        for (Produto p : gerenciador.getProdutos()) {
            System.out.println(p + localizacaoTexto(p));
        }
        System.out.printf("Valor total do estoque: R$ %.2f%n", gerenciador.calcularValorTotalEstoque());
    }

    private static void buscarProduto() {
        int codigo = lerInt("Código do produto: ");
        try {
            Produto p = gerenciador.buscarProdutoPorCodigo(codigo);
            System.out.println("Encontrado: " + p + localizacaoTexto(p));
        } catch (CodigoInvalidoException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private static void removerProduto() {
        int codigo = lerInt("Código do produto a remover: ");
        try {
            Produto removido = gerenciador.removerProdutoPorCodigo(codigo);
            System.out.println("Removido: " + removido.getNome());
            System.out.println("Produtos restantes: " + gerenciador.getQuantidadeProdutos());
        } catch (CodigoInvalidoException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private static void venderProduto() {
        int codigo = lerInt("Código do produto: ");
        int qtd = lerInt("Quantidade: ");
        try {
            double total = gerenciador.venderProduto(codigo, qtd);
            Produto p = gerenciador.buscarProdutoPorCodigo(codigo);
            System.out.println(p.gerarNotaFiscal());
            System.out.printf("Quantidade: %d | TOTAL DA VENDA: R$ %.2f%n", qtd, total);
            System.out.println("Restam " + p.getQuantidade() + " unidade(s) em estoque.");
        } catch (CodigoInvalidoException | EstoqueEsgotadoException e) {
            // Multi-catch: as duas exceções são tratadas do mesmo jeito.
            System.out.println("Venda não realizada: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Venda não realizada: " + e.getMessage());
        }
    }

    /**
     * Módulo 5 - Uso de interface como TIPO.
     * "p instanceof Promocional" pergunta: o objeto real implementa a
     * interface Promocional? Se sim, fazemos o cast para Promocional e
     * chamamos o método do contrato. Eletrônicos não aceitam cupom.
     */
    private static void aplicarCupom() {
        int codigo = lerInt("Código do produto: ");
        try {
            Produto p = gerenciador.buscarProdutoPorCodigo(codigo);
            if (!(p instanceof Promocional)) {
                System.out.println("O produto '" + p.getNome() + "' (" + p.getTipo()
                        + ") não aceita cupom de desconto.");
                return;
            }
            double antes = p.calcularPrecoFinal();
            double percentual = lerDouble("Percentual do cupom (%): ");
            Promocional promocional = (Promocional) p;
            promocional.aplicarCupomDesconto(percentual);
            System.out.printf("Cupom aplicado! Preço: R$ %.2f -> R$ %.2f%n", antes, p.calcularPrecoFinal());
            if (p instanceof Vestuario
                    && ((Vestuario) p).getDescontoPromocional() >= Promocional.DESCONTO_MAXIMO) {
                System.out.println("(Desconto limitado ao máximo de " + Promocional.DESCONTO_MAXIMO + "%)");
            }
        } catch (CodigoInvalidoException e) {
            System.out.println("Erro: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Cupom inválido: " + e.getMessage());
        }
    }

    /** Módulo 3 - mostra o vetor antes e depois do Bubble Sort. */
    private static void ordenarPorPreco() {
        OrdenadorEstoque.imprimirVetor("ANTES (ordem atual)", gerenciador.getProdutosComoVetor());
        gerenciador.ordenarPorPreco();
        OrdenadorEstoque.imprimirVetor("DEPOIS (Bubble Sort por preço final)", gerenciador.getProdutosComoVetor());
    }

    /** Módulo 3 - mostra o vetor antes e depois do Selection Sort. */
    private static void ordenarPorNome() {
        OrdenadorEstoque.imprimirVetor("ANTES (ordem atual)", gerenciador.getProdutosComoVetor());
        gerenciador.ordenarPorNome();
        OrdenadorEstoque.imprimirVetor("DEPOIS (Selection Sort por nome)", gerenciador.getProdutosComoVetor());
    }

    /** Módulo 2 - o usuário digita a partir de 1; convertemos para índice 0. */
    private static void alocarNoGalpao() {
        gerenciador.getGalpao().exibirMapaGalpao();
        int codigo = lerInt("\nCódigo do produto: ");
        int corredor = lerInt("Corredor (1 a " + CORREDORES + "): ") - 1;
        int prateleira = lerInt("Prateleira (1 a " + PRATELEIRAS + "): ") - 1;
        try {
            if (gerenciador.alocarNoGalpao(codigo, corredor, prateleira)) {
                System.out.println("Produto alocado com sucesso!");
            } else {
                System.out.println("Posição já OCUPADA por outro produto. Escolha outra.");
            }
        } catch (CodigoInvalidoException e) {
            System.out.println("Erro: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    /**
     * Módulo 4 - POLIMORFISMO DINÂMICO + instanceof + DOWNCASTING.
     *
     * 1) O vetor é do tipo genérico Produto[], mas cada posição guarda um
     *    objeto real Eletronico ou Vestuario.
     * 2) p.calcularPrecoFinal() é escrito UMA vez, mas a JVM executa a versão
     *    da classe real do objeto (ligação dinâmica).
     * 3) Métodos que só existem na subclasse (ex.: getVoltagem) NÃO podem ser
     *    chamados por uma referência Produto. Para isso fazemos o DOWNCASTING
     *    (Eletronico) p — mas só depois de conferir com instanceof; um cast
     *    errado lançaria ClassCastException em tempo de execução.
     */
    private static void relatorioPolimorfico() {
        Produto[] vetor = gerenciador.getProdutosComoVetor();
        System.out.println("\n========== RELATÓRIO POLIMÓRFICO ==========");
        if (vetor.length == 0) {
            System.out.println("(estoque vazio)");
            return;
        }

        int eletronicos = 0;
        int vestuarios = 0;
        for (Produto p : vetor) {
            System.out.printf("%n#%d %s%n", p.getCodigo(), p.getNome());
            System.out.printf("  Classe real em execução: %s%n", p.getClass().getSimpleName());
            System.out.printf("  Preço base R$ %.2f -> preço final R$ %.2f%n",
                    p.getPrecoBase(), p.calcularPrecoFinal()); // <- chamada polimórfica

            if (p instanceof Eletronico) {
                Eletronico e = (Eletronico) p; // downcasting seguro
                eletronicos++;
                System.out.printf("  Voltagem: %s | Garantia: %d meses%s%n",
                        e.getVoltagem(), e.getGarantiaMeses(),
                        e.possuiGarantiaEstendida() ? " (estendida)" : "");
            } else if (p instanceof Vestuario) {
                Vestuario v = (Vestuario) p; // downcasting seguro
                vestuarios++;
                System.out.printf("  Tamanho: %s | Material: %s | %s%n",
                        v.getTamanho(), v.getMaterial(),
                        v.isEmPromocao() ? "EM PROMOÇÃO (" + v.getDescontoPromocional() + "%)" : "sem promoção");
            }
        }
        System.out.printf("%nTotal: %d eletrônico(s) e %d vestuário(s).%n", eletronicos, vestuarios);
        System.out.printf("Valor total do estoque: R$ %.2f%n", gerenciador.calcularValorTotalEstoque());
    }

    private static String localizacaoTexto(Produto p) {
        int[] pos = gerenciador.localizarNoGalpao(p.getCodigo());
        return pos == null ? " | Galpão: -" : String.format(" | Galpão: C%d-P%d", pos[0] + 1, pos[1] + 1);
    }

    // ==================================================================
    // Leitura segura do teclado (RNF04)
    // ==================================================================

    /**
     * Lê uma linha de texto. Se a entrada do teclado for encerrada
     * (Ctrl+Z no Windows / Ctrl+D no Linux), hasNextLine() devolve false;
     * nesse caso salvamos e saímos com elegância em vez de lançar
     * NoSuchElementException.
     */
    private static String lerTexto(String mensagem) {
        System.out.print(mensagem);
        if (!sc.hasNextLine()) {
            System.out.println("\nEntrada encerrada.");
            salvarDados();
            System.exit(0);
        }
        // Remove um eventual BOM (﻿, caractere invisível que alguns terminais
        // e redirecionamentos de arquivo inserem no início) e espaços nas pontas.
        return sc.nextLine().replace("﻿", "").trim();
    }

    /**
     * Por que não usar sc.nextInt()? Porque se o usuário digitar letras,
     * nextInt() lança InputMismatchException e ainda deixa o texto "preso"
     * no Scanner, gerando um loop infinito de erros. Lendo a linha inteira
     * e convertendo com Integer.parseInt dentro de try-catch, o problema
     * some e o "Enter" nunca sobra no buffer.
     */
    private static int lerInt(String mensagem) {
        while (true) {
            String entrada = lerTexto(mensagem);
            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido! Digite um número inteiro.");
            }
        }
    }

    /** Aceita vírgula ou ponto como separador decimal (ex.: 19,90 ou 19.90). */
    private static double lerDouble(String mensagem) {
        while (true) {
            String entrada = lerTexto(mensagem).replace(',', '.');
            try {
                return Double.parseDouble(entrada);
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido! Digite um número (ex.: 19,90).");
            }
        }
    }
}
