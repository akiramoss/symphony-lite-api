FROM eclipse-temurin:17-jdk AS build
WORKDIR /app
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .
RUN ./mvnw -B -q dependency:go-offline
COPY src src
# The suite runs in CI; the image only packages the application.
RUN ./mvnw -B -q -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd --system --no-create-home symphony
COPY --from=build /app/target/*.jar app.jar
USER symphony
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
