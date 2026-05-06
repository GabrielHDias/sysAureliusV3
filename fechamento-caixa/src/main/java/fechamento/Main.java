package fechamento;

import fechamento.gerenciador.GerenciadorFechamento;
import fechamento.model.Fechamento;
import fechamento.pagamento.MaquinaCartao;
import fechamento.util.EntradaUtil;

import java.util.ArrayList;
import java.util.List;

public class Main {

    private static final GerenciadorFechamento gerenciador = new GerenciadorFechamento();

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
                default -> System.out.println("  Opcao invalida. Tente novamente.");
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
        String operador = EntradaUtil.lerString("Nome do operador: ");

        // Valores sem cartao
        System.out.println("\n-- Valores recebidos --");
        double dinheiro = EntradaUtil.lerDouble("  Dinheiro   R$ ");
        double pix      = EntradaUtil.lerDouble("  Pix        R$ ");

        // Maquinas de cartao
        List<MaquinaCartao> maquinas = coletarMaquinas();

        // Cria e exibe o fechamento
        Fechamento f = new Fechamento(operador, dinheiro, pix, maquinas);
        System.out.println(f.getDetalhes());

        // Salva
        if (gerenciador.salvar(f)) {
            System.out.println("Fechamento #" + f.getId() + " salvo com sucesso!");
        } else {
            System.out.println("Erro ao salvar o fechamento.");
        }

        // Conferencia imediata com relatorio
        System.out.println("\n-- Deseja conferir com relatorio externo agora? (s/n): ");
        String resp = EntradaUtil.lerString("Resposta: ");
        if (resp.equalsIgnoreCase("s")) {
            realizarConferencia(f);
        }

        EntradaUtil.pausar();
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
            double credito = EntradaUtil.lerDouble("    Cartao Credito  R$ ");
            double debito  = EntradaUtil.lerDouble("    Cartao Debito   R$ ");
            maquinas.add(new MaquinaCartao(i, credito, debito));
        }
        return maquinas;
    }

    private static void realizarConferencia(Fechamento f) {
        System.out.println("\n========= CONFERENCIA COM RELATORIO =========");
        System.out.println("  Informe os valores totais do relatorio externo:");
        double relDinheiro = EntradaUtil.lerDouble("  Dinheiro       R$ ");
        double relPix      = EntradaUtil.lerDouble("  Pix            R$ ");
        double relCredito  = EntradaUtil.lerDouble("  Cartao Credito R$ ");
        double relDebito   = EntradaUtil.lerDouble("  Cartao Debito  R$ ");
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
        int id = EntradaUtil.lerInt("Informe o ID do fechamento: ");
        Fechamento f = gerenciador.buscarPorId(id);
        if (f == null) {
            System.out.println("  Fechamento #" + id + " nao encontrado.");
        } else {
            System.out.println(f.getDetalhes());

            // Permite conferir o relatorio mesmo para fechamentos antigos
            System.out.println("Deseja conferir com relatorio externo? (s/n): ");
            String resp = EntradaUtil.lerString("Resposta: ");
            if (resp.equalsIgnoreCase("s")) {
                realizarConferencia(f);
            }
        }
        EntradaUtil.pausar();
    }

    // ─── DELETAR ─────────────────────────────────────────────────────────────

    private static void deletarFechamento() {
        System.out.println("========= DELETAR FECHAMENTO =========");
        int id = EntradaUtil.lerInt("Informe o ID do fechamento a deletar: ");
        Fechamento f = gerenciador.buscarPorId(id);
        if (f == null) {
            System.out.println("  Fechamento #" + id + " nao encontrado.");
        } else {
            System.out.println("\n  Voce esta prestes a deletar:");
            System.out.println("  " + f.getResumo());
            String confirmacao = EntradaUtil.lerString("\n  Confirmar exclusao? (s/n): ");
            if (confirmacao.equalsIgnoreCase("s")) {
                if (gerenciador.deletar(id)) {
                    System.out.println("  Fechamento #" + id + " deletado com sucesso.");
                } else {
                    System.out.println("  Erro ao deletar fechamento.");
                }
            } else {
                System.out.println("  Operacao cancelada.");
            }
        }
        EntradaUtil.pausar();
    }
}
