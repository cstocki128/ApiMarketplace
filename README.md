# Item Detail API 🚀

API REST de alto rendimiento para gestión y consulta de items, con patrones de resiliencia, caching avanzado y observabilidad completa.

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-brightgreen.svg)](https://spring.io/projects/spring-boot)

## 🌟 Características Principales

- 🔍 **API RESTful** Visualización de datos de Items
- 🔐 **Autenticación JWT** con Spring Security
- 🛡️ **Patrones de Resiliencia** (Circuit Breaker, Retry, Bulkhead)
- ⚡ **Caching Multinivel** (Caffeine + HTTP Cache)
- 📊 **Observabilidad** completa (Prometheus + Zipkin)
- 📝 **Documentación OpenAPI** (Swagger UI)
- ✅ **Testing** exhaustivo (Unit, Integration, Performance)

## 🛠️ Stack Tecnológico

```
Java 21 • Spring Boot 3 • Spring Security • JWT
Spring Data JPA • H2 Database • Resilience4j
Caffeine Cache • Micrometer • Zipkin • Prometheus
MapStruct • Lombok • Maven • JUnit 5
```

## 🚀 Quick Start

### Prerequisitos
- Java 21+
- Maven 3.8+

### Instalación y Ejecución

```bash
# Clonar repositorio
git clone https://git-rba.hackerrank.com/git/666ba781-8d71-400f-9b0f-2f86d4fba380-v2
cd 666ba781-8d71-400f-9b0f-2f86d4fba380-v2

# Compilar
mvn clean install

# Iniciar contenedor Zipkin (Opcional)
docker run -d -p 9411:9411 openzipkin/zipkin

# Ejecutar
mvn spring-boot:run
```

La aplicación estará disponible en `http://localhost:8080`

## 📚 Documentación API

Una vez iniciada la aplicación:

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI Spec**: http://localhost:8080/api-docs
- **Health Check**: http://localhost:8080/actuator/health
- **Métricas**: http://localhost:8080/actuator/prometheus
- **Zipkin**: http://localhost:9411/zipkin/
## 🔐 Autenticación

### 1. Registrar Usuario

```bash
POST /api/auth/register
{
  "username": "admin",
  "email": "johndoe@doe.com",
  "password": "12345678"
}
```

### 2. Login (Obtener Token)

```bash
POST /api/auth/login
{
  "username": "admin",
  "password": "12345678"
}
```

### 3. Usar Token en Requests

```bash
GET /api/v1/items/1
Authorization: Bearer {your-token}
```

## 📍 Endpoints Principales

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `GET` | `/api/v1/items/{id}` | Obtener detalle de item |
| `GET` | `/api/v1/items` | Listar items (paginado) |
| `GET` | `/api/v1/items/seller/{sellerId}` | Items por vendedor |
| `GET` | `/api/v1/items/price?min=X&max=Y` | Buscar por rango de precio |

> **Nota**: Todos los endpoints requieren autenticación JWT

> **Nota**: Todos los endpoints están disponibles en SWAGGER UI

## 🧪 Testing

```bash
# Ejecutar todos los tests
mvn test

# Tests específicos
mvn test -Dtest=ItemIntegrationTest
mvn test -Dtest=ItemPerformanceTest
mvn test -Dtest=ItemResilienceIntegrationTest
mvn test -Dtest=ItemResilienceTest
mvn test -Dtest=ItemUnitTest
```

## 🛡️ Resiliencia

### Circuit Breaker
Protección automática contra fallos en cascada con estado abierto/cerrado.

### Retry Policy
Reintentos automáticos con backoff exponencial (3 intentos, 500ms base).

### Bulkhead
Aislamiento de recursos para prevenir sobrecarga (100 llamadas concurrentes).

### Time Limiter
Timeout de 5 segundos por operación.

## 📊 Observabilidad

### Métricas (Prometheus)
```
http://localhost:8080/actuator/prometheus
```

### Distributed Tracing (Zipkin)
```
http://localhost:9411
```

### Health Checks
```
http://localhost:8080/actuator/health
```

## 📁 Estructura del Proyecto

```
src/
├── main/java/com/hackerrank/sample/
│   ├── config/          # Configuraciones (Security, Cache, OpenAPI)
│   ├── controller/      # REST Controllers
│   ├── dto/             # Data Transfer Objects
│   ├── exception/       # Exception Handlers
│   ├── mapper/          # MapStruct Mappers
│   ├── model/           # JPA Entities
│   ├── repository/      # Spring Data Repositories
│   └── service/         # Business Logic
└── test/                # Unit & Integration Tests
```

## 🔧 Configuración

### Variables de Entorno

```bash
PORT=8080                    # Puerto del servidor
PROFILE=dev                  # Perfil activo (dev/prd)
JWT_SECRET=your-secret-key   # Secret para JWT
```

### Perfiles Disponibles

- `dev` - Desarrollo (H2 console habilitado, logs detallados)
- `prd` - Producción (configuración optimizada) (No configurable por el momento)

## 🎯 Características Técnicas Destacadas

### Performance
- ⚡ Cache en memoria con Caffeine
- 🗜️ Compresión GZIP automática
- 📄 Paginación en listados
- 🔄 HTTP Cache con ETags

### Seguridad
- 🔐 JWT con expiración configurable
- 🛡️ Method-level security
- ✅ Validación completa de datos
- 🔒 BCrypt para passwords

### Calidad
- 📝 Documentación OpenAPI completa
- ✅ Cobertura de tests >80%
- 📊 Métricas de rendimiento
- 🔍 Trazabilidad distribuida

## 📞 Contacto

- 📧 Email: cstocki128@gmail.com

---

