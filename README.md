# Banking Account API

API REST hecha con Spring Boot para gestionar cuentas bancarias: alta, consulta, depósitos, retiradas y transferencias entre cuentas. Es la evolución natural de mi anterior proyecto de consola ([gestor-tareas](https://github.com/edgarfariza/gestor-tareas)), esta vez aplicado a una API REST real en vez de una app de terminal.

## Stack

- Java 17 + Spring Boot 3 (Web, Data JPA, Validation)
- MySQL 8
- Maven, Lombok
- JUnit 5 + Mockito (tests del service)
- Springdoc OpenAPI (Swagger UI)
- Docker + Docker Compose

## Arquitectura

```
Controller → Service → Repository → MySQL
```

- **Controller**: recibe las peticiones HTTP y valida la entrada.
- **Service**: lógica de negocio (comprobar saldo, sumar/restar, transferir).
- **Repository**: acceso a datos con Spring Data JPA.
- **DTOs**: la API no expone la entidad directamente, sino DTOs de entrada/salida.
- **GlobalExceptionHandler**: un único sitio donde se gestionan todos los errores (`@RestControllerAdvice`), para no repetir try/catch en cada endpoint.

## Endpoints

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST   | `/api/v1/accounts` | Crear cuenta |
| GET    | `/api/v1/accounts` | Listar cuentas |
| GET    | `/api/v1/accounts/{id}` | Consultar una cuenta |
| PUT    | `/api/v1/accounts/{id}` | Actualizar titular |
| DELETE | `/api/v1/accounts/{id}` | Eliminar cuenta |
| POST   | `/api/v1/accounts/{id}/deposit` | Depositar |
| POST   | `/api/v1/accounts/{id}/withdraw` | Retirar |
| POST   | `/api/v1/accounts/transfer` | Transferir entre cuentas |

Documentación interactiva en Swagger UI: `http://localhost:8080/swagger-ui.html`

## Cómo ejecutarlo

**Con Docker (recomendado, no necesitas MySQL instalado):**
```bash
git clone https://github.com/edgarfariza/banking-account-api.git
cd banking-account-api
cp .env.example .env
docker compose up --build
```

**En local (con MySQL propio):**
```bash
mvn spring-boot:run
```

**Tests:**
```bash
mvn test
```

## Ejemplo rápido

```bash
curl -X POST http://localhost:8080/api/v1/accounts \
  -H "Content-Type: application/json" \
  -d '{"ownerName": "Edgar Ariza", "iban": "ES9121000418450200051332", "initialBalance": 100.00, "accountType": "CHECKING"}'
```

## Por qué algunas decisiones

- **BigDecimal en vez de double** para el saldo: evita errores de redondeo en operaciones con dinero.
- **`@Transactional` en la transferencia**: si falla a mitad de proceso, Spring revierte los cambios en ambas cuentas.
- **DTOs separados de la entidad**: para no acoplar el modelo de base de datos al contrato público de la API.

## Pendiente (a propósito, para no salirme de alcance)

- Migraciones con Flyway (ahora mismo uso `ddl-auto=update`, válido para portfolio pero no para producción)
- Seguridad con Spring Security + JWT
- Tests de integración con Testcontainers
- Paginación en el listado de cuentas

## Autor

Edgar F. Ariza — estudiante de DAM (UAX), especialización Cloud (AWS/Azure)
[LinkedIn](https://www.linkedin.com/in/edgar-ariza-dev/) · [GitHub](https://github.com/edgarfariza)
