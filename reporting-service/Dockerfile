# ===== 1. Build Stage =====
FROM maven:3.9.6-eclipse-temurin-17 AS build

WORKDIR /app

# Copy parent POM first
COPY pom.xml .
# Copy service POM and source
COPY reporting-service/pom.xml ./reporting-service/
COPY reporting-service/src ./reporting-service/src

# Create placeholder POM files for other modules to satisfy Maven validation
RUN mkdir -p api-gateway service-discovery user-service ticket-service assignment-service notification-service && \
    for module in api-gateway service-discovery user-service ticket-service assignment-service notification-service; do \
        echo '<?xml version="1.0"?><project><modelVersion>4.0.0</modelVersion><parent><groupId>com.gvkss.patil</groupId><artifactId>ticketing-system</artifactId><version>0.0.1-SNAPSHOT</version></parent><artifactId>'$module'</artifactId><version>0.0.1-SNAPSHOT</version><packaging>pom</packaging></project>' > $module/pom.xml && \
        mkdir -p $module/src/main/java $module/src/main/resources; \
    done

# Install parent POM first (non-recursive), then build the reporting-service module
RUN mvn install -N -DskipTests && \
    mvn clean package -pl reporting-service -am -DskipTests

# ===== 2. Run Stage =====
FROM eclipse-temurin:17-jdk-alpine

WORKDIR /app

# Install curl for health checks
RUN apk add --no-cache curl

# Copy built JAR from build stage
COPY --from=build /app/reporting-service/target/*.jar app.jar

# Expose port
EXPOSE 8085

# Run the Spring Boot app
ENTRYPOINT ["java", "-jar", "app.jar"]

