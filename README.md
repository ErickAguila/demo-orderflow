# OrderFlow

API REST para administrar productos, inventario y pedidos. La aplicación permite registrar productos, controlar stock disponible y reservado, crear pedidos y liberar las reservas cuando un pedido se cancela.

## Tecnologías

- Java 21
- Spring Boot 4.1.0
- Maven Wrapper
- Spring Web MVC
- Spring Data JPA e Hibernate
- PostgreSQL 17
- Flyway
- Jakarta Bean Validation
- Lombok
- JUnit 5, Mockito y Spring Boot Test
- Docker Compose

## Estructura del proyecto

```text
src/
├── main/
│   ├── java/com/deverick/orderflow/
│   │   ├── controller/       # Endpoints REST
│   │   ├── dto/              # Contratos de entrada y salida
│   │   ├── entity/           # Entidades y reglas de dominio
│   │   ├── mapper/           # Conversión entre entidades y DTO
│   │   ├── repository/       # Acceso a datos con Spring Data JPA
│   │   ├── service/          # Casos de uso y transacciones
│   │   └── shared/exception/ # Excepciones y respuestas de error
│   └── resources/
│       ├── application.yaml
│       └── db/migration/     # Migraciones SQL de Flyway
└── test/java/                # Pruebas unitarias y de contexto
```

El dominio se divide en tres áreas:

- **Productos:** creación, consulta, actualización y cambio de estado.
- **Inventario:** ingreso, reducción, reserva, liberación y confirmación de stock.
- **Pedidos:** creación, cálculo de subtotal/IVA/total y cancelación.

## Dependencias principales

| Dependencia | Propósito |
| --- | --- |
| `spring-boot-starter-webmvc` | Controladores y API HTTP |
| `spring-boot-starter-data-jpa` | Persistencia con JPA/Hibernate |
| `spring-boot-starter-validation` | Validación de DTO con anotaciones |
| `spring-boot-starter-flyway` | Ejecución de migraciones al iniciar |
| `flyway-database-postgresql` | Soporte Flyway para PostgreSQL |
| `postgresql` | Driver JDBC |
| `spring-boot-starter-actuator` | Endpoints de salud e información |
| `lombok` | Reducción de código repetitivo |
| `spring-boot-starter-test` | JUnit, Mockito y utilidades de prueba |

## Requisitos

- JDK 21
- Docker y Docker Compose
- Flyway CLI, únicamente si se ejecutarán migraciones manuales

No es necesario instalar Maven: el repositorio incluye `mvnw`.

## Ejecución local

Iniciar PostgreSQL:

```bash
docker compose up -d
```

Levantar la aplicación:

```bash
./mvnw spring-boot:run
```

Para cargar datos de prueba, iniciar con el perfil `dev`:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

El perfil crea tres productos activos con inventario inicial. La carga es idempotente: identifica los productos por SKU y solo crea inventarios faltantes, por lo que reiniciar la aplicación no duplica datos ni stock. `DevDataLoader` está protegido con `@Profile("dev")` y nunca se ejecuta si el perfil no está activo.

La API queda disponible en:

```text
http://localhost:8080
```

Rutas principales:

```text
http://localhost:8080/api/v1/products
http://localhost:8080/api/v1/inventory/{productId}
http://localhost:8080/api/v1/orders
http://localhost:8080/actuator/health
http://localhost:8080/actuator/flyway
```

Para detener la base de datos:

```bash
docker compose down
```

## Migraciones con Flyway

Los scripts están en `src/main/resources/db/migration` y siguen la convención:

```text
V1__create_initial_schema.sql
V2__create_inventory.sql
V3__create_orders.sql
```

Spring Boot ejecuta automáticamente las migraciones pendientes al iniciar la aplicación. Para ejecutarlas manualmente con Flyway CLI desde la raíz del proyecto:

```bash
flyway \
  -url=jdbc:postgresql://localhost:5432/orderflow \
  -user=orderflow \
  -password=orderflow \
  -locations=filesystem:src/main/resources/db/migration \
  info
```

Cambiar el último argumento según la operación:

```bash
# Aplicar migraciones pendientes
flyway -url=jdbc:postgresql://localhost:5432/orderflow -user=orderflow -password=orderflow -locations=filesystem:src/main/resources/db/migration migrate

# Validar scripts contra el historial aplicado
flyway -url=jdbc:postgresql://localhost:5432/orderflow -user=orderflow -password=orderflow -locations=filesystem:src/main/resources/db/migration validate

# Reparar metadatos después de corregir una migración fallida
flyway -url=jdbc:postgresql://localhost:5432/orderflow -user=orderflow -password=orderflow -locations=filesystem:src/main/resources/db/migration repair
```

No modifiques una migración ya aplicada. Crea una nueva, por ejemplo `V4__add_payment_date.sql`. Evita `flyway clean` fuera de una base de datos desechable, ya que elimina los objetos administrados por Flyway.

## Compilación y pruebas

```bash
# Ejecutar todas las pruebas
./mvnw test

# Ejecutar una clase de prueba
./mvnw -Dtest=OrderServiceTest test

# Limpiar, probar y empaquetar
./mvnw clean verify

# Ejecutar el JAR generado
java -jar target/orderflow-0.0.2-SNAPSHOT.jar
```

## Configuración local

La configuración predeterminada se encuentra en `src/main/resources/application.yaml`:

```text
Base de datos: orderflow
Host: localhost:5432
Usuario: orderflow
Contraseña: orderflow
Puerto HTTP: 8080
```

Estas credenciales son exclusivamente locales. Para otros entornos, utiliza variables de entorno o configuración externa y no almacenes secretos en el repositorio.

## Probar con health check

```text
http://localhost:8080/actuator/health
http://localhost:8080/actuator/flyway
http://localhost:8080/swagger
```

## Comando Docker
```bach
docker build -t orderflow-backend .

# Comando para saber la arquitectura de la imagen docker
docker image inspect orderflow-backend:latest \
  --format '{{.Os}}/{{.Architecture}}'
```