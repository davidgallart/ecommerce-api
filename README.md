# Ecommerce API

## Made by: [David Gallart](https://davidgallart.es)

<p>
  <img alt="Java 21" src="https://img.shields.io/badge/Java_21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white">
  <img alt="Spring Boot 4.2" src="https://img.shields.io/badge/Spring_Boot_4.2-6DB33F?style=for-the-badge&logo=springboot&logoColor=white">
  <img alt="PostgreSQL 16" src="https://img.shields.io/badge/PostgreSQL_16-4169E1?style=for-the-badge&logo=postgresql&logoColor=white">
  <img alt="JWT" src="https://img.shields.io/badge/JWT-000000?style=for-the-badge&logo=jsonwebtokens&logoColor=white">
  <img alt="Docker" src="https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white">
  <img alt="Grafana" src="https://img.shields.io/badge/Grafana-F46800?style=for-the-badge&logo=grafana&logoColor=white">
</p>

<details>
<summary><b>🇪🇸 Leer en español</b></summary>

API REST de una tienda online: catálogo público, carrito, direcciones, checkout, pedidos, pagos simulados y gestión de
usuarios con roles. Hecha con Spring Boot siguiendo una arquitectura hexagonal.

- **App desplegada:** [ecommerce-api.davidgallart.es](https://ecommerce-api.davidgallart.es/) (la raíz redirige a Swagger UI)
- **Documentación de la API:** [Swagger UI](https://ecommerce-api.davidgallart.es/swagger-ui.html) · [OpenAPI en JSON](https://ecommerce-api.davidgallart.es/v3/api-docs)

## Stack tecnológico

| Área                 | Tecnología                                                     |
|----------------------|----------------------------------------------------------------|
| Lenguaje / framework | Java 21, Spring Boot 4.2                                       |
| Persistencia         | PostgreSQL 16, Spring Data JPA / Hibernate, Flyway             |
| Seguridad            | Spring Security, JWT (jjwt), Argon2id, rate limit con Bucket4j |
| Mapeo                | MapStruct, Lombok                                              |
| Documentación        | springdoc-openapi (Swagger UI)                                 |
| Observabilidad       | Spring Boot Actuator, Micrometer, Prometheus, Grafana          |
| Pruebas de carga     | k6                                                             |
| Despliegue           | Docker, Render (app) + Neon (Postgres)                         |

## Funcionalidades

- **Auth**: Registro (se puede desactivar en producción) y login con JWT y refresh token de un solo uso.
- **Usuarios**: Roles `CUSTOMER` y `ADMIN`. Cada usuario edita su perfil y el admin gestiona a todos.
- **Catálogo**: Productos y categorías, con búsqueda por nombre, SKU, slug y categoría, paginación y orden.
- **Carrito**: Añadir, modificar y quitar productos, comprobando el stock y que el producto esté activo.
- **Direcciones**: CRUD de las direcciones de envío del usuario.
- **Checkout y pedidos**: El carrito se convierte en un pedido con una copia de la dirección. Estados:
  `PENDING → PAID → SHIPPED → DELIVERED` y `PENDING → CANCELLED`. Al cancelar se devuelve el stock.
- **Pagos (simulados)**: Tarjeta, PayPal o contra reembolso. No se cobra dinero real: las tarjetas de prueba se procesan
  como si fueran reales. El admin puede reembolsar un pedido pagado, lo que lo cancela y devuelve el stock.

## Arquitectura

Hexagonal (puertos y adaptadores):

```
src/main/java/com/david/ecommerce
├── domain           # Modelos, excepciones de dominio y puertos (interfaces). Sin código del framework.
├── application      # Casos de uso / servicios que orquestan el dominio a través de los puertos.
└── infrastructure   # Adaptadores: controladores REST, persistencia JPA, seguridad, pagos, configuración.
```

Los controladores llaman a los casos de uso, los casos de uso a los puertos y la infraestructura implementa los puertos.
Las entidades JPA no salen de la capa de persistencia: los controladores devuelven DTOs.

## Decisiones de diseño

- **Dinero en unidades mínimas**: Los importes se guardan en céntimos (`bigint`) y se convierten según la moneda en el
  dominio (`EUR`/`USD` con 2 decimales, `JPY` con 0).
- **Stock atómico**: El checkout ejecuta `UPDATE ... SET stock = stock - :q WHERE stock >= :q`; si no se actualiza
  ninguna fila, responde 422 y hace rollback. Los cambios de estado son condicionales, así que dos cancelaciones
  simultáneas no devuelven el stock dos veces.
- **Catálogo público solo con lo activo**: Los productos y categorías inactivos devuelven 404; el admin ve y gestiona
  todo desde sus propios endpoints.
- **Un solo pago correcto por pedido**, garantizado con un índice único parcial.
- **Borrado lógico de usuarios**: Un usuario inactivo no puede hacer login y sus tokens dejan de valer; sus pedidos se
  conservan.
- **Login sin enumeración de usuarios**: Mismo error `Invalid credentials` y comprobación Argon2 en tiempo constante,
  exista o no el email.
- **Rate limit por la IP real del cliente**: 50 peticiones/min en general, 3/min en `/auth/**` y 5/min en pagos. Detrás
  de un proxy, la IP sale de una cabecera configurable (`True-Client-IP` en Render).
- **Esquema gestionado solo por Flyway** (`ddl-auto=validate`).

## Cómo levantarla

### Requisitos

- Docker y Docker Compose
- JDK 21 (solo para ejecutar la app fuera de Docker)

### Opción 1: todo con Docker Compose

```bash
cp .env.example .env      # y rellenar los valores
docker compose up --build
```

| Servicio                            | URL                   |
|-------------------------------------|-----------------------|
| API + Swagger UI                    | http://localhost:8080 |
| Prometheus                          | http://localhost:9090 |
| Grafana (dashboard "Ecommerce API") | http://localhost:3001 |

### Opción 2: la app en local

```bash
cp .env.example .env
docker compose up -d postgres
./mvnw spring-boot:run
```

La app lee el `.env` al arrancar. Ahí, `DB_URL` tiene que apuntar a `localhost`
(`jdbc:postgresql://localhost:5432/<DB_NAME>`).

### Primer acceso

Al arrancar se crea un admin con `ADMIN_EMAIL` / `ADMIN_PASSWORD`. Con `APP_SEED_DEMO_USERS=true` también se crean
`user1..5@demo.local` con `DEMO_USER_PASSWORD`. Si ya existe un admin, no se crea nada.

Haz login con `POST /auth/login`, copia el token y pégalo en el botón **Authorize** de Swagger UI.

## Variables de entorno

Todas las variables están en `.env.example`. Las que hay que rellenar:

| Variable | Descripción |
|---|---|
| `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`, `DB_URL` | Conexión a la base de datos |
| `JWT_SECRET` | Clave para firmar los tokens (mínimo 32 caracteres) |
| `JWT_EXP_MINUTES` | Duración del token de acceso en minutos |
| `REFRESH_TOKEN_EXP_DAYS` | Duración del refresh token en días |
| `SESSION_MAX_DAYS` | Días máximos de una sesión antes de tener que volver a hacer login |
| `ADMIN_SESSION_MAX_DAYS` | Lo mismo para los administradores |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | Admin que se crea al arrancar |
| `METRICS_PASSWORD` | Contraseña de `/actuator/prometheus` |

## Tests

```bash
./mvnw test     # tests unitarios
./mvnw verify   # unitarios + integración (necesita Docker)
```

Tests unitarios de servicios, reglas de dominio, seguridad y repositorios. Los tests de integración levantan un
PostgreSQL temporal con Testcontainers.

## Monitorización y pruebas de carga

Grafana viene con un dashboard "Ecommerce API" listo para usar. Para lanzar una prueba de carga con k6 (antes, carga `k6/seed.sql`):

```bash
docker compose --profile k6 run --rm k6
```

## Despliegue

Desplegada en **Render** (Docker) con una base de datos PostgreSQL en **Neon**.

</details>

REST API for an online store: public catalog, cart, addresses, checkout, orders, simulated payments and user management
with roles. Built with Spring Boot following a hexagonal architecture.

- **Deployed app:** [ecommerce-api.davidgallart.es](https://ecommerce-api.davidgallart.es/) (the root redirects to Swagger UI)
- **API docs:** [Swagger UI](https://ecommerce-api.davidgallart.es/swagger-ui.html) · [OpenAPI JSON](https://ecommerce-api.davidgallart.es/v3/api-docs)

## Tech stack

| Area                 | Technology                                                    |
|----------------------|---------------------------------------------------------------|
| Language / framework | Java 21, Spring Boot 4.2                                      |
| Persistence          | PostgreSQL 16, Spring Data JPA / Hibernate, Flyway            |
| Security             | Spring Security, JWT (jjwt), Argon2id, Bucket4j rate limiting |
| Mapping              | MapStruct, Lombok                                             |
| Docs                 | springdoc-openapi (Swagger UI)                                |
| Observability        | Spring Boot Actuator, Micrometer, Prometheus, Grafana         |
| Load testing         | k6                                                            |
| Deployment           | Docker, Render (app) + Neon (Postgres)                        |

## Features

- **Auth**: Registration (can be turned off in production) and login with a JWT and single-use refresh tokens.
- **Users**: `CUSTOMER` and `ADMIN` roles. Users can edit their own profile; admins manage everyone.
- **Catalog**: Products and categories, with search by name, SKU, slug and category, pagination and sorting.
- **Cart**: Add, update and remove items, with stock and product status checks.
- **Addresses**: CRUD of the user's shipping addresses.
- **Checkout and orders**: The cart becomes an order with an address snapshot. Status flow:
  `PENDING → PAID → SHIPPED → DELIVERED`, and `PENDING → CANCELLED`. Cancelling returns the stock.
- **Payments (simulated)**: Card, PayPal or cash on delivery. No real money is charged: test cards are processed as if
  they were real. Admins can refund a paid order, which cancels it and restores stock.

## Architecture

Hexagonal (ports and adapters):

```
src/main/java/com/david/ecommerce
├── domain           # Models, domain exceptions and ports (interfaces). No framework code.
├── application      # Use cases / services that orchestrate the domain through ports.
└── infrastructure   # Adapters: REST controllers, JPA persistence, security, payments, config.
```

Controllers talk to use cases, use cases talk to ports, and infrastructure implements the ports. JPA entities never
leave the persistence layer: controllers return DTOs.

## Design decisions

- **Money in minor units**: Amounts are stored as `bigint` cents and converted per currency in the domain (`EUR`/`USD`
  with 2 decimals, `JPY` with 0).
- **Atomic stock**: Checkout runs `UPDATE ... SET stock = stock - :q WHERE stock >= :q`; if no row is updated, the
  request fails with 422 and rolls back. Status changes are conditional, so two concurrent cancellations cannot restore
  stock twice.
- **Public catalog shows only active items**: Inactive products and categories return 404; admins see and manage
  everything from their own endpoints.
- **One successful payment per order**, enforced with a partial unique index.
- **Soft delete for users**: Inactive users cannot log in and their tokens stop working; their orders are kept.
- **Login without user enumeration**: The same `Invalid credentials` error and a constant-time Argon2 check whether or
  not the email exists.
- **Rate limiting by real client IP**: 50 req/min in general, 3/min on `/auth/**`, 5/min on payments. Behind a proxy,
  the IP comes from a configurable header (`True-Client-IP` on Render).
- **Schema managed only by Flyway** (`ddl-auto=validate`).

## Getting started

### Requirements

- Docker and Docker Compose
- JDK 21 (only to run the app outside Docker)

### Option 1: everything with Docker Compose

```bash
cp .env.example .env      # then fill in the values
docker compose up --build
```

| Service                             | URL                   |
|-------------------------------------|-----------------------|
| API + Swagger UI                    | http://localhost:8080 |
| Prometheus                          | http://localhost:9090 |
| Grafana (dashboard "Ecommerce API") | http://localhost:3001 |

### Option 2: run the app locally

```bash
cp .env.example .env
docker compose up -d postgres
./mvnw spring-boot:run
```

The app reads `.env` on startup. Inside it, `DB_URL` must point to `localhost`
(`jdbc:postgresql://localhost:5432/<DB_NAME>`).

### First login

On startup the app creates an admin from `ADMIN_EMAIL` / `ADMIN_PASSWORD`. With `APP_SEED_DEMO_USERS=true` it also
creates `user1..5@demo.local` with `DEMO_USER_PASSWORD`. Seeding is skipped if an admin already exists.

Log in with `POST /auth/login`, copy the token and use the **Authorize** button in Swagger UI.

## Environment variables

All variables are listed in `.env.example`. The ones you must fill in:

| Variable | Description |
|---|---|
| `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`, `DB_URL` | Database connection |
| `JWT_SECRET` | Key used to sign tokens (at least 32 characters) |
| `JWT_EXP_MINUTES` | Access token lifetime in minutes |
| `REFRESH_TOKEN_EXP_DAYS` | Refresh token lifetime in days |
| `SESSION_MAX_DAYS` | Maximum days of a session before logging in again |
| `ADMIN_SESSION_MAX_DAYS` | Same limit for admins |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | Admin created on startup |
| `METRICS_PASSWORD` | Password for `/actuator/prometheus` |

## Tests

```bash
./mvnw test     # unit tests
./mvnw verify   # unit + integration tests (needs Docker)
```

Unit tests for services, domain rules, security and repositories. Integration tests start a temporary PostgreSQL with
Testcontainers.

## Monitoring and load testing

Grafana comes with an "Ecommerce API" dashboard ready to use. To run a load test with k6 (load `k6/seed.sql` first):

```bash
docker compose --profile k6 run --rm k6
```

## Deployment

Deployed on **Render** (Docker) with a **Neon** PostgreSQL database.
