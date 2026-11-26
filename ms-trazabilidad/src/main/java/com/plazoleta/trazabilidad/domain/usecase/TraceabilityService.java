package com.plazoleta.trazabilidad.domain.usecase;

import com.plazoleta.trazabilidad.domain.model.TraceabilityLog;
import com.plazoleta.trazabilidad.infrastructure.out.mongo.ITraceabilityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TraceabilityService {

    private final ITraceabilityRepository repository;

    public TraceabilityLog saveLog(TraceabilityLog log) {
        log.setFecha(LocalDateTime.now());
        return repository.save(log);
    }

    public List<TraceabilityLog> getOrderTrace(Long orderId) {
        return repository.findByIdPedidoOrderByFechaAsc(orderId);
    }

    // Cálculo de tiempos de duración por pedido para el Propietario
    public List<Map<String, Object>> getRestaurantEfficiencyReport(Long restaurantId) {
        List<TraceabilityLog> allLogs = repository.findByIdRestauranteOrderByFechaAsc(restaurantId);
        Map<Long, List<TraceabilityLog>> groupedByOrder = allLogs.stream()
                .collect(Collectors.groupingBy(TraceabilityLog::getIdPedido));

        List<Map<String, Object>> report = new ArrayList<>();
        for (Map.Entry<Long, List<TraceabilityLog>> entry : groupedByOrder.entrySet()) {
            List<TraceabilityLog> logs = entry.getValue();
            LocalDateTime start = logs.get(0).getFecha();
            LocalDateTime end = logs.get(logs.size() - 1).getFecha();
            String finalStatus = logs.get(logs.size() - 1).getEstadoNuevo();
            Long employeeId = logs.stream()
                    .map(TraceabilityLog::getIdEmpleado)
                    .filter(Objects::nonNull)
                    .findFirst().orElse(null);

            long seconds = Duration.between(start, end).getSeconds();
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("idPedido", entry.getKey());
            item.put("idEmpleado", employeeId);
            item.put("estadoActual", finalStatus);
            item.put("horaInicio", start);
            item.put("horaFin", end);
            item.put("duracionSegundos", seconds);
            item.put("duracionMinutos", Math.round((seconds / 60.0) * 100.0) / 100.0);
            report.add(item);
        }
        return report;
    }
}
