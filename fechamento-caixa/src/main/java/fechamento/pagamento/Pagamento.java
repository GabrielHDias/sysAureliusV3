package fechamento.pagamento;

public abstract class Pagamento {
    protected double valorEntrada;

    public Pagamento(double valorEntrada) {
        this.valorEntrada = valorEntrada;
    }

    public double getValorEntrada() {
        return valorEntrada;
    }

    public abstract double getValorFinal();

    public abstract String getTipo();
}
