package com.plazoleta.trazabilidad.domain.usecase;

import com.plazoleta.trazabilidad.domain.model.TraceabilityLog;
import com.plazoleta.trazabilidad.infrastructure.out.mongo.ITraceabilityRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

class TraceabilityServiceTest {

    @Test
    void getRestaurantEfficiencyReport_CalculatesDuration() {
        ITraceabilityRepository repo = Mockito.mock(ITraceabilityRepository.class);
        TraceabilityService service = new TraceabilityService(repo);

        LocalDateTime t1 = LocalDateTime.of(2026, 11, 25, 12, 0, 0);
        LocalDateTime t2 = LocalDateTime.of(2026, 11, 25, 12, 15, 0);

        when(repo.findByIdRestauranteOrderByFechaAsc(1L)).thenReturn(List.of(
                TraceabilityLog.builder().idPedido(100L).idRestaurante(1L).fecha(t1).estadoNuevo("PENDIENTE").build(),
                TraceabilityLog.builder().idPedido(100L).idRestaurante(1L).idEmpleado(5L).fecha(t2).estadoNuevo("ENTREGADO").build()
        ));

        List<Map<String, Object>> report = service.getRestaurantEfficiencyReport(1L);
        assertEquals(1, report.size());
        assertEquals(900L, report.get(0).get("duracionSegundos"));
    }
}
