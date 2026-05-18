package fechamento.pagamento;

public class Pix extends Pagamento {

    public Pix(double valorEntrada) {
        super(valorEntrada);
    }

    @Override
    public double getValorFinal() {
        return valorEntrada;
    }

    @Override
    public String getTipo() {
        return "Pix";
    }
}
