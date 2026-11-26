package com.plazoleta.core.infrastructure.in.rest;

import com.plazoleta.core.domain.api.IRestaurantServicePort;
import com.plazoleta.core.domain.model.Restaurant;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/restaurants")
@RequiredArgsConstructor
@Tag(name = "Restaurantes", description = "Gestión y consulta de restaurantes de la plazoleta")
public class RestaurantController {

    private final IRestaurantServicePort restaurantServicePort;

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Crear un nuevo restaurante (Solo Administrador)")
    public ResponseEntity<Restaurant> createRestaurant(@RequestBody Restaurant restaurant) {
        return ResponseEntity.status(HttpStatus.CREATED).body(restaurantServicePort.createRestaurant(restaurant));
    }

    @GetMapping
    @Operation(summary = "Listar todos los restaurantes disponibles")
    public ResponseEntity<List<Restaurant>> listRestaurants() {
        return ResponseEntity.ok(restaurantServicePort.listRestaurants());
    }
}
