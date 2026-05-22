# 🌱 AgroInventario API REST

> **Sistema de Gestión de Inventario para AgroSinú S.A.S.**  
> Magangué, Bolívar – Colombia  
> Proyecto Colaborativo – Ingeniería de Software – Universidad de Cartagena

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-brightgreen)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-17-orange)](https://www.oracle.com/java/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-blue)](https://www.postgresql.org/)
[![Docker](https://img.shields.io/badge/Docker-Compose-blue)](https://www.docker.com/)
[![License](https://img.shields.io/badge/License-MIT-yellow)](LICENSE)

---

## 📋 Descripción

API REST desarrollada con **Spring Boot 3** para resolver la problemática de gestión manual de inventario de **AgroSinú S.A.S.**, empresa distribuidora de insumos agropecuarios. El sistema centraliza el control de productos, movimientos de inventario (entradas/salidas), alertas de stock mínimo y acceso multiusuario con roles diferenciados.

---

## 🛠️ Tecnologías Utilizadas

| Tecnología | Versión | Propósito |
|---|---|---|
| Java | 17 LTS | Lenguaje de programación |
| Spring Boot | 3.2.5 | Framework principal |
| Spring Security | 6.x | Autenticación y autorización |
| Spring Data JPA | 3.x | Persistencia de datos |
| PostgreSQL | 15 | Base de datos relacional |
| JWT (jjwt) | 0.12.5 | Tokens de autenticación |
| Lombok | 1.18.32 | Reducción de código boilerplate |
| Springdoc OpenAPI | 2.5.0 | Documentación Swagger UI |
| JUnit 5 | 5.x | Pruebas unitarias |
| Mockito | 5.x | Mocking en pruebas |
| Docker | 24+ | Contenerización |
| Docker Compose | 2.x | Orquestación de servicios |

---

## 📁 Estructura del Proyecto

```
agroinventario-api/
├── src/
│   ├── main/
│   │   ├── java/com/agroinventario/
│   │   │   ├── AgroInventarioApplication.java  ← Clase principal
│   │   │   ├── config/                         ← Configuraciones (Security, Swagger, Data)
│   │   │   ├── security/                       ← JWT Filter, UserDetailsService
│   │   │   ├── domain/
│   │   │   │   ├── entity/                     ← Entidades JPA
│   │   │   │   ├── repository/                 ← Repositorios Spring Data
│   │   │   │   └── service/                    ← Interfaces e implementaciones
│   │   │   ├── api/
│   │   │   │   ├── controller/                 ← Controladores REST
│   │   │   │   ├── dto/                        ← DTOs request/response
│   │   │   │   └── mapper/                     ← Mappers
│   │   │   └── exception/                      ← Excepciones y handler global
│   │   └── resources/
│   │       ├── application.properties          ← Configuración principal
│   │       ├── application-docker.properties   ← Perfil Docker
│   │       └── application-test.properties     ← Perfil de pruebas (H2)
│   └── test/java/com/agroinventario/
│       ├── service/                            ← Pruebas unitarias de servicios
│       └── controller/                         ← Pruebas de integración
├── docs/                                       ← Diagramas y documentación
├── Dockerfile                                  ← Build multi-etapa
├── docker-compose.yml                          ← Orquestación de servicios
└── pom.xml                                     ← Dependencias Maven
```

---

## 🚀 Cómo Ejecutar el Proyecto

### Opción 1 – Con Docker Compose (Recomendado)

**Requisitos:** Docker Desktop instalado y en ejecución.

```bash
# 1. Clonar el repositorio
git clone https://github.com/GustavoGp-gg/AgroInvetario/tree/main/agroinventario
cd agroinventario-api

# 2. Levantar todos los servicios
docker-compose up --build -d

# 3. Ver los logs de la aplicación
docker-compose logs -f app

# 4. Detener los servicios
docker-compose down
```

**URLs disponibles:**
| Servicio | URL |
|---|---|
| API REST | http://localhost:8080/api/v1 |
| Swagger UI | http://localhost:8080/api/v1/swagger-ui.html |
| Actuator Health | http://localhost:8080/api/v1/actuator/health |
| pgAdmin | http://localhost:5050 |

### Opción 2 – Ejecución Local con Maven

**Requisitos:** Java 17, Maven 3.9+, PostgreSQL 15.

```bash
# 1. Crear base de datos en PostgreSQL
psql -U postgres -c "CREATE DATABASE agroinventario;"
psql -U postgres -c "CREATE USER agroadmin WITH PASSWORD 'Agro\$inu2026!';"
psql -U postgres -c "GRANT ALL PRIVILEGES ON DATABASE agroinventario TO agroadmin;"

# 2. Ejecutar la aplicación
mvn spring-boot:run

# 3. Ejecutar pruebas unitarias
mvn test

# 4. Generar reporte de cobertura JaCoCo
mvn test jacoco:report
# El reporte se genera en: target/site/jacoco/index.html
```

---

## 🔐 Autenticación

La API utiliza **JWT Bearer Token**. Todos los endpoints (excepto `/auth/login`) requieren el header:

```
Authorization: Bearer <token>
```

### Credenciales de Prueba (cargadas automáticamente)

| Usuario | Contraseña | Rol | Permisos |
|---|---|---|---|
| `admin` | `Admin123!` | ADMIN | Acceso total |
| `almacenista` | `Almacen123!` | ALMACENISTA | Movimientos y consultas |
| `consultor` | `Consultor123!` | CONSULTOR | Solo lectura |

### Ejemplo de Login

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "admin", "password": "Admin123!"}'
```

**Respuesta:**
```json
{
  "status": "SUCCESS",
  "message": "Login exitoso",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "tipo": "Bearer",
    "username": "admin",
    "roles": ["ADMIN"],
    "expiracionMs": 86400000
  }
}
```

---

## 📡 Endpoints Principales

### Autenticación
| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/auth/login` | Obtener token JWT |

### Productos
| Método | Endpoint | Rol | Descripción |
|---|---|---|---|
| GET | `/productos` | ALL | Listar productos (con filtros opcionales) |
| GET | `/productos/{id}` | ALL | Obtener producto por ID |
| GET | `/productos/alertas` | ADMIN, ALMACENISTA | Productos con stock crítico |
| POST | `/productos` | ADMIN | Crear producto |
| PUT | `/productos/{id}` | ADMIN | Actualizar producto |
| DELETE | `/productos/{id}` | ADMIN | Desactivar producto |

### Movimientos de Inventario
| Método | Endpoint | Rol | Descripción |
|---|---|---|---|
| POST | `/movimientos` | ADMIN, ALMACENISTA | Registrar entrada o salida |
| GET | `/movimientos` | ALL | Listar todos los movimientos |
| GET | `/movimientos/producto/{id}` | ALL | Historial por producto |
| GET | `/movimientos/reporte` | ADMIN | Reporte por fechas y tipo |

### Categorías / Proveedores / Usuarios
| Método | Endpoint | Descripción |
|---|---|---|
| GET/POST/PUT/DELETE | `/categorias` | CRUD de categorías |
| GET/POST/PUT/DELETE | `/proveedores` | CRUD de proveedores |
| GET/POST/PUT/DELETE | `/usuarios` | CRUD de usuarios (Solo ADMIN) |

---

## 🧪 Pruebas

```bash
# Ejecutar todas las pruebas
mvn test

# Solo pruebas unitarias
mvn test -Dtest="*ServiceTest"

# Solo pruebas de integración
mvn test -Dtest="*ControllerTest"

# Con reporte de cobertura
mvn verify
```

**Clases de prueba incluidas:**
- `ProductServiceTest` – 11 casos de prueba
- `MovementServiceTest` – 9 casos de prueba  
- `CategoryServiceTest` – 5 casos de prueba
- `ProductControllerTest` – 8 casos de integración con MockMvc

---

## 🏗️ Principios Aplicados

- **SOLID**: SRP, OCP, LSP, ISP, DIP implementados en toda la arquitectura
- **Código Limpio**: Nombres descriptivos, métodos cortos, sin magia numérica
- **Refactorización**: Extracción de métodos privados, eliminación de duplicación
- **Arquitectura en Capas**: Controller → Service → Repository → Entity
- **Scrum**: 3 Sprints de 2 semanas, Product Backlog con 12 Historias de Usuario

---

## 📊 Reglas de Negocio Implementadas

| RN | Descripción |
|---|---|
| RN-01 | El stock nunca puede ser negativo (valida en MovementService) |
| RN-02 | precioVenta >= precioCosto (valida en ProductService) |
| RN-03 | Solo ADMIN puede crear/modificar/eliminar productos |
| RN-04 | Solo ADMIN/ALMACENISTA pueden registrar movimientos |
| RN-05 | CONSULTOR solo tiene acceso de lectura |
| RN-06 | Alerta cuando stockActual <= stockMinimo |
| RN-07 | Los movimientos son inmutables (no se pueden eliminar) |
| RN-08 | Productos con movimientos se inactivan, no se eliminan |

---

## 🐳 Comandos Docker Útiles

```bash
# Ver estado de los contenedores
docker-compose ps

# Ver logs en tiempo real
docker-compose logs -f app

# Acceder al contenedor de la app
docker exec -it agroinventario-app sh

# Acceder a PostgreSQL
docker exec -it agroinventario-db psql -U agroadmin -d agroinventario

# Reconstruir solo la app (si cambias código)
docker-compose up --build -d app

# Eliminar todo (incluyendo volúmenes de datos)
docker-compose down -v
```

---

## 👥 Autores

- **Gustavo** – Product Owner / Backend Developer
- **Elvis** – Scrum Master / Backend Developer  
- **Greys** – Backend Developer / QA
- **Liseth** – Scrum Master / Backend Developer  

**Universidad de Cartagena**  
**Asignatura:** Ingeniería de Software    
**Año:** 2026
