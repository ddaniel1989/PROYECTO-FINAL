package com.plazoleta.trazabilidad.infrastructure.out.mongo;

import com.plazoleta.trazabilidad.domain.model.TraceabilityLog;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface ITraceabilityRepository extends MongoRepository<TraceabilityLog, String> {
    List<TraceabilityLog> findByIdPedidoOrderByFechaAsc(Long idPedido);
    List<TraceabilityLog> findByIdRestauranteOrderByFechaAsc(Long idRestaurante);
}
