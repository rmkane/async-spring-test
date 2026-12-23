# syntax=docker/dockerfile:1
# Build from the server/ directory (multi-module reactor):
#   docker build -f api-webflux/Dockerfile -t async-spring-test/api-webflux .

FROM maven:3-eclipse-temurin-25 AS build
WORKDIR /src
COPY .mvn .mvn
COPY pom.xml .
COPY core-service/pom.xml core-service/
COPY api-webmvc/pom.xml api-webmvc/
COPY api-webflux/pom.xml api-webflux/
COPY core-service/src core-service/src
COPY api-webflux/src api-webflux/src
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -q -pl api-webflux -am package -DskipTests \
 && cp api-webflux/target/api-webflux-*.jar /app.jar

FROM eclipse-temurin:25-jre
WORKDIR /app
RUN useradd --system --uid 1001 spring
USER spring
COPY --from=build /app.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
