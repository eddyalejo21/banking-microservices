# Guía de implementación - Banking Microservices

## 1. Requisitos

- Java 21
- Maven 3.9+
- Docker Desktop
- Postman

## 2. Estructura esperada

```text
banking-microservices/
├── BaseDatos.sql
├── docker-compose.yml
├── ms-client-person/
└── ms-account-movement/
```

## 3. Construcción y despliegue

Desde la raíz del proyecto:

```bash
docker compose up -d --build
```

## 4. Verificación

```bash
docker ps
```

Debe mostrar:

```text
banking-postgres
banking-rabbitmq
ms-client-person
ms-account-movement
```

## 5. URLs

```text
Clientes:     http://localhost:8081/api/clientes
Cuentas:      http://localhost:8082/api/cuentas
Movimientos:  http://localhost:8082/api/movimientos
Reportes:     http://localhost:8082/api/reportes
RabbitMQ:     http://localhost:15672
```

RabbitMQ:

```text
banking / banking_pass
```

## 6. Flujo de validación

1. Crear cliente en `ms-client-person`.
2. Esperar 1 o 2 segundos para sincronización RabbitMQ.
3. Crear cuenta en `ms-account-movement` con el `clientId`.
4. Registrar movimiento.
5. Consultar reporte.
6. Probar retiro con saldo insuficiente.

## 7. Comandos útiles

Apagar:

```bash
docker compose down
```

Reinicializar todo, incluyendo base de datos:

```bash
docker compose down -v
docker compose up -d --build
```

Logs en vivo:

```bash
docker compose logs -f
```

Logs por servicio:

```bash
docker logs ms-client-person
docker logs ms-account-movement
```
