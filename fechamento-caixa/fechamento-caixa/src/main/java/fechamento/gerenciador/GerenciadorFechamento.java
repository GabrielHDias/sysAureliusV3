package fechamento.gerenciador;

import fechamento.model.Fechamento;
import fechamento.model.Turno;
import fechamento.pagamento.MaquinaCartao;

import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Formato de cada linha:
 * id|dataHoraRegistro|dataVenda|turno|operador|dinheiro|descontoCreditoDia|descontoDebitoDia|descontoPixDia|MAQUINAS
 *
 * MAQUINAS: lista separada por "," — cada item: numero;creditoBruto;debitoBruto;pix
 */
public class GerenciadorFechamento {
    private static final String ARQUIVO   = "fechamentos.dat";
    private static final String SEP       = "|";
    private static final String SEP_REGEX = "\\|";
    private static final String SEP_MAQ   = ",";

    public GerenciadorFechamento() {
        File f = new File(ARQUIVO);
        if (!f.exists()) {
            try { f.createNewFile(); }
            catch (IOException e) {
                System.err.println("Aviso: nao foi possivel criar arquivo: " + e.getMessage());
            }
        }
        sincronizarContador();
    }

    /** Le o maior ID existente no arquivo e configura o proximo ID em Fechamento. */
    private void sincronizarContador() {
        int maiorId = 0;
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(ARQUIVO), "UTF-8"))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                linha = linha.trim();
                if (linha.isEmpty()) continue;
                try {
                    int id = Integer.parseInt(linha.split("\\|")[0].trim());
                    if (id > maiorId) maiorId = id;
                } catch (Exception ignored) {}
            }
        } catch (IOException ignored) {}
        Fechamento.setProximoId(maiorId + 1);
    }

    public boolean salvar(Fechamento f) {
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(ARQUIVO, true), "UTF-8"))) {
            bw.write(serializar(f));
            bw.newLine();
            return true;
        } catch (IOException e) {
            System.err.println("Erro ao salvar: " + e.getMessage());
            return false;
        }
    }

    public List<Fechamento> listarTodos() {
        List<Fechamento> lista = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(ARQUIVO), "UTF-8"))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                linha = linha.trim();
                if (!linha.isEmpty()) {
                    Fechamento f = parsear(linha);
                    if (f != null) lista.add(f);
                }
            }
        } catch (IOException e) {
            System.err.println("Erro ao listar: " + e.getMessage());
        }
        Collections.reverse(lista);
        return lista;
    }

    public Fechamento buscarPorId(int id) {
        for (Fechamento f : listarTodos()) {
            if (f.getId() == id) return f;
        }
        return null;
    }

    /** Busca o fechamento do turno DIA para uma data de venda especifica. */
    public Fechamento buscarTurnoDia(LocalDate dataVenda) {
        for (Fechamento f : listarTodos()) {
            if (f.getTurno() == Turno.DIA && f.getDataVenda().equals(dataVenda)) return f;
        }
        return null;
    }

    public boolean deletar(int id) {
        List<Fechamento> todos = listarTodos();
        Collections.reverse(todos);
        boolean removido = todos.removeIf(f -> f.getId() == id);
        if (!removido) return false;
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(ARQUIVO, false), "UTF-8"))) {
            for (Fechamento f : todos) { bw.write(serializar(f)); bw.newLine(); }
            return true;
        } catch (IOException e) {
            System.err.println("Erro ao deletar: " + e.getMessage());
            return false;
        }
    }

    private String serializar(Fechamento f) {
        StringBuilder maqStr = new StringBuilder();
        List<MaquinaCartao> maquinas = f.getMaquinas();
        for (int i = 0; i < maquinas.size(); i++) {
            if (i > 0) maqStr.append(SEP_MAQ);
            maqStr.append(maquinas.get(i).serializar());
        }
        return f.getId() + SEP + f.getDataHoraRegistro() + SEP + f.getDataVenda() + SEP
                + f.getTurno().getLabel() + SEP + f.getOperador() + SEP
                + f.getValDinheiro() + SEP
                + f.getDescontoCreditoDia() + SEP
                + f.getDescontoDebitoDia() + SEP
                + f.getDescontoPixDia() + SEP
                + maqStr;
    }

    private Fechamento parsear(String linha) {
        try {
            String[] p = linha.split(SEP_REGEX, 10);
            if (p.length < 10) return null;
            int id                         = Integer.parseInt(p[0].trim());
            LocalDateTime dataHoraRegistro = LocalDateTime.parse(p[1].trim());
            LocalDate dataVenda            = LocalDate.parse(p[2].trim());
            Turno turno                    = Turno.fromLabel(p[3].trim());
            String operador                = p[4].trim();
            double dinheiro                = Double.parseDouble(p[5].trim());
            double descontoCredito         = Double.parseDouble(p[6].trim());
            double descontoDebito          = Double.parseDouble(p[7].trim());
            double descontoPix             = Double.parseDouble(p[8].trim());

            List<MaquinaCartao> maquinas = new ArrayList<>();
            String maqParte = p[9].trim();
            if (!maqParte.isEmpty()) {
                for (String ms : maqParte.split(SEP_MAQ)) {
                    maquinas.add(MaquinaCartao.desserializar(ms.trim()));
                }
            }
            return new Fechamento(id, dataHoraRegistro, dataVenda, turno, operador,
                    dinheiro, maquinas, descontoCredito, descontoDebito, descontoPix);
        } catch (Exception e) {
            System.err.println("Linha invalida ignorada: " + e.getMessage());
            return null;
        }
    }
}
