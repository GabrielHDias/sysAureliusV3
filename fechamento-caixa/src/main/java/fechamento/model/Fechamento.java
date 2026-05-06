package fechamento.model;

import fechamento.pagamento.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class Fechamento {
    private static int contadorId = 1;

    private int id;
    private LocalDateTime dataHora;
    private String operador;

    private Dinheiro dinheiro;
    private Pix pix;
    private List<MaquinaCartao> maquinas;

    private double totalCreditoBruto;
    private double totalDebitoBruto;
    private double totalCreditoLiquido;
    private double totalDebitoLiquido;
    private double totalFinal;

    // Construtor para novo fechamento
    public Fechamento(String operador, double valDinheiro, double valPix,
                      List<MaquinaCartao> maquinas) {
        this.id = contadorId++;
        this.dataHora = LocalDateTime.now();
        this.operador = operador;
        this.dinheiro = new Dinheiro(valDinheiro);
        this.pix = new Pix(valPix);
        this.maquinas = maquinas;
        calcularTotaisCartao();
        this.totalFinal = calcularTotal();
    }

    // Construtor para reconstrução do arquivo de dados
    public Fechamento(int id, LocalDateTime dataHora, String operador,
                      double valDinheiro, double valPix,
                      List<MaquinaCartao> maquinas) {
        this.id = id;
        this.dataHora = dataHora;
        this.operador = operador;
        this.dinheiro = new Dinheiro(valDinheiro);
        this.pix = new Pix(valPix);
        this.maquinas = maquinas;
        calcularTotaisCartao();
        this.totalFinal = calcularTotal();
        if (id >= contadorId) contadorId = id + 1;
    }

    private void calcularTotaisCartao() {
        totalCreditoBruto = 0;
        totalDebitoBruto = 0;
        totalCreditoLiquido = 0;
        totalDebitoLiquido = 0;
        for (MaquinaCartao m : maquinas) {
            totalCreditoBruto   += m.getValCreditoBruto();
            totalDebitoBruto    += m.getValDebitoBruto();
            totalCreditoLiquido += m.getValCreditoLiquido();
            totalDebitoLiquido  += m.getValDebitoLiquido();
        }
    }

    private double calcularTotal() {
        return dinheiro.getValorFinal()
                + pix.getValorFinal()
                + totalCreditoLiquido
                + totalDebitoLiquido;
    }

    // ─── Comparação com relatório ────────────────────────────────────────────

    /**
     * Compara os totais consolidados (crédito e débito somados de todas as máquinas)
     * com os valores informados do relatório externo.
     * Chamado direto no fluxo de novo fechamento.
     */
    public String compararComRelatorio(double relDinheiro, double relPix,
                                       double relCredito, double relDebito) {
        StringBuilder sb = new StringBuilder();

        double diffDinheiro = dinheiro.getValorFinal() - relDinheiro;
        double diffPix      = pix.getValorFinal()      - relPix;
        double diffCredito  = totalCreditoBruto         - relCredito;  // relatório mostra valor bruto
        double diffDebito   = totalDebitoBruto          - relDebito;   // relatório mostra valor bruto

        boolean divergente = Math.abs(diffDinheiro) > 0.001
                || Math.abs(diffPix) > 0.001
                || Math.abs(diffCredito) > 0.001
                || Math.abs(diffDebito) > 0.001;

        sb.append("\n===== CONFERÊNCIA DE VALORES =====\n");
        sb.append(String.format("%-24s %12s %12s %12s%n",
                "Tipo", "Fechamento", "Relatório", "Diferença"));
        sb.append("-".repeat(62)).append("\n");
        sb.append(formatarLinha("Dinheiro",        dinheiro.getValorFinal(), relDinheiro, diffDinheiro));
        sb.append(formatarLinha("Pix",             pix.getValorFinal(),      relPix,      diffPix));
        sb.append(formatarLinha("Cartão Crédito",  totalCreditoBruto,        relCredito,  diffCredito));
        sb.append(formatarLinha("Cartão Débito",   totalDebitoBruto,         relDebito,   diffDebito));
        sb.append("  * Cartoes comparados pelo valor bruto (antes da taxa de 3%)\n");
        sb.append("-".repeat(62)).append("\n");

        if (divergente) {
            sb.append("AVISO: FECHAMENTO DIVERGENTE! Verifique os valores acima.\n");
        } else {
            sb.append("OK: FECHAMENTO CORRETO! Valores conferem.\n");
        }

        return sb.toString();
    }

    private String formatarLinha(String tipo, double fechamento, double relatorio, double diff) {
        String diffStr = Math.abs(diff) < 0.001 ? "OK" : String.format("R$ %.2f", diff);
        return String.format("%-24s R$ %9.2f R$ %9.2f %12s%n",
                tipo, fechamento, relatorio, diffStr);
    }

    // ─── Exibição ────────────────────────────────────────────────────────────

    public String getResumo() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        return String.format("[#%d] %s | Operador: %-15s | Total: R$ %.2f",
                id, dataHora.format(fmt), operador, totalFinal);
    }

    public String getDetalhes() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        StringBuilder sb = new StringBuilder();
        sb.append("\n======== DETALHES DO FECHAMENTO #").append(id).append(" ========\n");
        sb.append("Data/Hora  : ").append(dataHora.format(fmt)).append("\n");
        sb.append("Operador   : ").append(operador).append("\n");
        sb.append("-".repeat(52)).append("\n");
        sb.append(String.format("%-26s R$ %9.2f%n", "Dinheiro:", dinheiro.getValorFinal()));
        sb.append(String.format("%-26s R$ %9.2f%n", "Pix:", pix.getValorFinal()));
        sb.append("\n");

        // Detalhe por máquina
        sb.append(String.format("  Maquinas de cartao (%d):%n", maquinas.size()));
        for (MaquinaCartao m : maquinas) {
            sb.append(String.format("  Maquina %d:%n", m.getNumero()));
            if (m.getValCreditoBruto() > 0) {
                sb.append(String.format("    Credito bruto:   R$ %9.2f%n", m.getValCreditoBruto()));
                sb.append(String.format("    Credito (-3%%):   R$ %9.2f%n", m.getValCreditoLiquido()));
            }
            if (m.getValDebitoBruto() > 0) {
                sb.append(String.format("    Debito bruto:    R$ %9.2f%n", m.getValDebitoBruto()));
                sb.append(String.format("    Debito (-3%%):    R$ %9.2f%n", m.getValDebitoLiquido()));
            }
        }

        sb.append("\n");
        sb.append(String.format("%-26s R$ %9.2f%n", "Total Credito liquido:", totalCreditoLiquido));
        sb.append(String.format("%-26s R$ %9.2f%n", "Total Debito liquido:",  totalDebitoLiquido));
        sb.append("-".repeat(52)).append("\n");
        sb.append(String.format("%-26s R$ %9.2f%n", "TOTAL FINAL:", totalFinal));
        return sb.toString();
    }

    // ─── Getters ─────────────────────────────────────────────────────────────

    public int getId()                      { return id; }
    public LocalDateTime getDataHora()      { return dataHora; }
    public String getOperador()             { return operador; }
    public double getValDinheiro()          { return dinheiro.getValorEntrada(); }
    public double getValPix()               { return pix.getValorEntrada(); }
    public List<MaquinaCartao> getMaquinas(){ return maquinas; }
    public double getTotalFinal()           { return totalFinal; }
}
