package com.plazoleta.core.infrastructure.in.rest;

import com.plazoleta.core.domain.api.IOrderServicePort;
import com.plazoleta.core.domain.model.Order;
import com.plazoleta.core.domain.model.OrderStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Pedidos", description = "Ciclo completo de pedidos de clientes y gestión en cocina")
public class OrderController {

    private final IOrderServicePort orderServicePort;

    @PostMapping
    @PreAuthorize("hasRole('CLIENTE')")
    @Operation(summary = "Realizar un nuevo pedido (Solo Cliente)")
    public ResponseEntity<Order> createOrder(@RequestBody Order order, Authentication auth) {
        Map<String, Object> details = extractDetails(auth);
        order.setIdCliente(Long.valueOf(details.get("userId").toString()));
        order.setCorreoCliente(details.get("email").toString());
        return ResponseEntity.status(HttpStatus.CREATED).body(orderServicePort.createOrder(order));
    }

    @GetMapping("/restaurant/{restaurantId}")
    @PreAuthorize("hasAnyRole('EMPLEADO', 'PROPIETARIO')")
    @Operation(summary = "Listar pedidos por restaurante y estado")
    public ResponseEntity<List<Order>> listByRestaurant(
            @PathVariable Long restaurantId,
            @RequestParam(required = false) OrderStatus status) {
        return ResponseEntity.ok(orderServicePort.listOrdersByRestaurantAndStatus(restaurantId, status));
    }

    @GetMapping("/my-orders")
    @PreAuthorize("hasRole('CLIENTE')")
    @Operation(summary = "Listar pedidos del cliente autenticado")
    public ResponseEntity<List<Order>> listMyOrders(Authentication auth) {
        Long clientId = Long.valueOf(extractDetails(auth).get("userId").toString());
        return ResponseEntity.ok(orderServicePort.listOrdersByClient(clientId));
    }

    @PatchMapping("/{orderId}/assign")
    @PreAuthorize("hasRole('EMPLEADO')")
    @Operation(summary = "Empleado se asigna pedido como Chef (PENDIENTE -> EN_PREPARACION)")
    public ResponseEntity<Order> assignOrder(@PathVariable Long orderId, Authentication auth) {
        Map<String, Object> details = extractDetails(auth);
        Long chefId = Long.valueOf(details.get("userId").toString());
        Long restaurantId = Long.valueOf(details.get("idRestaurante").toString());
        return ResponseEntity.ok(orderServicePort.assignOrderToChef(orderId, chefId, restaurantId));
    }

    @PatchMapping("/{orderId}/ready")
    @PreAuthorize("hasRole('EMPLEADO')")
    @Operation(summary = "Marcar pedido como LISTO y enviar PIN vía SMS (EN_PREPARACION -> LISTO)")
    public ResponseEntity<Order> markReady(@PathVariable Long orderId, Authentication auth) {
        Long chefId = Long.valueOf(extractDetails(auth).get("userId").toString());
        return ResponseEntity.ok(orderServicePort.markOrderReady(orderId, chefId));
    }

    @PatchMapping("/{orderId}/deliver")
    @PreAuthorize("hasRole('EMPLEADO')")
    @Operation(summary = "Entregar pedido validando PIN de seguridad (LISTO -> ENTREGADO)")
    public ResponseEntity<Order> deliverOrder(@PathVariable Long orderId, @RequestParam String pin) {
        return ResponseEntity.ok(orderServicePort.deliverOrder(orderId, pin));
    }

    @PatchMapping("/{orderId}/cancel")
    @PreAuthorize("hasRole('CLIENTE')")
    @Operation(summary = "Cancelar pedido si sigue en estado PENDIENTE (Solo Cliente)")
    public ResponseEntity<Order> cancelOrder(@PathVariable Long orderId, Authentication auth) {
        Long clientId = Long.valueOf(extractDetails(auth).get("userId").toString());
        return ResponseEntity.ok(orderServicePort.cancelOrder(orderId, clientId));
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> extractDetails(Authentication auth) {
        return (Map<String, Object>) auth.getDetails();
    }
}
