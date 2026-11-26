package com.plazoleta.trazabilidad.infrastructure.in.rest;

import com.plazoleta.trazabilidad.domain.model.TraceabilityLog;
import com.plazoleta.trazabilidad.domain.usecase.TraceabilityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/traceability")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Tag(name = "Trazabilidad y Métricas", description = "Historial de estados en MongoDB y eficiencia de pedidos")
public class TraceabilityController {

    private final TraceabilityService service;

    @PostMapping
    @Operation(summary = "Registrar cambio de estado de un pedido")
    public ResponseEntity<TraceabilityLog> registerTrace(@RequestBody TraceabilityLog log) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.saveLog(log));
    }

    @GetMapping("/order/{orderId}")
    @Operation(summary = "Consultar historial completo de estados de un pedido (Cliente)")
    public ResponseEntity<List<TraceabilityLog>> getOrderTrace(@PathVariable Long orderId) {
        return ResponseEntity.ok(service.getOrderTrace(orderId));
    }

    @GetMapping("/restaurant/{restaurantId}/efficiency")
    @Operation(summary = "Ver tiempos de duración de cada pedido por restaurante (Propietario)")
    public ResponseEntity<List<Map<String, Object>>> getRestaurantEfficiency(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(service.getRestaurantEfficiencyReport(restaurantId));
    }
}
