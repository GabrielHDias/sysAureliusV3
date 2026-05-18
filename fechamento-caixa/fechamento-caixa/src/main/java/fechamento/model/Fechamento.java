package fechamento.model;

import fechamento.pagamento.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Representa um fechamento de caixa de um turno.
 *
 * Turno NOITE: o total exibido ja desconta os valores do turno DIA
 * (passados via descontoManual ou buscados automaticamente pelo gerenciador).
 * O desconto e aplicado ANTES de calcular o total.
 */
public class Fechamento {
    private static int proximoId = 1;

    /** Chamado pelo GerenciadorFechamento na inicializacao para sincronizar com o arquivo. */
    public static void setProximoId(int id) { proximoId = id; }

    private int            id;
    private LocalDateTime  dataHoraRegistro;
    private LocalDate      dataVenda;
    private Turno          turno;
    private String         operador;

    private Dinheiro           dinheiro;
    private List<MaquinaCartao> maquinas;

    // Totais brutos somados de todas as maquinas (valores inseridos pelo operador)
    private double totalCreditoBruto;
    private double totalDebitoBruto;
    private double totalPixMaquina;

    // Desconto do turno DIA aplicado antes do calculo (apenas turno NOITE)
    private double descontoCreditoDia;
    private double descontoDebitoDia;
    private double descontoPixDia;

    // Totais liquidos apos desconto do DIA e taxa
    private double totalCreditoLiquido;
    private double totalDebitoLiquido;
    private double totalFinal;

    // ─── Construtores ─────────────────────────────────────────────────────────

    /** Novo fechamento — desconto do DIA pode ser zero para turno DIA. */
    public Fechamento(String operador, Turno turno, LocalDate dataVenda,
                      double valDinheiro, List<MaquinaCartao> maquinas,
                      double descontoCreditoDia, double descontoDebitoDia, double descontoPixDia) {
        this.id               = proximoId++;
        this.dataHoraRegistro = LocalDateTime.now();
        this.dataVenda        = dataVenda;
        this.turno            = turno;
        this.operador         = operador;
        this.dinheiro         = new Dinheiro(valDinheiro);
        this.maquinas         = maquinas;
        this.descontoCreditoDia = descontoCreditoDia;
        this.descontoDebitoDia  = descontoDebitoDia;
        this.descontoPixDia     = descontoPixDia;
        calcularTotais();
    }

    /** Reconstrucao a partir do arquivo. */
    public Fechamento(int id, LocalDateTime dataHoraRegistro, LocalDate dataVenda,
                      Turno turno, String operador, double valDinheiro,
                      List<MaquinaCartao> maquinas,
                      double descontoCreditoDia, double descontoDebitoDia, double descontoPixDia) {
        this.id               = id;
        this.dataHoraRegistro = dataHoraRegistro;
        this.dataVenda        = dataVenda;
        this.turno            = turno;
        this.operador         = operador;
        this.dinheiro         = new Dinheiro(valDinheiro);
        this.maquinas         = maquinas;
        this.descontoCreditoDia = descontoCreditoDia;
        this.descontoDebitoDia  = descontoDebitoDia;
        this.descontoPixDia     = descontoPixDia;
        calcularTotais();
    }

    // ─── Calculo ──────────────────────────────────────────────────────────────

    private void calcularTotais() {
        totalCreditoBruto = 0;
        totalDebitoBruto  = 0;
        totalPixMaquina   = 0;
        for (MaquinaCartao m : maquinas) {
            totalCreditoBruto += m.getValCreditoBruto();
            totalDebitoBruto  += m.getValDebitoBruto();
            totalPixMaquina   += m.getValPix();
        }

        // Valores do turno (apos subtrair o DIA se for NOITE)
        double creditoTurno = totalCreditoBruto - descontoCreditoDia;
        double debitoTurno  = totalDebitoBruto  - descontoDebitoDia;
        double pixTurno     = totalPixMaquina   - descontoPixDia;

        // Aplica taxa de 3% sobre o liquido do turno
        totalCreditoLiquido = creditoTurno * 0.97;
        totalDebitoLiquido  = debitoTurno  * 0.97;

        totalFinal = dinheiro.getValorFinal()
                + pixTurno
                + totalCreditoLiquido
                + totalDebitoLiquido;
    }

    // ─── Comparacao com relatorio ─────────────────────────────────────────────

    /**
     * Compara os valores do turno com o relatorio externo.
     * O relatorio ja traz apenas os valores do turno em questao (DIA ou NOITE).
     * Comparacao direta — sem desconto adicional.
     */
    public String compararComRelatorio(double relDinheiro, double relPix,
                                       double relCredito, double relDebito) {
        StringBuilder sb = new StringBuilder(); // comparacao direta por turno

        // Valores do turno (desconto do DIA ja foi aplicado no calculo do fechamento)
        double pixTurno     = totalPixMaquina   - descontoPixDia;
        double creditoTurno = totalCreditoBruto - descontoCreditoDia;
        double debitoTurno  = totalDebitoBruto  - descontoDebitoDia;

        double diffDinheiro = dinheiro.getValorFinal() - relDinheiro;
        double diffPix      = pixTurno                 - relPix;
        double diffCredito  = creditoTurno             - relCredito;
        double diffDebito   = debitoTurno              - relDebito;

        boolean divergente = Math.abs(diffDinheiro) > 0.001
                || Math.abs(diffPix) > 0.001
                || Math.abs(diffCredito) > 0.001
                || Math.abs(diffDebito) > 0.001;

        sb.append("\n===== CONFERENCIA - TURNO ").append(turno.getLabel().toUpperCase()).append(" =====\n");
        sb.append(String.format("%-22s %12s %12s %12s%n", "Tipo", "Fechamento", "Relatorio", "Diferenca"));
        sb.append("-".repeat(60)).append("\n");
        sb.append(formatarLinha("Dinheiro",       dinheiro.getValorFinal(), relDinheiro, diffDinheiro));
        sb.append(formatarLinha("Pix (maquina)",  pixTurno,                 relPix,      diffPix));
        sb.append(formatarLinha("Cartao Credito", creditoTurno,             relCredito,  diffCredito));
        sb.append(formatarLinha("Cartao Debito",  debitoTurno,              relDebito,   diffDebito));
        sb.append("  * Cartoes e Pix: valor bruto. Taxa de 3% aplicada so no total.\n");
        sb.append("-".repeat(60)).append("\n");
        sb.append(divergente
                ? "AVISO: FECHAMENTO DIVERGENTE! Verifique os valores acima.\n"
                : "OK: FECHAMENTO CORRETO! Valores conferem.\n");

        return sb.toString();
    }

    private String formatarLinha(String tipo, double fechamento, double relatorio, double diff) {
        String diffStr = Math.abs(diff) < 0.001 ? "OK" : String.format("R$ %.2f", diff);
        return String.format("%-22s R$ %9.2f R$ %9.2f %12s%n", tipo, fechamento, relatorio, diffStr);
    }

    // ─── Exibicao ─────────────────────────────────────────────────────────────

    public String getResumo() {
        DateTimeFormatter fmtDt  = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        DateTimeFormatter fmtDia = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return String.format("[#%d] Registro: %s | Venda: %s | %-6s | Operador: %-15s | Total: R$ %.2f",
                id, dataHoraRegistro.format(fmtDt), dataVenda.format(fmtDia),
                turno.getLabel(), operador, totalFinal);
    }

    public String getDetalhes() {
        DateTimeFormatter fmtDt  = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        DateTimeFormatter fmtDia = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        StringBuilder sb = new StringBuilder();
        sb.append("\n======== DETALHES DO FECHAMENTO #").append(id).append(" ========\n");
        sb.append(String.format("Registro   : %s%n", dataHoraRegistro.format(fmtDt)));
        sb.append(String.format("Data Venda : %s%n", dataVenda.format(fmtDia)));
        sb.append(String.format("Turno      : %s%n", turno.getLabel()));
        sb.append(String.format("Operador   : %s%n", operador));
        sb.append("-".repeat(54)).append("\n");
        sb.append(String.format("%-28s R$ %9.2f%n", "Dinheiro:", dinheiro.getValorFinal()));
        sb.append("\n");

        sb.append(String.format("  Maquinas de cartao (%d):%n", maquinas.size()));
        for (MaquinaCartao m : maquinas) {
            sb.append(String.format("  Maquina %d:%n", m.getNumero()));
            if (m.getValPix() > 0)
                sb.append(String.format("    Pix:           R$ %9.2f%n", m.getValPix()));
            if (m.getValCreditoBruto() > 0)
                sb.append(String.format("    Credito bruto: R$ %9.2f%n", m.getValCreditoBruto()));
            if (m.getValDebitoBruto() > 0)
                sb.append(String.format("    Debito bruto:  R$ %9.2f%n", m.getValDebitoBruto()));
        }
        sb.append("\n");

        // Totais brutos inseridos
        sb.append(String.format("%-28s R$ %9.2f%n", "Pix total inserido:", totalPixMaquina));
        sb.append(String.format("%-28s R$ %9.2f%n", "Credito total inserido:", totalCreditoBruto));
        sb.append(String.format("%-28s R$ %9.2f%n", "Debito total inserido:", totalDebitoBruto));

        // Desconto do DIA (so exibe se turno NOITE e houver desconto)
        if (turno == Turno.NOITE && (descontoCreditoDia > 0 || descontoDebitoDia > 0 || descontoPixDia > 0)) {
            sb.append("\n  Desconto turno Dia:\n");
            sb.append(String.format("    Pix:     R$ %9.2f%n", descontoPixDia));
            sb.append(String.format("    Credito: R$ %9.2f%n", descontoCreditoDia));
            sb.append(String.format("    Debito:  R$ %9.2f%n", descontoDebitoDia));
            sb.append("\n  Valores so da noite (base para calculo):\n");
            sb.append(String.format("    Pix:     R$ %9.2f%n", totalPixMaquina - descontoPixDia));
            sb.append(String.format("    Credito bruto: R$ %9.2f%n", totalCreditoBruto - descontoCreditoDia));
            sb.append(String.format("    Debito bruto:  R$ %9.2f%n", totalDebitoBruto  - descontoDebitoDia));
        }

        sb.append("\n");
        double pixTurno = totalPixMaquina - descontoPixDia;
        sb.append(String.format("%-28s R$ %9.2f%n", "Pix do turno:", pixTurno));
        sb.append(String.format("%-28s R$ %9.2f%n", "Credito liquido (-3%):", totalCreditoLiquido));
        sb.append(String.format("%-28s R$ %9.2f%n", "Debito liquido (-3%):", totalDebitoLiquido));
        sb.append("-".repeat(54)).append("\n");
        sb.append(String.format("%-28s R$ %9.2f%n", "TOTAL FINAL:", totalFinal));
        return sb.toString();
    }

    // ─── Getters ──────────────────────────────────────────────────────────────

    public int             getId()                 { return id; }
    public LocalDateTime   getDataHoraRegistro()   { return dataHoraRegistro; }
    public LocalDate       getDataVenda()          { return dataVenda; }
    public Turno           getTurno()              { return turno; }
    public String          getOperador()           { return operador; }
    public double          getValDinheiro()        { return dinheiro.getValorEntrada(); }
    public List<MaquinaCartao> getMaquinas()       { return maquinas; }
    public double          getTotalFinal()         { return totalFinal; }
    public double          getTotalCreditoBruto()  { return totalCreditoBruto; }
    public double          getTotalDebitoBruto()   { return totalDebitoBruto; }
    public double          getTotalPixMaquina()    { return totalPixMaquina; }
    public double          getDescontoCreditoDia() { return descontoCreditoDia; }
    public double          getDescontoDebitoDia()  { return descontoDebitoDia; }
    public double          getDescontoPixDia()     { return descontoPixDia; }
}
