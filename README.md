# Banking Account API

API REST para la gestión de cuentas bancarias: alta de cuentas, consulta, depósitos, retiradas y transferencias entre cuentas. Proyecto desarrollado para practicar arquitectura en capas con Spring Boot, ampliando lo aprendido en mi anterior proyecto de consola ([gestor-tareas](https://github.com/edgarfariza/gestor-tareas)) llevándolo a un contexto de API REST real.

## Stack técnico

- **Java 17**
- **Spring Boot 3** (Web, Data JPA, Validation)
- **MySQL 8**
- **Maven**
- **Lombok**
- **JUnit 5 + Mockito** (tests de la capa de servicio)
- **Springdoc OpenAPI** (documentación interactiva / Swagger UI)
- **Docker & Docker Compose**

## Arquitectura

El proyecto sigue una arquitectura en capas clásica, separando responsabilidades:

```
Controller  →  Service  →  Repository  →  Base de datos
   ↓              ↓
  DTOs        Lógica de negocio
   ↓
Global Exception Handler
```

- **Controller**: expone los endpoints REST y valida la entrada.
- **Service**: contiene la lógica de negocio (comprobación de saldo, transferencias, etc.).
- **Repository**: acceso a datos vía Spring Data JPA.
- **DTOs**: la API nunca expone directamente la entidad `Account`; se usan DTOs de entrada/salida para desacoplar el contrato de la API del modelo de datos.
- **GlobalExceptionHandler**: centraliza el manejo de errores (`@RestControllerAdvice`) para que la API siempre devuelva un formato de error consistente.

## Endpoints

| Método | Endpoint                          | Descripción                          |
|--------|------------------------------------|---------------------------------------|
| POST   | `/api/v1/accounts`                 | Crear una cuenta nueva                |
| GET    | `/api/v1/accounts`                 | Listar todas las cuentas              |
| GET    | `/api/v1/accounts/{id}`            | Consultar una cuenta por id           |
| PUT    | `/api/v1/accounts/{id}`            | Actualizar el titular de una cuenta   |
| DELETE | `/api/v1/accounts/{id}`            | Eliminar una cuenta                   |
| POST   | `/api/v1/accounts/{id}/deposit`    | Depositar dinero en una cuenta        |
| POST   | `/api/v1/accounts/{id}/withdraw`   | Retirar dinero de una cuenta          |
| POST   | `/api/v1/accounts/transfer`        | Transferir dinero entre dos cuentas   |

Documentación interactiva disponible en Swagger UI una vez levantado el proyecto:
`http://localhost:8080/swagger-ui.html`

## Cómo ejecutarlo

### Opción 1 — Docker Compose (recomendado, no requiere tener MySQL instalado)

```bash
git clone https://github.com/edgarfariza/banking-account-api.git
cd banking-account-api
cp .env.example .env
docker compose up --build
```

La API quedará disponible en `http://localhost:8080`.

### Opción 2 — Local (Maven + MySQL propio)

1. Crea una base de datos MySQL local (o deja que `createDatabaseIfNotExist=true` la cree por ti).
2. Ajusta usuario/contraseña si no usas `root/root`, vía variables de entorno `DB_USERNAME` y `DB_PASSWORD`.
3. Ejecuta:

```bash
mvn spring-boot:run
```

### Ejecutar los tests

```bash
mvn test
```

## Ejemplos de uso (curl)

**Crear una cuenta:**
```bash
curl -X POST http://localhost:8080/api/v1/accounts \
  -H "Content-Type: application/json" \
  -d '{
    "ownerName": "Edgar Ariza",
    "iban": "ES9121000418450200051332",
    "initialBalance": 100.00,
    "accountType": "CHECKING"
  }'
```

**Depositar dinero:**
```bash
curl -X POST http://localhost:8080/api/v1/accounts/1/deposit \
  -H "Content-Type: application/json" \
  -d '{"amount": 50.00}'
```

**Transferir entre cuentas:**
```bash
curl -X POST http://localhost:8080/api/v1/accounts/transfer \
  -H "Content-Type: application/json" \
  -d '{"sourceAccountId": 1, "targetAccountId": 2, "amount": 30.00}'
```

## Decisiones de diseño

- **DTOs en lugar de exponer la entidad directamente**: evita acoplar el contrato público de la API a cómo está modelada la base de datos, y permite validar la entrada sin ensuciar el modelo JPA.
- **BigDecimal para el dinero**: nunca `double`/`float`, para evitar errores de redondeo en operaciones monetarias.
- **`@Transactional` en operaciones de saldo**: una transferencia implica dos escrituras (origen y destino); si falla una, debe revertirse la otra.
- **Manejo de errores centralizado**: un único `GlobalExceptionHandler` en vez de try/catch repetidos por controlador.

## Próximos pasos (roadmap)

Estas son mejoras que tengo identificadas pero que he dejado fuera deliberadamente para mantener el proyecto acotado:

- [ ] Migraciones de base de datos versionadas con Flyway (en vez de `ddl-auto=update`, que no es seguro para producción).
- [ ] Autenticación y autorización con Spring Security + JWT.
- [ ] Paginación en el listado de cuentas.
- [ ] Tests de integración con `@SpringBootTest` + Testcontainers (MySQL real en test, no mockeado).
- [ ] Historial de movimientos (entidad `Transaction` separada, en vez de solo actualizar el saldo).

## Autor

**Edgar F. Ariza** — Estudiante de DAM (UAX), especialización Cloud (AWS/Azure)
[LinkedIn](https://www.linkedin.com/in/edgar-ariza-dev/) · [GitHub](https://github.com/edgarfariza)
