package eus.birtlh.g3.notification.telegram;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class TelegramNotificationServiceTest {

    private static final String TOKEN = "token-de-prueba";
    private static final String CHAT = "123456";
    private static final String TEXTO = "Revisión de la válvula + bomba\nIncidencia INC0000001.";
    private static final String URL = "https://api.telegram.org/bot" + TOKEN + "/sendMessage";

    private MockRestServiceServer servidor;
    private TelegramNotificationService servicio;

    @BeforeEach
    void prepararServidorSimulado() {
        servicio = new TelegramNotificationService(TOKEN, CHAT);
        RestClient cliente = (RestClient) ReflectionTestUtils.getField(servicio, "restClient");
        RestClient.Builder builder = cliente.mutate();
        servidor = MockRestServiceServer.bindTo(builder).build();
        ReflectionTestUtils.setField(servicio, "restClient", builder.build());
    }

    @Test
    @DisplayName("Telegram recibe un formulario con el chat configurado y el texto del aviso")
    void enviarMensaje_publicaElFormularioConElChatYElTexto() {
        var formulario = new LinkedMultiValueMap<String, String>();
        formulario.add("chat_id", CHAT);
        formulario.add("text", TEXTO);
        servidor.expect(requestTo(URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(content().formData(formulario))
                .andRespond(withSuccess());

        servicio.sendMessage(TEXTO);

        servidor.verify();
    }

    @Test
    @DisplayName("El servicio propaga el estado HTTP cuando Telegram rechaza el envío")
    void enviarMensaje_propagaElErrorHttp() {
        servidor.expect(requestTo(URL)).andRespond(withStatus(HttpStatus.BAD_REQUEST));

        assertThatThrownBy(() -> servicio.sendMessage(TEXTO))
                .isInstanceOfSatisfying(RestClientResponseException.class,
                        error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));

        servidor.verify();
    }
}
