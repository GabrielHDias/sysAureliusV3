package fechamento.util;

import java.util.Scanner;

public class EntradaUtil {
    private static final Scanner scanner = new Scanner(System.in);

    public static double lerDouble(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String linha = scanner.nextLine().trim().replace(",", ".");
            try {
                double valor = Double.parseDouble(linha);
                if (valor < 0) {
                    System.out.println("  ⚠ Valor não pode ser negativo. Tente novamente.");
                    continue;
                }
                return valor;
            } catch (NumberFormatException e) {
                System.out.println("  ⚠ Valor inválido. Use números (ex: 150.50). Tente novamente.");
            }
        }
    }

    public static int lerInt(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String linha = scanner.nextLine().trim();
            try {
                return Integer.parseInt(linha);
            } catch (NumberFormatException e) {
                System.out.println("  ⚠ Entrada inválida. Digite um número inteiro.");
            }
        }
    }

    public static String lerString(String mensagem) {
        String entrada = "";
        while (entrada.isBlank()) {
            System.out.print(mensagem);
            entrada = scanner.nextLine().trim();
            if (entrada.isBlank()) {
                System.out.println("  ⚠ Entrada não pode ser vazia.");
            }
        }
        return entrada;
    }

    public static void pausar() {
        System.out.print("\nPressione Enter para continuar...");
        scanner.nextLine();
    }
}
