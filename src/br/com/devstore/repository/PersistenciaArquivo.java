package br.com.devstore.repository;

import br.com.devstore.exception.CodigoInvalidoException;
import br.com.devstore.model.Eletronico;
import br.com.devstore.model.Produto;
import br.com.devstore.model.Vestuario;
import br.com.devstore.service.GerenciadorEstoque;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

/**
 * RF11 / Módulo 8 - Grava e lê o estoque em "dados/estoque_devstore.txt".
 * (No manual esta classe aparece como "GerenciadorArquivo"; na especificação
 * de arquitetura, como "PersistenciaArquivo". Usamos o nome da especificação.)
 *
 * Formato: uma linha por produto, campos separados por ";".
 *   ELETRONICO;codigo;nome;precoBase;quantidade;garantiaMeses;voltagem;corredor;prateleira
 *   VESTUARIO;codigo;nome;precoBase;quantidade;tamanho;material;desconto;corredor;prateleira
 * corredor/prateleira = -1 quando o produto não está alocado no galpão.
 * Linhas começando com "#" são comentários e são ignoradas na leitura.
 */
public class PersistenciaArquivo {

    public static final String CAMINHO_PADRAO = "dados" + File.separator + "estoque_devstore.txt";
    private static final String SEP = ";";

    private final File arquivo;

    public PersistenciaArquivo() {
        this(CAMINHO_PADRAO);
    }

    public PersistenciaArquivo(String caminho) {
        this.arquivo = new File(caminho);
    }

    public File getArquivo() {
        return arquivo;
    }

    public boolean arquivoExiste() {
        return arquivo.exists();
    }

    // ------------------------------------------------------------------
    // GRAVAÇÃO
    // ------------------------------------------------------------------

    /**
     * Grava todo o estoque, sobrescrevendo o arquivo.
     *
     * TRY-WITH-RESOURCES: o objeto declarado dentro dos parênteses do try é
     * fechado AUTOMATICAMENTE ao final do bloco, mesmo se acontecer uma
     * exceção no meio. Sem isso precisaríamos de um finally com close(),
     * e esquecer o close() pode deixar dados sem gravar (ficam no buffer).
     *
     * Usamos OutputStreamWriter com UTF-8 para que os acentos sejam gravados
     * do mesmo jeito em qualquer sistema operacional.
     *
     * @return quantidade de produtos gravados
     */
    public int salvar(GerenciadorEstoque gerenciador) throws IOException {
        File pasta = arquivo.getParentFile();
        if (pasta != null && !pasta.exists() && !pasta.mkdirs()) {
            throw new IOException("Não foi possível criar a pasta " + pasta.getAbsolutePath());
        }

        int gravados = 0;
        try (BufferedWriter escritor = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(arquivo), StandardCharsets.UTF_8))) {

            escritor.write("# DevStore - arquivo de estoque (não edite com o sistema aberto)");
            escritor.newLine();

            for (Produto p : gerenciador.getProdutos()) {
                escritor.write(converterParaLinha(p, gerenciador.localizarNoGalpao(p.getCodigo())));
                escritor.newLine(); // quebra de linha correta para o sistema operacional
                gravados++;
            }
        } // <- aqui o escritor é fechado automaticamente (e o buffer é descarregado no disco)
        return gravados;
    }

    private String converterParaLinha(Produto p, int[] posicao) {
        int corredor = (posicao == null) ? -1 : posicao[0];
        int prateleira = (posicao == null) ? -1 : posicao[1];

        StringBuilder sb = new StringBuilder();
        sb.append(p.getTipo()).append(SEP)
          .append(p.getCodigo()).append(SEP)
          .append(limpar(p.getNome())).append(SEP)
          // String.valueOf(double) sempre usa PONTO decimal (ex.: 1999.9),
          // independente do idioma do Windows. Assim o Double.parseDouble
          // da leitura funciona em qualquer computador.
          .append(String.valueOf(p.getPrecoBase())).append(SEP)
          .append(p.getQuantidade()).append(SEP);

        // instanceof + downcasting para pegar os atributos específicos
        if (p instanceof Eletronico) {
            Eletronico e = (Eletronico) p;
            sb.append(e.getGarantiaMeses()).append(SEP)
              .append(e.getVoltagem()).append(SEP);
        } else if (p instanceof Vestuario) {
            Vestuario v = (Vestuario) p;
            sb.append(v.getTamanho()).append(SEP)
              .append(limpar(v.getMaterial())).append(SEP)
              .append(String.valueOf(v.getDescontoPromocional())).append(SEP);
        }

        sb.append(corredor).append(SEP).append(prateleira);
        return sb.toString();
    }

    /** Se o usuário digitar ";" num texto, ele quebraria o formato do arquivo. */
    private String limpar(String texto) {
        return texto.replace(SEP, ",").replace("\n", " ").replace("\r", " ");
    }

    // ------------------------------------------------------------------
    // LEITURA
    // ------------------------------------------------------------------

    /**
     * Lê o arquivo e recria os objetos dentro do gerenciador.
     *
     * Uma linha corrompida NÃO derruba a leitura inteira: o erro dessa linha
     * é capturado, avisamos o usuário e seguimos para a próxima (RNF04).
     *
     * @return quantidade de produtos carregados (0 se o arquivo não existir)
     */
    public int carregar(GerenciadorEstoque gerenciador) throws IOException {
        if (!arquivo.exists()) {
            return 0;
        }

        int carregados = 0;
        int numeroLinha = 0;
        try (BufferedReader leitor = new BufferedReader(
                new InputStreamReader(new FileInputStream(arquivo), StandardCharsets.UTF_8))) {

            String linha;
            // Lê e testa na mesma expressão: readLine() devolve null no fim do arquivo.
            while ((linha = leitor.readLine()) != null) {
                numeroLinha++;
                linha = linha.trim();
                if (linha.isEmpty() || linha.startsWith("#")) {
                    continue; // pula linhas vazias e comentários
                }
                try {
                    carregarLinha(linha, gerenciador);
                    carregados++;
                } catch (IllegalArgumentException | CodigoInvalidoException e) {
                    // Multi-catch. NumberFormatException já está incluída, pois é
                    // SUBCLASSE de IllegalArgumentException (por isso não pode
                    // aparecer junto aqui: o compilador acusaria erro).
                    System.out.printf("Aviso: linha %d do arquivo ignorada (%s)%n",
                            numeroLinha, e.getMessage());
                }
            }
        }
        return carregados;
    }

    private void carregarLinha(String linha, GerenciadorEstoque gerenciador)
            throws CodigoInvalidoException {
        // O "-1" no split mantém campos vazios no final (ex.: "a;b;;" -> 4 campos).
        String[] c = linha.split(SEP, -1);
        String tipo = c[0].trim().toUpperCase();

        Produto produto;
        int idxCorredor;
        if (tipo.equals("ELETRONICO")) {
            exigirCampos(c, 9);
            produto = new Eletronico(
                    Integer.parseInt(c[1].trim()),
                    c[2],
                    Double.parseDouble(c[3].trim()),
                    Integer.parseInt(c[4].trim()),
                    Integer.parseInt(c[5].trim()),
                    c[6]);
            idxCorredor = 7;
        } else if (tipo.equals("VESTUARIO")) {
            exigirCampos(c, 10);
            produto = new Vestuario(
                    Integer.parseInt(c[1].trim()),
                    c[2],
                    Double.parseDouble(c[3].trim()),
                    Integer.parseInt(c[4].trim()),
                    c[5],
                    c[6],
                    Double.parseDouble(c[7].trim()));
            idxCorredor = 8;
        } else {
            throw new IllegalArgumentException("tipo desconhecido: " + c[0]);
        }

        // Convertemos TUDO antes de cadastrar: se algo falhar, o produto não
        // entra "pela metade" no estoque.
        int corredor = Integer.parseInt(c[idxCorredor].trim());
        int prateleira = Integer.parseInt(c[idxCorredor + 1].trim());

        gerenciador.cadastrarProduto(produto);

        // Restaura a posição no galpão, se havia uma.
        if (corredor >= 0 && prateleira >= 0) {
            try {
                if (!gerenciador.alocarNoGalpao(produto.getCodigo(), corredor, prateleira)) {
                    System.out.printf("Aviso: posição do produto #%d já ocupada; ficou sem posição.%n",
                            produto.getCodigo());
                }
            } catch (IllegalArgumentException e) {
                // Ex.: o galpão foi redimensionado e a posição não existe mais.
                // O produto continua cadastrado, só fica sem posição.
                System.out.printf("Aviso: produto #%d ficou sem posição no galpão (%s)%n",
                        produto.getCodigo(), e.getMessage());
            }
        }
    }

    private void exigirCampos(String[] campos, int esperado) {
        if (campos.length != esperado) {
            throw new IllegalArgumentException(
                    "esperados " + esperado + " campos, encontrados " + campos.length);
        }
    }
}
