package fechamento.pagamento;

/**
 * Representa uma máquina de cartão física com seus totais de crédito e débito.
 */
public class MaquinaCartao {
    private int numero;
    private CartaoCredito credito;
    private CartaoDebito debito;

    public MaquinaCartao(int numero, double valCredito, double valDebito) {
        this.numero = numero;
        this.credito = new CartaoCredito(valCredito);
        this.debito  = new CartaoDebito(valDebito);
    }

    public int getNumero()                   { return numero; }
    public double getValCreditoBruto()        { return credito.getValorEntrada(); }
    public double getValDebitoBruto()         { return debito.getValorEntrada(); }
    public double getValCreditoLiquido()      { return credito.getValorFinal(); }
    public double getValDebitoLiquido()       { return debito.getValorFinal(); }
    public double getTotalLiquido()           { return credito.getValorFinal() + debito.getValorFinal(); }

    /** Serializa para string sem delimitador "|" interno — usa ";" entre campos da máquina. */
    public String serializar() {
        return numero + ";" + credito.getValorEntrada() + ";" + debito.getValorEntrada();
    }

    public static MaquinaCartao desserializar(String s) {
        String[] p = s.split(";");
        return new MaquinaCartao(
                Integer.parseInt(p[0].trim()),
                Double.parseDouble(p[1].trim()),
                Double.parseDouble(p[2].trim())
        );
    }
}
