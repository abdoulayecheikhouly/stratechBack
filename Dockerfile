FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src src
RUN mvn -q -B package -DskipTests

FROM eclipse-temurin:25-jre
WORKDIR /app
RUN useradd --system --create-home stratech && mkdir -p /app/media && chown stratech /app/media
COPY --from=build /app/target/stratech-backend-*.jar app.jar
USER stratech
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
