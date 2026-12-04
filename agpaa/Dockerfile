# ---------- Etapa 1: compilar con Maven ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B clean package -DskipTests

# ---------- Etapa 2: imagen ligera solo con el JRE ----------
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
# Render gratis da 512 MB: se limita el heap de la JVM
ENV JAVA_TOOL_OPTIONS="-Xmx350m -XX:+UseSerialGC"
ENV TZ=America/Mexico_City
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
