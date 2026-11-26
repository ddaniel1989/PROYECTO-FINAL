package com.plazoleta.core.infrastructure.out.http;

import com.plazoleta.core.domain.model.Order;
import com.plazoleta.core.domain.model.OrderStatus;
import com.plazoleta.core.domain.spi.IExternalIntegrationPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class ExternalIntegrationAdapter implements IExternalIntegrationPort {

    private final RestTemplate restTemplate;

    @Value("${services.usuarios-url}")
    private String usuariosUrl;

    @Value("${services.trazabilidad-url}")
    private String trazabilidadUrl;

    @Value("${services.mensajeria-url}")
    private String mensajeriaUrl;

    @Override
    public boolean isUserOwner(Long userId) {
        try {
            Map<?, ?> response = restTemplate.getForObject(usuariosUrl + "/api/v1/users/" + userId, Map.class);
            return response != null && "PROPIETARIO".equals(response.get("rol"));
        } catch (Exception e) {
            log.error("Error validando rol propietario en ms-usuarios: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public void sendSmsNotification(String phone, String message) {
        try {
            Map<String, String> payload = Map.of("telefono", phone != null ? phone : "+573000000000", "mensaje", message);
            restTemplate.postForObject(mensajeriaUrl + "/api/v1/notifications/sms", payload, Void.class);
        } catch (Exception e) {
            log.warn("No se pudo contactar ms-mensajeria (continuando flujo): {}", e.getMessage());
        }
    }

    @Override
    public void registerTraceability(Order order, OrderStatus previousStatus, OrderStatus newStatus) {
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("idPedido", order.getId());
            payload.put("idCliente", order.getIdCliente());
            payload.put("correoCliente", order.getCorreoCliente());
            payload.put("idRestaurante", order.getIdRestaurante());
            payload.put("idEmpleado", order.getIdChef());
            payload.put("estadoAnterior", previousStatus != null ? previousStatus.name() : "CREADO");
            payload.put("estadoNuevo", newStatus.name());
            restTemplate.postForObject(trazabilidadUrl + "/api/v1/traceability", payload, Void.class);
        } catch (Exception e) {
            log.warn("No se pudo registrar trazabilidad en ms-trazabilidad: {}", e.getMessage());
        }
    }
}
