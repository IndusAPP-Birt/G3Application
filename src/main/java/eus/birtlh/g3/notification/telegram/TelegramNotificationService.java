package eus.birtlh.g3.notification.telegram;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

/**
 * Envía avisos en texto plano al chat central de Telegram.
 */
@Service
public class TelegramNotificationService {

    private final RestClient restClient;
    private final String botToken;
    private final String chatId;

    /**
     * Configura el bot y el chat de destino de los avisos.
     *
     * @param botToken token del bot configurado en {@code telegram.bot-token}
     * @param chatId   ID del chat configurado en {@code telegram.chat-id}
     */
    public TelegramNotificationService(
            @Value("${telegram.bot-token}") String botToken,
            @Value("${telegram.chat-id}") String chatId
    ) {
        // TODO: Configurar tiempos de espera de conexión y respuesta para limitar el bloqueo de los envíos.
        this.restClient = RestClient.create("https://api.telegram.org");
        this.botToken = botToken;
        this.chatId = chatId;
    }

    /**
     * Envía un mensaje de texto al chat central mediante la API de Telegram.
     *
     * @param text texto del aviso que se envía al chat
     * @throws org.springframework.web.client.RestClientException si falla el envío a Telegram
     */
    public void sendMessage(String text) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("chat_id", chatId);
        form.add("text", text);

        restClient.post()
                .uri("/bot{token}/sendMessage", botToken)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .toBodilessEntity();
    }
}
