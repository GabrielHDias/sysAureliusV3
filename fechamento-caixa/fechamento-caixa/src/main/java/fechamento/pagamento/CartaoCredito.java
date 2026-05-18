package fechamento.pagamento;

public class CartaoCredito extends Pagamento {
    private static final double TAXA = 0.03;

    public CartaoCredito(double valorEntrada) {
        super(valorEntrada);
    }

    @Override
    public double getValorFinal() {
        return valorEntrada * (1 - TAXA);
    }

    public double getTaxa() {
        return TAXA;
    }

    @Override
    public String getTipo() {
        return "Cartão de Crédito";
    }
}
