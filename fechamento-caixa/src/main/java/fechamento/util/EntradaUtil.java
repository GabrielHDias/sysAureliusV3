package fechamento.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class EntradaUtil {
    private static final Scanner scanner = new Scanner(System.in);
    private static final DateTimeFormatter FMT_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static double lerDouble(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String linha = scanner.nextLine().trim().replace(",", ".");
            try {
                double valor = Double.parseDouble(linha);
                if (valor < 0) { System.out.println("  Valor nao pode ser negativo."); continue; }
                return valor;
            } catch (NumberFormatException e) {
                System.out.println("  Valor invalido. Use numeros (ex: 150.50).");
            }
        }
    }

    public static int lerInt(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String linha = scanner.nextLine().trim();
            try { return Integer.parseInt(linha); }
            catch (NumberFormatException e) { System.out.println("  Digite um numero inteiro."); }
        }
    }

    public static String lerString(String mensagem) {
        String entrada = "";
        while (entrada.isBlank()) {
            System.out.print(mensagem);
            entrada = scanner.nextLine().trim();
            if (entrada.isBlank()) System.out.println("  Entrada nao pode ser vazia.");
        }
        return entrada;
    }

    /**
     * Pergunta se a data é hoje ou outro dia.
     * Retorna a data escolhida.
     */
    public static LocalDate lerDataVenda() {
        System.out.println("  A data das vendas e hoje? (s/n): ");
        String resp = lerString("  Resposta: ");
        if (resp.equalsIgnoreCase("s")) {
            return LocalDate.now();
        }
        return lerData("  Informe a data das vendas (dd/MM/yyyy): ");
    }

    public static LocalDate lerData(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String linha = scanner.nextLine().trim();
            try {
                return LocalDate.parse(linha, FMT_DATA);
            } catch (DateTimeParseException e) {
                System.out.println("  Data invalida. Use o formato dd/MM/yyyy.");
            }
        }
    }

    public static void pausar() {
        System.out.print("\nPressione Enter para continuar...");
        scanner.nextLine();
    }
}
