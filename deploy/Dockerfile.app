FROM eclipse-temurin:17-jdk AS build
WORKDIR /workspace
COPY .mvn .mvn
COPY mvnw pom.xml ./
COPY book-core/pom.xml book-core/pom.xml
COPY book-api/pom.xml book-api/pom.xml
COPY book-ai/pom.xml book-ai/pom.xml
COPY book-app/pom.xml book-app/pom.xml
COPY book-gateway/pom.xml book-gateway/pom.xml
RUN --mount=type=cache,target=/root/.m2 ./mvnw -pl book-app -am dependency:go-offline -DskipTests
COPY book-core/src book-core/src
COPY book-api/src book-api/src
COPY book-app/src book-app/src
RUN --mount=type=cache,target=/root/.m2 ./mvnw -pl book-app -am package -DskipTests

FROM eclipse-temurin:17-jre
RUN apt-get update \
    && apt-get install -y --no-install-recommends postgresql-client \
    && rm -rf /var/lib/apt/lists/* \
    && useradd --system --uid 10001 --create-home appuser
WORKDIR /app
COPY --from=build /workspace/book-app/target/book-app-0.0.1-SNAPSHOT.jar /app/app.jar
COPY --from=build /workspace/book-app/src/main/resources/db/01-schema.sql /app/db/01-schema.sql
USER appuser
EXPOSE 8081
ENTRYPOINT ["sh", "-c", "set -eu; until pg_isready -q; do sleep 2; done; psql -v ON_ERROR_STOP=1 -f /app/db/01-schema.sql; exec java -XX:MaxRAMPercentage=75.0 -jar /app/app.jar"]
