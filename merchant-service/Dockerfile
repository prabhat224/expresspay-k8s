# Stage 1: build the application
FROM eclipse-temurin:17-jdk AS build
WORKDIR /build

# Dependencies first, so Docker can reuse this layer when only code changes
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN ./mvnw -B -q dependency:go-offline
COPY src src
RUN ./mvnw -B -q clean package -DskipTests
RUN cp target/*.jar app.jar && java -Djarmode=tools -jar app.jar extract --layers --destination extracted

# Stage 2: the image that runs
FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd --system --uid 10001 appuser
COPY --from=build /build/extracted/dependencies/ ./
COPY --from=build /build/extracted/spring-boot-loader/ ./
COPY --from=build /build/extracted/snapshot-dependencies/ ./
COPY --from=build /build/extracted/application/ ./
USER 10001
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]