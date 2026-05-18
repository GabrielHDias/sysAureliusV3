package fechamento.pagamento;

public class Dinheiro extends Pagamento {

    public Dinheiro(double valorEntrada) {
        super(valorEntrada);
    }

    @Override
    public double getValorFinal() {
        return valorEntrada;
    }

    @Override
    public String getTipo() {
        return "Dinheiro";
    }
}
