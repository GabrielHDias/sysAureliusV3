package fechamento.gerenciador;

import fechamento.model.Fechamento;
import fechamento.pagamento.MaquinaCartao;

import java.io.*;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Persiste fechamentos em arquivo de texto simples.
 *
 * Formato de cada linha:
 * id|dataHora|operador|dinheiro|pix|MAQUINAS
 *
 * Onde MAQUINAS é uma lista separada por "," com cada máquina no formato:
 * numero;creditoBruto;debitoBruto
 *
 * Exemplo:
 * 1|2026-05-06T18:00:00|Ana|500.0|200.0|1;300.0;150.0,2;100.0;50.0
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
                System.err.println("Aviso: nao foi possivel criar arquivo de dados: " + e.getMessage());
            }
        }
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

    public boolean deletar(int id) {
        List<Fechamento> todos = listarTodos();
        Collections.reverse(todos);
        boolean removido = todos.removeIf(f -> f.getId() == id);
        if (!removido) return false;
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(ARQUIVO, false), "UTF-8"))) {
            for (Fechamento f : todos) {
                bw.write(serializar(f));
                bw.newLine();
            }
            return true;
        } catch (IOException e) {
            System.err.println("Erro ao deletar: " + e.getMessage());
            return false;
        }
    }

    // ── Serialização ──────────────────────────────────────────────────────────

    private String serializar(Fechamento f) {
        StringBuilder maqStr = new StringBuilder();
        List<MaquinaCartao> maquinas = f.getMaquinas();
        for (int i = 0; i < maquinas.size(); i++) {
            if (i > 0) maqStr.append(SEP_MAQ);
            maqStr.append(maquinas.get(i).serializar());
        }
        return f.getId() + SEP + f.getDataHora() + SEP + f.getOperador()
                + SEP + f.getValDinheiro() + SEP + f.getValPix()
                + SEP + maqStr;
    }

    private Fechamento parsear(String linha) {
        try {
            String[] p = linha.split(SEP_REGEX, 6);
            if (p.length < 6) return null;
            int id                   = Integer.parseInt(p[0].trim());
            LocalDateTime dataHora   = LocalDateTime.parse(p[1].trim());
            String operador          = p[2].trim();
            double dinheiro          = Double.parseDouble(p[3].trim());
            double pix               = Double.parseDouble(p[4].trim());

            List<MaquinaCartao> maquinas = new ArrayList<>();
            String maqParte = p[5].trim();
            if (!maqParte.isEmpty()) {
                for (String maqStr : maqParte.split(SEP_MAQ)) {
                    maquinas.add(MaquinaCartao.desserializar(maqStr.trim()));
                }
            }

            return new Fechamento(id, dataHora, operador, dinheiro, pix, maquinas);
        } catch (Exception e) {
            System.err.println("Linha invalida ignorada: " + e.getMessage());
            return null;
        }
    }
}
