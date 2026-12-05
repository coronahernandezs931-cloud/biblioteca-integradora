package bot;

import java.util.Scanner;

public class ModoConsola {
    public static void main(String[] args) {
        LogicaBot logica = new LogicaBot();
        Scanner scanner = new Scanner(System.in);

        System.out.println("Bot en modo consola. Escribe 'menu' para ver comandos o 'salir' para terminar.");
        String mensaje = "";
        while (!mensaje.equalsIgnoreCase("salir")) {
            System.out.print("Tu: ");
            mensaje = scanner.nextLine();
            if (!mensaje.equalsIgnoreCase("salir")) {
                System.out.println("Bot:\n" + logica.responder(mensaje) + "\n");
            }
        }
        System.out.println("Bot apagado.");
        scanner.close();
    }
}
