package com.plazoleta.core.infrastructure.in.rest;

import com.plazoleta.core.domain.api.IDishServicePort;
import com.plazoleta.core.domain.model.Dish;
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
@RequestMapping("/api/v1/dishes")
@RequiredArgsConstructor
@Tag(name = "Platos / Menú", description = "Administración de carta por propietario y consulta de clientes")
public class DishController {

    private final IDishServicePort dishServicePort;

    @PostMapping
    @PreAuthorize("hasRole('PROPIETARIO')")
    @Operation(summary = "Crear plato en el restaurante del propietario")
    public ResponseEntity<Dish> createDish(@RequestBody Dish dish, Authentication auth) {
        Long ownerId = extractUserId(auth);
        return ResponseEntity.status(HttpStatus.CREATED).body(dishServicePort.createDish(dish, ownerId));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('PROPIETARIO')")
    @Operation(summary = "Modificar precio y descripción de un plato")
    public ResponseEntity<Dish> updateDish(@PathVariable Long id, @RequestBody Map<String, Object> body, Authentication auth) {
        Long ownerId = extractUserId(auth);
        Integer precio = body.get("precio") != null ? Integer.valueOf(body.get("precio").toString()) : null;
        String descripcion = body.get("descripcion") != null ? body.get("descripcion").toString() : null;
        return ResponseEntity.ok(dishServicePort.updateDish(id, precio, descripcion, ownerId));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('PROPIETARIO')")
    @Operation(summary = "Habilitar o deshabilitar un plato")
    public ResponseEntity<Dish> toggleStatus(@PathVariable Long id, @RequestParam Boolean activo, Authentication auth) {
        Long ownerId = extractUserId(auth);
        return ResponseEntity.ok(dishServicePort.toggleDishStatus(id, activo, ownerId));
    }

    @GetMapping("/restaurant/{restaurantId}")
    @Operation(summary = "Listar menú activo de un restaurante con filtro opcional por categoría")
    public ResponseEntity<List<Dish>> listByRestaurant(
            @PathVariable Long restaurantId,
            @RequestParam(required = false) String categoria) {
        return ResponseEntity.ok(dishServicePort.listDishesByRestaurant(restaurantId, categoria));
    }

    @SuppressWarnings("unchecked")
    private Long extractUserId(Authentication auth) {
        Map<String, Object> details = (Map<String, Object>) auth.getDetails();
        return Long.valueOf(details.get("userId").toString());
    }
}
