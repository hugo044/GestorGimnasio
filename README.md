# GestorGimnasio

[![CI](https://github.com/hugo044/GestorGimnasio/actions/workflows/ci.yml/badge.svg)](https://github.com/hugo044/GestorGimnasio/actions/workflows/ci.yml)
![Java 21](https://img.shields.io/badge/Java-21-orange)
![Spring Boot 3.4](https://img.shields.io/badge/Spring%20Boot-3.4-6db33f)
![JavaFX 21](https://img.shields.io/badge/JavaFX-21-blue)
[![Licencia: MIT](https://img.shields.io/badge/licencia-MIT-green)](LICENSE)

Aplicación de gestión de un gimnasio, pensada como proyecto intermodular de **DAM** (Desarrollo de Aplicaciones Multiplataforma) con un stack Java moderno:

- **`backend/`** – API REST con **Spring Boot 3**, Spring Data JPA, Bean Validation y documentación OpenAPI (Swagger UI). Base de datos H2 en memoria por defecto y MySQL mediante perfil.
- **`client/`** – Cliente de escritorio **JavaFX 21** que consume la API con `java.net.http.HttpClient` y Jackson.

| Socios | Clases | Reservas |
|---|---|---|
| ![Socios](docs/screenshots/members.png) | ![Clases](docs/screenshots/classes.png) | ![Reservas](docs/screenshots/bookings.png) |

```
┌──────────────────┐   HTTP / JSON   ┌────────────────────────┐   JPA   ┌────────────┐
│  Cliente JavaFX  │ ──────────────► │ API REST (Spring Boot) │ ──────► │ H2 / MySQL │
└──────────────────┘                 └────────────────────────┘         └────────────┘
```

## Funcionalidad

- **Socios**: alta, edición, baja y listado (email único, estado activo/inactivo).
- **Clases**: horario, monitor y aforo. Se muestran las plazas reservadas y libres.
- **Reservas**: reglas de negocio validadas en el servidor:
  - el socio debe existir y estar activo;
  - un socio no puede reservar dos veces la misma clase;
  - no se puede superar el aforo de la clase;
  - al cancelar una reserva se libera la plaza.

## Requisitos

- JDK 21
- Maven 3.9+ (o el wrapper incluido: `./mvnw` en Linux/macOS, `mvnw.cmd` en Windows, que descarga Maven 3.9.9 automáticamente)
- Opcional: MySQL 8 para el perfil `mysql`

## Cómo ejecutarlo

Desde la raíz del repositorio:

```bash
# 1. Compilar todo y pasar los tests
mvn verify

# 2. Arrancar la API (http://localhost:8080)
mvn -pl backend spring-boot:run

# 3. En otra terminal, arrancar el cliente de escritorio
mvn -pl client javafx:run
```

Si la API corre en otra dirección, indícala con la variable de entorno `GYM_API` (por defecto `http://localhost:8080`):

```bash
GYM_API=http://host:8080 mvn -pl client javafx:run
```

### Con MySQL

```bash
export DB_HOST=localhost DB_NAME=gymdb DB_USER=root DB_PASSWORD=secreto
mvn -pl backend spring-boot:run -Dspring-boot.run.profiles=mysql
```

### Enlaces útiles (con la API arrancada)

| Recurso | URL |
|---|---|
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |
| Consola H2 | http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:gymdb`, usuario `sa`) |

Al primer arranque se cargan datos de ejemplo (3 socios y 3 clases). Se desactivan con `gym.seed=false`.

## API REST

| Método | Ruta | Descripción |
|---|---|---|
| GET/POST | `/api/members` | Listar / crear socios |
| GET/PUT/DELETE | `/api/members/{id}` | Consultar / modificar / borrar socio |
| GET/POST | `/api/classes` | Listar / crear clases |
| GET/PUT/DELETE | `/api/classes/{id}` | Consultar / modificar / borrar clase |
| GET | `/api/classes/{id}/bookings` | Reservas de una clase |
| GET/POST | `/api/bookings` | Listar / crear reservas |
| DELETE | `/api/bookings/{id}` | Cancelar reserva |

Los errores se devuelven como `ProblemDetail` (RFC 9457): `400` validación, `404` no encontrado, `409` regla de negocio (duplicado, aforo completo, socio de baja).

Ejemplo:

```bash
curl -X POST http://localhost:8080/api/bookings \
  -H "Content-Type: application/json" \
  -d '{"memberId": 1, "classId": 1}'
```

## Estructura

```
GestorGimnasio/
├── pom.xml                      # agregador Maven
├── backend/
│   └── src/main/java/com/gymmanager/
│       ├── controller/          # endpoints REST
│       ├── service/             # lógica de negocio y transacciones
│       ├── repository/          # Spring Data JPA
│       ├── model/               # entidades JPA
│       ├── dto/                 # records de entrada/salida
│       ├── exception/           # excepciones y @RestControllerAdvice
│       └── config/              # carga de datos de ejemplo
└── client/
    └── src/main/java/com/gymmanager/client/
        ├── api/                 # cliente HTTP y DTOs
        └── ui/                  # vistas JavaFX (socios, clases, reservas)
```

## Tests

`mvn verify` ejecuta:

- `BookingServiceTest`: reglas de negocio de las reservas (duplicados, aforo, socio de baja, cancelación).
- `ApiIntegrationTest`: pruebas de la API completa con MockMvc (códigos 201/400/404/409 y flujo de reserva).

## Regenerar las capturas del README

Con la API arrancada y con datos, la herramienta `client/src/test/.../ScreenshotTool` captura las tres pestañas del cliente:

```bash
mvn -q package -DskipTests test-compile dependency:build-classpath -Dmdep.outputFile=target/cp.txt -pl client -am
java -cp "client/target/classes:client/target/test-classes:$(cat target/cp.txt)" \
  com.gymmanager.client.tools.ScreenshotTool http://localhost:8080 docs/screenshots
```

(En Windows el separador del classpath es `;` en lugar de `:`.)

## Posibles mejoras

- Autenticación con Spring Security y roles (recepción / monitor).
- Migraciones con Flyway en lugar de `ddl-auto: update`.
- Empaquetado del cliente con `jpackage`.
- Docker Compose con la API y MySQL.

## Licencia

[MIT](LICENSE)
