package com.plazoleta.mensajeria.infrastructure.in.rest;

import com.plazoleta.mensajeria.domain.spi.INotificationSenderPort;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/notifications")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Tag(name = "Mensajería", description = "Envío de PIN de seguridad vía SMS / WhatsApp")
public class NotificationController {

    private final INotificationSenderPort senderPort;

    @PostMapping("/sms")
    @Operation(summary = "Enviar mensaje SMS o WhatsApp al cliente")
    public ResponseEntity<Map<String, String>> sendSms(@RequestBody Map<String, String> payload) {
        String phone = payload.get("telefono");
        String msg = payload.get("mensaje");
        senderPort.sendMessage(phone, msg);
        return ResponseEntity.ok(Map.of("status", "ENVIADO", "telefono", phone));
    }
}
