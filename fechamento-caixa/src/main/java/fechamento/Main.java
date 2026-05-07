package fechamento;

import fechamento.gerenciador.GerenciadorFechamento;
import fechamento.model.Fechamento;
import fechamento.model.Turno;
import fechamento.pagamento.MaquinaCartao;
import fechamento.util.EntradaUtil;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Main {

    private static final GerenciadorFechamento gerenciador = new GerenciadorFechamento();
    private static final DateTimeFormatter FMT_DIA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static void main(String[] args) {
        exibirBanner();
        boolean rodando = true;
        while (rodando) {
            exibirMenu();
            int opcao = EntradaUtil.lerInt("Escolha uma opcao: ");
            System.out.println();
            switch (opcao) {
                case 1 -> novoFechamento();
                case 2 -> listarFechamentos();
                case 3 -> verDetalhes();
                case 4 -> deletarFechamento();
                case 0 -> rodando = false;
                default -> System.out.println("  Opcao invalida.");
            }
        }
        System.out.println("\nSistema encerrado. Ate logo!");
    }

    private static void exibirBanner() {
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║       SISTEMA DE FECHAMENTO DE CAIXA     ║");
        System.out.println("╚══════════════════════════════════════════╝");
    }

    private static void exibirMenu() {
        System.out.println("\n─────────────── MENU PRINCIPAL ───────────────");
        System.out.println("  1. Novo Fechamento");
        System.out.println("  2. Listar Fechamentos");
        System.out.println("  3. Ver Detalhes de um Fechamento");
        System.out.println("  4. Deletar Fechamento");
        System.out.println("  0. Sair");
        System.out.println("──────────────────────────────────────────────");
    }

    // ─── NOVO FECHAMENTO ─────────────────────────────────────────────────────

    private static void novoFechamento() {
        System.out.println("========= NOVO FECHAMENTO =========");

        String operador  = EntradaUtil.lerString("Nome do operador: ");
        Turno  turno     = escolherTurno();
        LocalDate dataVenda = coletarDataVenda();

        // Desconto do DIA (so para turno NOITE)
        double descontoCredito = 0, descontoDebito = 0, descontoPix = 0;
        if (turno == Turno.NOITE) {
            double[] desconto = resolverDescontoDia(dataVenda);
            descontoPix     = desconto[0];
            descontoCredito = desconto[1];
            descontoDebito  = desconto[2];
        }

        // Valores do caixa
        System.out.println("\n-- Valores recebidos no turno --");
        double dinheiro = EntradaUtil.lerDouble("  Dinheiro   R$ ");

        List<MaquinaCartao> maquinas = coletarMaquinas();

        // Cria o fechamento — desconto ja aplicado internamente antes do calculo do total
        Fechamento f = new Fechamento(operador, turno, dataVenda,
                dinheiro, maquinas,
                descontoCredito, descontoDebito, descontoPix);

        System.out.println(f.getDetalhes());

        if (gerenciador.salvar(f)) {
            System.out.println("Fechamento #" + f.getId() + " salvo com sucesso!");
        } else {
            System.out.println("Erro ao salvar o fechamento.");
        }

        // Conferencia imediata
        String resp = EntradaUtil.lerString("\nDeseja conferir com relatorio externo agora? (s/n): ");
        if (resp.equalsIgnoreCase("s")) realizarConferencia(f);

        EntradaUtil.pausar();
    }

    private static Turno escolherTurno() {
        while (true) {
            System.out.println("\nTurno:  1. Dia   2. Noite");
            int op = EntradaUtil.lerInt("Escolha: ");
            if (op == 1) return Turno.DIA;
            if (op == 2) return Turno.NOITE;
            System.out.println("  Opcao invalida.");
        }
    }

    private static LocalDate coletarDataVenda() {
        System.out.println("\n-- Data das vendas --");
        LocalDate data = EntradaUtil.lerDataVenda();
        System.out.println("  Data definida: " + data.format(FMT_DIA));
        return data;
    }

    /**
     * Para turno NOITE: resolve os valores do DIA a descontar.
     * Retorna double[]{pix, credito, debito}.
     */
    private static double[] resolverDescontoDia(LocalDate dataVenda) {
        System.out.println("\n-- Desconto do turno Dia --");
        System.out.println("  O relatorio da maquininha acumula o dia todo.");
        System.out.println("  Como deseja informar os valores do turno Dia?");
        System.out.println("  1. Automatico (buscar fechamento Dia salvo)");
        System.out.println("  2. Manual (digitar agora)");

        int op = EntradaUtil.lerInt("  Escolha: ");

        if (op == 1) {
            Fechamento dia = gerenciador.buscarTurnoDia(dataVenda);
            if (dia != null) {
                System.out.printf("  Fechamento Dia #%d encontrado (%s).%n",
                        dia.getId(), dataVenda.format(FMT_DIA));
                System.out.printf("  Pix: R$ %.2f | Credito: R$ %.2f | Debito: R$ %.2f%n",
                        dia.getTotalPixMaquina(), dia.getTotalCreditoBruto(), dia.getTotalDebitoBruto());
                return new double[]{
                        dia.getTotalPixMaquina(),
                        dia.getTotalCreditoBruto(),
                        dia.getTotalDebitoBruto()
                };
            } else {
                System.out.println("  AVISO: Nenhum fechamento do Dia encontrado para "
                        + dataVenda.format(FMT_DIA) + ".");
                System.out.println("  Continuando sem desconto automatico.");
                return new double[]{0, 0, 0};
            }
        } else {
            System.out.println("  Informe os valores do turno Dia (da maquininha):");
            double pix     = EntradaUtil.lerDouble("    Pix       R$ ");
            double credito = EntradaUtil.lerDouble("    Credito   R$ ");
            double debito  = EntradaUtil.lerDouble("    Debito    R$ ");
            return new double[]{pix, credito, debito};
        }
    }

    private static List<MaquinaCartao> coletarMaquinas() {
        int qtd = 0;
        while (qtd < 1) {
            qtd = EntradaUtil.lerInt("\nQuantas maquinas de cartao foram utilizadas? ");
            if (qtd < 1) System.out.println("  Informe ao menos 1 maquina.");
        }
        List<MaquinaCartao> maquinas = new ArrayList<>();
        for (int i = 1; i <= qtd; i++) {
            System.out.println("\n  [ Maquina " + i + " ]");
            double pix     = EntradaUtil.lerDouble("    Pix        R$ ");
            double credito = EntradaUtil.lerDouble("    Credito    R$ ");
            double debito  = EntradaUtil.lerDouble("    Debito     R$ ");
            maquinas.add(new MaquinaCartao(i, credito, debito, pix));
        }
        return maquinas;
    }

    private static void realizarConferencia(Fechamento f) {
        System.out.println("\n========= CONFERENCIA COM RELATORIO =========");
        System.out.println("  Informe os valores do relatorio externo do turno " + f.getTurno().getLabel() + ":");
        double relDinheiro = EntradaUtil.lerDouble("  Dinheiro   R$ ");
        double relPix      = EntradaUtil.lerDouble("  Pix        R$ ");
        double relCredito  = EntradaUtil.lerDouble("  Credito    R$ ");
        double relDebito   = EntradaUtil.lerDouble("  Debito     R$ ");
        System.out.println(f.compararComRelatorio(relDinheiro, relPix, relCredito, relDebito));
    }

    // ─── LISTAR ──────────────────────────────────────────────────────────────

    private static void listarFechamentos() {
        System.out.println("========= FECHAMENTOS ANTERIORES =========");
        List<Fechamento> lista = gerenciador.listarTodos();
        if (lista.isEmpty()) {
            System.out.println("  Nenhum fechamento registrado.");
        } else {
            lista.forEach(f -> System.out.println("  " + f.getResumo()));
        }
        EntradaUtil.pausar();
    }

    // ─── VER DETALHES ────────────────────────────────────────────────────────

    private static void verDetalhes() {
        System.out.println("========= DETALHES DO FECHAMENTO =========");
        int id = EntradaUtil.lerInt("Informe o ID: ");
        Fechamento f = gerenciador.buscarPorId(id);
        if (f == null) {
            System.out.println("  Fechamento #" + id + " nao encontrado.");
        } else {
            System.out.println(f.getDetalhes());
            String resp = EntradaUtil.lerString("Deseja conferir com relatorio externo? (s/n): ");
            if (resp.equalsIgnoreCase("s")) realizarConferencia(f);
        }
        EntradaUtil.pausar();
    }

    // ─── DELETAR ─────────────────────────────────────────────────────────────

    private static void deletarFechamento() {
        System.out.println("========= DELETAR FECHAMENTO =========");
        int id = EntradaUtil.lerInt("Informe o ID: ");
        Fechamento f = gerenciador.buscarPorId(id);
        if (f == null) {
            System.out.println("  Fechamento #" + id + " nao encontrado.");
        } else {
            System.out.println("  " + f.getResumo());
            String conf = EntradaUtil.lerString("\n  Confirmar exclusao? (s/n): ");
            if (conf.equalsIgnoreCase("s")) {
                System.out.println(gerenciador.deletar(id)
                        ? "  Deletado com sucesso."
                        : "  Erro ao deletar.");
            } else {
                System.out.println("  Operacao cancelada.");
            }
        }
        EntradaUtil.pausar();
    }
}
