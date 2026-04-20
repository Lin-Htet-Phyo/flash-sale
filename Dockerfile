# Stage 1: Build
FROM maven:3.9-eclipse-temurin-17-alpine AS build
WORKDIR /workspace
COPY pom.xml ./
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B -T 1C clean package -DskipTests

# Stage 2: Runtime
FROM eclipse-temurin:17-jre-alpine AS runtime
RUN addgroup -S springgrp && adduser -S springusr -G springgrp
WORKDIR /app
COPY --from=build /workspace/target/*.jar app.jar
RUN chown -R springusr:springgrp /app
USER springusr
EXPOSE 8080
ENTRYPOINT ["java", "-XX:+UseParallelGC", "-jar", "app.jar"]