# Sistema Integral de Plazoleta de Comidas (Microservicios Java + Frontend)

Proyecto completo desarrollado bajo **Arquitectura Hexagonal (Ports & Adapters)**, **Spring Boot 3 (Java 17)**, **Spring Security + JWT**, **OpenAPI / Swagger**, **Pruebas Unitarias (JUnit 5 + Mockito)**, **Docker Compose** y un **Portal Web Frontend (HTML5 / Bootstrap 5 / JS)** integrado para probar todos los flujos de extremo a extremo.

## Estructura de Repositorios / Módulos
1. `ms-usuarios`: Gestión de roles (Administrador, Propietario, Empleado, Cliente), autenticación JWT, validaciones de cédula, correo, celular y mayoría de edad (MySQL).
2. `ms-plazoleta`: Gestión de restaurantes, platos/menús, flujo completo de pedidos (`PENDIENTE`, `EN_PREPARACION`, `LISTO`, `ENTREGADO`, `CANCELADO`), validación de pedido único activo y PIN de seguridad (MySQL).
3. `ms-trazabilidad`: Historial de cambios de estado, cálculo de tiempos de duración por pedido y tiempos promedio por empleado/restaurante (MongoDB).
4. `ms-mensajeria`: Envío de notificaciones SMS / WhatsApp (simulación lista para conectar con Twilio/AWS SNS) con el PIN de entrega.
5. `frontend-plazoleta`: Interfaz web SPA ligera para interactuar con todos los microservicios según el rol autenticado.

## Ejecución Rápida
1. Levantar bases de datos: `docker-compose up -d`
2. Ejecutar cada microservicio con `./mvnw spring-boot:run` (o desde tu IDE favorito).
3. Abrir `frontend-plazoleta/index.html` (o servirlo con Live Server / `python3 -m http.server 5500`).
4. Consultar documentación OpenAPI en:
   - Usuarios: `http://localhost:8081/swagger-ui.html`
   - Plazoleta: `http://localhost:8082/swagger-ui.html`
   - Trazabilidad: `http://localhost:8083/swagger-ui.html`
   - Mensajería: `http://localhost:8084/swagger-ui.html`
