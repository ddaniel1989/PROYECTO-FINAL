package com.plazoleta.core.infrastructure.out.jpa.adapter;

import com.plazoleta.core.domain.model.*;
import com.plazoleta.core.domain.spi.IPlazoletaPersistencePort;
import com.plazoleta.core.infrastructure.out.jpa.entity.*;
import com.plazoleta.core.infrastructure.out.jpa.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class PlazoletaJpaAdapter implements IPlazoletaPersistencePort {

    private final IRestaurantRepository restaurantRepo;
    private final IDishRepository dishRepo;
    private final IOrderRepository orderRepo;

    @Override
    public Restaurant saveRestaurant(Restaurant r) {
        RestaurantEntity e = RestaurantEntity.builder()
                .id(r.getId()).nombre(r.getNombre()).nit(r.getNit())
                .direccion(r.getDireccion()).telefono(r.getTelefono())
                .urlLogo(r.getUrlLogo()).idPropietario(r.getIdPropietario())
                .build();
        RestaurantEntity saved = restaurantRepo.save(e);
        r.setId(saved.getId());
        return r;
    }

    @Override
    public Optional<Restaurant> findRestaurantById(Long id) {
        return restaurantRepo.findById(id).map(this::toDomain);
    }

    @Override
    public List<Restaurant> findAllRestaurants() {
        return restaurantRepo.findAll().stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public Dish saveDish(Dish d) {
        DishEntity e = DishEntity.builder()
                .id(d.getId()).nombre(d.getNombre()).precio(d.getPrecio())
                .descripcion(d.getDescripcion()).urlImagen(d.getUrlImagen())
                .categoria(d.getCategoria()).activo(d.getActivo())
                .idRestaurante(d.getIdRestaurante())
                .build();
        DishEntity saved = dishRepo.save(e);
        d.setId(saved.getId());
        return d;
    }

    @Override
    public Optional<Dish> findDishById(Long id) {
        return dishRepo.findById(id).map(this::toDomain);
    }

    @Override
    public List<Dish> findDishesByRestaurant(Long restaurantId) {
        return dishRepo.findByIdRestaurante(restaurantId).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public Order saveOrder(Order o) {
        List<OrderItemEntity> items = o.getPlatos().stream().map(i -> OrderItemEntity.builder()
                .idPlato(i.getIdPlato()).nombrePlato(i.getNombrePlato())
                .cantidad(i.getCantidad()).precioUnitario(i.getPrecioUnitario())
                .build()).collect(Collectors.toList());

        OrderEntity e = OrderEntity.builder()
                .id(o.getId()).idCliente(o.getIdCliente())
                .correoCliente(o.getCorreoCliente()).celularCliente(o.getCelularCliente())
                .fecha(o.getFecha()).estado(o.getEstado())
                .idChef(o.getIdChef()).idRestaurante(o.getIdRestaurante())
                .pinSeguridad(o.getPinSeguridad()).platos(items)
                .build();
        OrderEntity saved = orderRepo.save(e);
        o.setId(saved.getId());
        return o;
    }

    @Override
    public Optional<Order> findOrderById(Long id) {
        return orderRepo.findById(id).map(this::toDomain);
    }

    @Override
    public List<Order> findOrdersByRestaurantAndStatus(Long restaurantId, OrderStatus status) {
        List<OrderEntity> list = (status == null)
                ? orderRepo.findByIdRestaurante(restaurantId)
                : orderRepo.findByIdRestauranteAndEstado(restaurantId, status);
        return list.stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Order> findOrdersByClient(Long clientId) {
        return orderRepo.findByIdCliente(clientId).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public boolean clientHasActiveOrder(Long clientId) {
        return orderRepo.existsByIdClienteAndEstadoIn(clientId,
                List.of(OrderStatus.PENDIENTE, OrderStatus.EN_PREPARACION, OrderStatus.LISTO));
    }

    private Restaurant toDomain(RestaurantEntity e) {
        return Restaurant.builder()
                .id(e.getId()).nombre(e.getNombre()).nit(e.getNit())
                .direccion(e.getDireccion()).telefono(e.getTelefono())
                .urlLogo(e.getUrlLogo()).idPropietario(e.getIdPropietario())
                .build();
    }

    private Dish toDomain(DishEntity e) {
        return Dish.builder()
                .id(e.getId()).nombre(e.getNombre()).precio(e.getPrecio())
                .descripcion(e.getDescripcion()).urlImagen(e.getUrlImagen())
                .categoria(e.getCategoria()).activo(e.getActivo())
                .idRestaurante(e.getIdRestaurante())
                .build();
    }

    private Order toDomain(OrderEntity e) {
        List<OrderItem> items = e.getPlatos() == null ? List.of() : e.getPlatos().stream().map(i -> OrderItem.builder()
                .idPlato(i.getIdPlato()).nombrePlato(i.getNombrePlato())
                .cantidad(i.getCantidad()).precioUnitario(i.getPrecioUnitario())
                .build()).collect(Collectors.toList());
        return Order.builder()
                .id(e.getId()).idCliente(e.getIdCliente())
                .correoCliente(e.getCorreoCliente()).celularCliente(e.getCelularCliente())
                .fecha(e.getFecha()).estado(e.getEstado())
                .idChef(e.getIdChef()).idRestaurante(e.getIdRestaurante())
                .pinSeguridad(e.getPinSeguridad()).platos(items)
                .build();
    }
}
