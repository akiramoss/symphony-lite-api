FROM node:22-alpine AS web
WORKDIR /web
COPY web/package.json web/package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY web/ .
RUN npm run build

FROM eclipse-temurin:17-jdk AS build
WORKDIR /app
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .
# repo.maven.apache.org fails now and then (#27): try the download up to three times.
RUN for attempt in 1 2 3; do ./mvnw -B -q dependency:go-offline && exit 0; sleep $((attempt * 10)); done; exit 1
COPY src src
# The API also serves the web (REQ-API-007) where no nginx sits in front of it, as on Render.
COPY --from=web /web/dist src/main/resources/static
# The suite runs in CI; the image only packages the application.
RUN ./mvnw -B -q -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd --system --no-create-home symphony
COPY --from=build /app/target/*.jar app.jar
USER symphony
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
