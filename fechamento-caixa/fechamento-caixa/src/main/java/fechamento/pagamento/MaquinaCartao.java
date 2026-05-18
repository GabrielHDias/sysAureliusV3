package fechamento.pagamento;

/**
 * Representa uma maquina de cartao fisica.
 * Credito e Debito sofrem taxa de 3%. Pix e isento.
 */
public class MaquinaCartao {
    private int numero;
    private CartaoCredito credito;
    private CartaoDebito  debito;
    private Pix           pix;

    public MaquinaCartao(int numero, double valCredito, double valDebito, double valPix) {
        this.numero  = numero;
        this.credito = new CartaoCredito(valCredito);
        this.debito  = new CartaoDebito(valDebito);
        this.pix     = new Pix(valPix);
    }

    public int    getNumero()           { return numero; }

    public double getValCreditoBruto()  { return credito.getValorEntrada(); }
    public double getValDebitoBruto()   { return debito.getValorEntrada(); }
    public double getValPix()           { return pix.getValorFinal(); }          // sem taxa

    public double getValCreditoLiquido(){ return credito.getValorFinal(); }
    public double getValDebitoLiquido() { return debito.getValorFinal(); }

    public double getTotalLiquido() {
        return credito.getValorFinal() + debito.getValorFinal() + pix.getValorFinal();
    }

    /** Formato: numero;creditoBruto;debitoBruto;pix */
    public String serializar() {
        return numero + ";" + credito.getValorEntrada()
                + ";" + debito.getValorEntrada()
                + ";" + pix.getValorEntrada();
    }

    public static MaquinaCartao desserializar(String s) {
        String[] p = s.split(";");
        double pix = p.length > 3 ? Double.parseDouble(p[3].trim()) : 0.0; // retrocompat
        return new MaquinaCartao(
                Integer.parseInt(p[0].trim()),
                Double.parseDouble(p[1].trim()),
                Double.parseDouble(p[2].trim()),
                pix
        );
    }
}
