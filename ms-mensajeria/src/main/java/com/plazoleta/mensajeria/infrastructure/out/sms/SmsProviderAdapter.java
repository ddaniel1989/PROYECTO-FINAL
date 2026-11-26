package com.plazoleta.mensajeria.infrastructure.out.sms;

import com.plazoleta.mensajeria.domain.spi.INotificationSenderPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class SmsProviderAdapter implements INotificationSenderPort {

    @Override
    public void sendMessage(String destinationPhone, String message) {
        // Aquí se integra AWS SNS, Twilio SDK o WhatsApp Business API.
        // Para entorno local/pruebas, registramos la notificación en consola con visibilidad clara.
        log.info("======================================================");
        log.info("[SMS / WHATSAPP ENVIADO] Destino: {}", destinationPhone);
        log.info("[CONTENIDO]: {}", message);
        log.info("======================================================");
    }
}
