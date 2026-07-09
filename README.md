# Banking Microservices - Prueba Técnica Backend

Solución backend desarrollada con **Java 21**, **Spring Boot 3**, **Maven**, **PostgreSQL**, **RabbitMQ** y **Docker Compose**.

El proyecto implementa una arquitectura de microservicios para la gestión de clientes, cuentas, movimientos y reportes de estado de cuenta.

---

## 1. Arquitectura general

La solución está dividida en dos microservicios principales:

```text
banking-microservices/
│
├── ms-client-person/
│   └── Gestión de personas y clientes
│
├── ms-account-movement/
│   └── Gestión de cuentas, movimientos y reportes
│
├── docker-compose.yml
└── BaseDatos.sql
```

### Microservicios

| Microservicio | Puerto | Responsabilidad |
|---|---:|---|
| `ms-client-person` | `8081` | CRUD de clientes/personas |
| `ms-account-movement` | `8082` | CRUD de cuentas, movimientos y reportes |

### Infraestructura

| Servicio | Puerto | Uso |
|---|---:|---|
| PostgreSQL | `5432` | Persistencia relacional |
| RabbitMQ | `5672` | Comunicación asincrónica |
| RabbitMQ Management | `15672` | Consola web de RabbitMQ |

---

## 2. Tecnologías utilizadas

- Java 21
- Spring Boot 3
- Spring Web
- Spring Data JPA / Hibernate
- Spring Validation
- Spring AMQP
- PostgreSQL
- RabbitMQ
- Docker / Docker Compose
- Maven
- JUnit 5
- Mockito
- MockMvc
- Testcontainers

---

## 3. Funcionalidades implementadas

| Fase | Descripción | Estado |
|---|---|---|
| F1 | CRUD de Cliente, Cuenta y Movimiento | Completado |
| F2 | Registro de movimientos y actualización de saldo | Completado |
| F3 | Validación de saldo no disponible | Completado |
| F4 | Reporte de estado de cuenta por cliente y rango de fechas | Completado |
| F5 | Prueba unitaria de dominio Cliente y pruebas de endpoints | Completado |
| F6 | Prueba de integración | Completado |
| F7 | Despliegue en contenedores | Completado |

---

## 4. Comunicación asincrónica

La comunicación entre `ms-client-person` y `ms-account-movement` se realiza mediante RabbitMQ.

Cuando se crea o actualiza un cliente, `ms-client-person` publica eventos en el exchange:

```text
banking.client.events
```

Routing keys:

```text
client.created
client.updated
```

El microservicio `ms-account-movement` consume estos eventos desde la cola:

```text
account-movement.client-events.queue
```

Con esto se mantiene una proyección local de clientes en la tabla:

```text
client_projections
```

Esta decisión evita acoplamiento directo entre microservicios y permite que `ms-account-movement` valide clientes sin consultar sincrónicamente a `ms-client-person`.

---

## 5. Modelo de datos

### ms-client-person

Entidad principal:

```text
Client
```

Campos relevantes:

- `clientId`
- `name`
- `gender`
- `age`
- `identification`
- `address`
- `phone`
- `password`
- `active`

### ms-account-movement

Entidades principales:

```text
Account
Movement
ClientProjection
```

Campos principales de cuenta:

- `accountId`
- `accountNumber`
- `accountType`
- `initialBalance`
- `currentBalance`
- `active`
- `clientId`
- `clientName`

Campos principales de movimiento:

- `movementId`
- `movementDate`
- `movementType`
- `value`
- `balance`
- `accountId`

---

## 6. Ejecución con Docker Compose

### Requisitos previos

- Docker Desktop instalado y en ejecución.
- Puertos disponibles:
  - `5432`
  - `5672`
  - `15672`
  - `8081`
  - `8082`

### Levantar la solución

Desde la raíz del proyecto:

```bash
docker compose up -d --build
```

### Verificar contenedores

```bash
docker ps
```

Deben aparecer los siguientes contenedores:

```text
banking-postgres
banking-rabbitmq
ms-client-person
ms-account-movement
```

### Ver logs

```bash
docker compose logs -f
```

O por servicio:

```bash
docker logs ms-client-person
docker logs ms-account-movement
docker logs banking-postgres
docker logs banking-rabbitmq
```

### Apagar la solución

```bash
docker compose down
```

### Apagar y eliminar datos

```bash
docker compose down -v
```

> Nota: `down -v` elimina los volúmenes de PostgreSQL. Usarlo solo cuando se desea reinicializar la base de datos desde cero.

---

## 7. URLs de servicios

| Servicio | URL |
|---|---|
| Clientes | `http://localhost:8081/api/clientes` |
| Cuentas | `http://localhost:8082/api/cuentas` |
| Movimientos | `http://localhost:8082/api/movimientos` |
| Reportes | `http://localhost:8082/api/reportes` |
| RabbitMQ Management | `http://localhost:15672` |

Credenciales RabbitMQ:

```text
Usuario: banking
Clave: banking_pass
```

---

## 8. Flujo funcional recomendado

### 8.1 Crear cliente

```http
POST http://localhost:8081/api/clientes
```

```json
{
  "name": "Ibis Almeida",
  "gender": "Femenino",
  "age": 26,
  "identification": "1750837501",
  "address": "OE1 Calzado",
  "phone": "098254785",
  "password": "1234",
  "active": true
}
```

Respuesta esperada:

```json
{
  "clientId": "uuid-generado",
  "name": "Ibis Almeida",
  "gender": "Femenino",
  "age": 26,
  "identification": "1750837501",
  "address": "OE1 Calzado",
  "phone": "098254785",
  "active": true
}
```

---

### 8.2 Verificar sincronización asincrónica

Entrar a PostgreSQL:

```bash
docker exec -it banking-postgres psql -U postgres -d banking_accounts
```

Consultar:

```sql
SELECT * FROM client_projections;
```

Debe existir el cliente creado previamente.

---

### 8.3 Crear cuenta

```http
POST http://localhost:8082/api/cuentas
```

```json
{
  "accountNumber": "242025",
  "accountType": "AHORRO",
  "initialBalance": 5000.00,
  "active": true,
  "clientId": "uuid-del-cliente"
}
```

---

### 8.4 Crear movimiento

```http
POST http://localhost:8082/api/movimientos
```

```json
{
  "accountId": "uuid-de-la-cuenta",
  "movementDate": "2026-07-09T10:00:00",
  "movementType": "RETIRO",
  "value": -575.00
}
```

Respuesta esperada:

```json
{
  "movementId": "uuid-generado",
  "movementDate": "2026-07-09T10:00:00",
  "movementType": "RETIRO",
  "value": -575.00,
  "balance": 4425.00
}
```

---

### 8.5 Validar saldo no disponible

```http
POST http://localhost:8082/api/movimientos
```

```json
{
  "accountId": "uuid-de-la-cuenta",
  "movementDate": "2026-07-09T11:00:00",
  "movementType": "RETIRO",
  "value": -999999.00
}
```

Respuesta esperada:

```json
{
  "messages": [
    "Saldo no disponible"
  ]
}
```

---

### 8.6 Consultar estado de cuenta

```http
GET http://localhost:8082/api/reportes?clientId=uuid-del-cliente&startDate=2026-07-01&endDate=2026-07-31
```

Respuesta esperada:

```json
{
  "clientId": "uuid-del-cliente",
  "clientName": "Ibis Almeida",
  "startDate": "2026-07-01",
  "endDate": "2026-07-31",
  "accounts": [
    {
      "accountNumber": "242025",
      "accountType": "AHORRO",
      "initialBalance": 5000.00,
      "currentBalance": 4425.00,
      "active": true,
      "movements": [
        {
          "movementType": "RETIRO",
          "value": -575.00,
          "balance": 4425.00
        }
      ]
    }
  ]
}
```

---

## 9. Endpoints principales

### Clientes

| Método | Endpoint | Descripción |
|---|---|---|
| `POST` | `/api/clientes` | Crear cliente |
| `GET` | `/api/clientes` | Listar clientes |
| `GET` | `/api/clientes/{clientId}` | Buscar cliente por ID |
| `PUT` | `/api/clientes/{clientId}` | Actualizar cliente |
| `DELETE` | `/api/clientes/{clientId}` | Eliminar cliente |

### Cuentas

| Método | Endpoint | Descripción |
|---|---|---|
| `POST` | `/api/cuentas` | Crear cuenta |
| `GET` | `/api/cuentas` | Listar cuentas |
| `GET` | `/api/cuentas/{accountId}` | Buscar cuenta por ID |
| `PUT` | `/api/cuentas/{accountId}` | Actualizar cuenta |
| `DELETE` | `/api/cuentas/{accountId}` | Eliminar cuenta |

### Movimientos

| Método | Endpoint | Descripción |
|---|---|---|
| `POST` | `/api/movimientos` | Crear movimiento |
| `GET` | `/api/movimientos` | Listar movimientos |
| `GET` | `/api/movimientos/{movementId}` | Buscar movimiento por ID |
| `PUT` | `/api/movimientos/{movementId}` | Actualizar movimiento |
| `DELETE` | `/api/movimientos/{movementId}` | Eliminar movimiento |

### Reportes

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/reportes` | Estado de cuenta por cliente y rango de fechas |

Parámetros:

```text
clientId
startDate
endDate
```

Ejemplo:

```http
GET /api/reportes?clientId={clientId}&startDate=2026-07-01&endDate=2026-07-31
```

---

## 10. Ejecución de pruebas

### ms-client-person

```bash
cd ms-client-person
mvn clean test
```

### ms-account-movement

```bash
cd ms-account-movement
mvn clean test
```

La solución incluye:

- Prueba unitaria de dominio `Client`.
- Pruebas unitarias de endpoints con MockMvc.
- Prueba de integración con Testcontainers y PostgreSQL.

---

## 11. Decisiones técnicas

### Separación de microservicios

Se separó la solución en dos servicios:

- `Cliente/Persona`
- `Cuenta/Movimientos`

Esto permite mayor independencia funcional, escalabilidad y mantenimiento.

### Comunicación asincrónica

Se implementó RabbitMQ para propagar eventos de clientes hacia el microservicio de cuentas.

Ventajas:

- Menor acoplamiento.
- Mayor resiliencia.
- Evita dependencia HTTP sincrónica entre servicios.
- Permite eventual consistency.

### Base de datos por microservicio

Cada microservicio utiliza su propia base lógica:

```text
banking_clients
banking_accounts
```

Esto respeta el principio de independencia de datos en microservicios.

### DTOs y mappers

Se separaron las entidades JPA de los contratos REST mediante DTOs y mappers manuales.

Ventajas:

- Evita exponer entidades directamente.
- Facilita validaciones.
- Mejora control del contrato público de la API.

### Manejo centralizado de excepciones

Se usa `@RestControllerAdvice` para responder errores de negocio, validación y recursos no encontrados de forma consistente.

### Pruebas

Se aplicaron pruebas unitarias y de integración para validar dominio, endpoints y persistencia real con PostgreSQL.

---

## 13. Script de base de datos

El archivo requerido `BaseDatos.sql` se encuentra en la raíz del proyecto y se ejecuta automáticamente al iniciar PostgreSQL por primera vez mediante Docker Compose.

---

## 14. Colección Postman

La colección Postman se encuentra en:

```text
postman/banking-api.postman_collection.json
```

