FROM maven:3-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src src
RUN --mount=type=cache,target=/root/.m2 mvn -B -q package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system app
COPY --from=build /app/target/whatsapp-backend-1.0.0.jar app.jar
USER app
EXPOSE 8000 8001
ENTRYPOINT ["java", "-jar", "app.jar"]
