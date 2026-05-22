# =====================================================
# Dockerfile - AgroInventario API
# Build multi-etapa para imagen optimizada
# =====================================================

# ---- Etapa 1: Build con Maven ----
FROM maven:3.9.6-eclipse-temurin-17 AS builder
LABEL maintainer="Grupo CIPA - Universidad de Cartagena"

WORKDIR /app

# Copiar pom.xml primero para aprovechar caché de dependencias
COPY pom.xml .
RUN mvn dependency:go-offline -B --no-transfer-progress

# Copiar código fuente y compilar
COPY src ./src
RUN mvn clean package -DskipTests --no-transfer-progress

# ---- Etapa 2: Runtime mínimo ----
FROM eclipse-temurin:17-jre-jammy

WORKDIR /app

# Crear usuario no-root por seguridad
RUN groupadd -r agroinventario && useradd -r -g agroinventario agroinventario

# Copiar el jar desde la etapa de build
COPY --from=builder /app/target/agroinventario-api-1.0.0.jar app.jar

# Cambiar propietario
RUN chown -R agroinventario:agroinventario /app
USER agroinventario

# Puerto de la aplicación
EXPOSE 8080

# Health check para Docker
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8080/api/v1/actuator/health || exit 1

# Variables de entorno con valores por defecto
ENV SPRING_PROFILES_ACTIVE=docker
ENV JAVA_OPTS="-Xms256m -Xmx512m -XX:+UseContainerSupport"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
