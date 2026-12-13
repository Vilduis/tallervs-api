package com.tallervs.notification;

import com.tallervs.config.AppProperties;
import com.tallervs.shared.exception.EmailDeliveryException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Envía los correos con la API HTTP de Resend (HTTPS, puerto 443).
 * No se usa SMTP porque Render bloquea los puertos SMTP salientes.
 */
@Slf4j
@Service
public class EmailService {

    private static final String RESEND_URL = "https://api.resend.com/emails";

    private final AppProperties properties;
    private final RestClient restClient;

    public EmailService(AppProperties properties, RestClient.Builder builder) {
        this.properties = properties;

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(5));
        requestFactory.setReadTimeout(Duration.ofSeconds(10));

        this.restClient = builder
                .baseUrl(RESEND_URL)
                .requestFactory(requestFactory)
                .defaultHeader("Authorization", "Bearer " + properties.mail().resendApiKey())
                .build();
    }

    public void sendTemporaryPassword(String toEmail, String technicianName, String tempPassword, String workshopName) {
        send(toEmail,
                "Tu acceso a " + workshopName + " en TallerVS",
                EmailTemplates.temporaryPassword(technicianName, toEmail, tempPassword, workshopName));
    }

    public void sendPasswordReset(String toEmail, String userName, String resetUrl, long validMinutes) {
        send(toEmail,
                "Restablece tu contraseña en TallerVS",
                EmailTemplates.passwordReset(userName, resetUrl, validMinutes));
    }

    private void send(String to, String subject, String html) {
        AppProperties.Mail mail = properties.mail();
        Map<String, Object> body = Map.of(
                "from", mail.fromName() + " <" + mail.from() + ">",
                "to", List.of(to),
                "subject", subject,
                "html", html);
        try {
            restClient.post()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();
            log.info("Correo '{}' enviado a {}", subject, to);
        } catch (RestClientResponseException e) {
            // Resend explica el motivo en el cuerpo (dominio sin verificar, API key inválida…).
            log.error("Resend rechazó el correo a {}: HTTP {} {}", to, e.getStatusCode().value(), e.getResponseBodyAsString());
            throw new EmailDeliveryException("No se pudo enviar el correo. Inténtalo de nuevo en unos minutos.", e);
        } catch (RestClientException e) {
            log.error("Fallo enviando correo a {}", to, e);
            throw new EmailDeliveryException("No se pudo enviar el correo. Inténtalo de nuevo en unos minutos.", e);
        }
    }
}
