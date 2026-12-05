package bot;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class ConexionBot extends TelegramLongPollingBot {

    private final LogicaBot logica = new LogicaBot();

    @Override
    public String getBotUsername() {
        // -> UNICA LINEA QUE CAMBIAS AQUI: el username de tu bot de BotFather, sin la @
        return "AQUI_VA_EL_NOMBRE_DE_TU_BOT";
    }

    @Override
    public String getBotToken() {
        // El token se lee del archivo token.txt (NO se sube a GitHub).
        // Coloca token.txt en la carpeta bot-telegram, junto al pom.xml.
        try {
            return Files.readString(buscarArchivo("token.txt"), StandardCharsets.UTF_8).trim();
        } catch (IOException e) {
            throw new RuntimeException(
                    "No se encontro el archivo token.txt. Crealo dentro de bot-telegram junto al pom.xml.");
        }
    }

    static Path buscarArchivo(String nombre) {
        Path directo = Path.of(nombre);
        if (Files.exists(directo)) {
            return directo;
        }
        Path enBotTelegram = Path.of("bot-telegram", nombre);
        if (Files.exists(enBotTelegram)) {
            return enBotTelegram;
        }
        return directo;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String chatId = update.getMessage().getChatId().toString();
            String texto = update.getMessage().getText();

            String respuesta = logica.responder(texto);

            SendMessage mensaje = new SendMessage(chatId, respuesta);
            try {
                execute(mensaje);
            } catch (TelegramApiException e) {
                e.printStackTrace();
            }
        }
    }
}
