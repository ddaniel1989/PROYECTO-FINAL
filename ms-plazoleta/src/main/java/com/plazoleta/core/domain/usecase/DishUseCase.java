package com.plazoleta.core.domain.usecase;

import com.plazoleta.core.domain.api.IDishServicePort;
import com.plazoleta.core.domain.exception.DomainException;
import com.plazoleta.core.domain.model.Dish;
import com.plazoleta.core.domain.model.Restaurant;
import com.plazoleta.core.domain.spi.IPlazoletaPersistencePort;

import java.util.List;
import java.util.stream.Collectors;

public class DishUseCase implements IDishServicePort {

    private final IPlazoletaPersistencePort persistencePort;

    public DishUseCase(IPlazoletaPersistencePort persistencePort) {
        this.persistencePort = persistencePort;
    }

    @Override
    public Dish createDish(Dish dish, Long ownerId) {
        Restaurant restaurant = persistencePort.findRestaurantById(dish.getIdRestaurante())
                .orElseThrow(() -> new DomainException("Restaurante no encontrado."));
        if (!restaurant.getIdPropietario().equals(ownerId)) {
            throw new DomainException("Solo el propietario del restaurante puede crear platos en este menú.");
        }
        if (dish.getPrecio() == null || dish.getPrecio() <= 0) {
            throw new DomainException("El precio del plato debe ser un entero mayor a 0.");
        }
        dish.setActivo(true);
        return persistencePort.saveDish(dish);
    }

    @Override
    public Dish updateDish(Long dishId, Integer precio, String descripcion, Long ownerId) {
        Dish dish = persistencePort.findDishById(dishId)
                .orElseThrow(() -> new DomainException("Plato no encontrado."));
        Restaurant restaurant = persistencePort.findRestaurantById(dish.getIdRestaurante())
                .orElseThrow(() -> new DomainException("Restaurante no encontrado."));
        if (!restaurant.getIdPropietario().equals(ownerId)) {
            throw new DomainException("No eres propietario de este restaurante.");
        }
        if (precio != null && precio <= 0) {
            throw new DomainException("El precio debe ser mayor a 0.");
        }
        if (precio != null) dish.setPrecio(precio);
        if (descripcion != null && !descripcion.isBlank()) dish.setDescripcion(descripcion);
        return persistencePort.saveDish(dish);
    }

    @Override
    public Dish toggleDishStatus(Long dishId, Boolean activo, Long ownerId) {
        Dish dish = persistencePort.findDishById(dishId)
                .orElseThrow(() -> new DomainException("Plato no encontrado."));
        Restaurant restaurant = persistencePort.findRestaurantById(dish.getIdRestaurante())
                .orElseThrow(() -> new DomainException("Restaurante no encontrado."));
        if (!restaurant.getIdPropietario().equals(ownerId)) {
            throw new DomainException("No eres propietario de este restaurante.");
        }
        dish.setActivo(activo);
        return persistencePort.saveDish(dish);
    }

    @Override
    public List<Dish> listDishesByRestaurant(Long restaurantId, String categoria) {
        List<Dish> dishes = persistencePort.findDishesByRestaurant(restaurantId);
        return dishes.stream()
                .filter(d -> Boolean.TRUE.equals(d.getActivo()))
                .filter(d -> categoria == null || categoria.isBlank() || d.getCategoria().equalsIgnoreCase(categoria))
                .collect(Collectors.toList());
    }
}
