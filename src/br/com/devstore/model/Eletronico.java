package br.com.devstore.model;

/**
 * RF02 / RF07 - Produto eletrônico.
 *
 * Regra de preço: preço base + 15% de imposto (taxa de importação)
 * + 1% do preço base por mês de garantia acima dos 12 meses padrão.
 */
public class Eletronico extends Produto {

    // Constantes de negócio: static (uma só para a classe) e final (não mudam).
    public static final double TAXA_IMPOSTO = 0.15;
    public static final int GARANTIA_PADRAO_MESES = 12;
    public static final int GARANTIA_MAXIMA_MESES = 60;
    public static final double CUSTO_GARANTIA_EXTRA_POR_MES = 0.01;

    private int garantiaMeses;
    private String voltagem; // "110V", "220V" ou "BIVOLT"

    public Eletronico(int codigo, String nome, double precoBase, int quantidade,
                      int garantiaMeses, String voltagem) {
        super(codigo, nome, precoBase, quantidade); // sempre a 1ª linha do construtor
        setGarantiaMeses(garantiaMeses);
        setVoltagem(voltagem);
    }

    @Override
    public String getTipo() {
        return "ELETRONICO";
    }

    /** Valor do imposto, isolado para aparecer na nota fiscal. */
    public double getValorImposto() {
        return getPrecoBase() * TAXA_IMPOSTO;
    }

    /** Custo da garantia estendida (zero se a garantia for de até 12 meses). */
    public double getCustoGarantiaEstendida() {
        int mesesExtras = Math.max(0, garantiaMeses - GARANTIA_PADRAO_MESES);
        return getPrecoBase() * CUSTO_GARANTIA_EXTRA_POR_MES * mesesExtras;
    }

    /** RF07 - Versão do Eletronico do cálculo polimórfico. */
    @Override
    public double calcularPrecoFinal() {
        return getPrecoBase() + getValorImposto() + getCustoGarantiaEstendida();
    }

    /** Método EXCLUSIVO desta subclasse (usado no exemplo de downcasting). */
    public boolean possuiGarantiaEstendida() {
        return garantiaMeses > GARANTIA_PADRAO_MESES;
    }

    @Override
    public String gerarNotaFiscal() {
        return montarCabecalhoNota()
                + String.format("Voltagem...: %s%n", voltagem)
                + String.format("Garantia...: %d meses%n", garantiaMeses)
                + String.format("Imposto 15%%: + R$ %.2f%n", getValorImposto()) // %% imprime o símbolo %
                + String.format("Garantia ext.: + R$ %.2f%n", getCustoGarantiaEstendida())
                + String.format("PREÇO FINAL: R$ %.2f%n", calcularPrecoFinal())
                + "============================================";
    }

    public int getGarantiaMeses() {
        return garantiaMeses;
    }

    public final void setGarantiaMeses(int garantiaMeses) {
        if (garantiaMeses < 0 || garantiaMeses > GARANTIA_MAXIMA_MESES) {
            throw new IllegalArgumentException(
                    "A garantia deve estar entre 0 e " + GARANTIA_MAXIMA_MESES + " meses.");
        }
        this.garantiaMeses = garantiaMeses;
    }

    public String getVoltagem() {
        return voltagem;
    }

    /**
     * Normaliza a entrada do usuário: "110", "110v" e "110V" viram "110V";
     * "bivolt" vira "BIVOLT". Qualquer outro valor é rejeitado.
     */
    public final void setVoltagem(String voltagem) {
        if (voltagem == null) {
            throw new IllegalArgumentException("Informe a voltagem.");
        }
        String v = voltagem.trim().toUpperCase();
        if (v.equals("110") || v.equals("220")) {
            v = v + "V";
        }
        if (!v.equals("110V") && !v.equals("220V") && !v.equals("BIVOLT")) {
            throw new IllegalArgumentException("Voltagem inválida. Use 110V, 220V ou BIVOLT.");
        }
        this.voltagem = v;
    }
}
