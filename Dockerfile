# Build stage: JDK + Maven wrapper.
FROM eclipse-temurin:25-jdk-alpine AS build
WORKDIR /build

# Dependencies first, so source-only changes reuse this layer.
COPY mvnw pom.xml ./
COPY .mvn/ .mvn/
RUN ./mvnw -B -q dependency:go-offline

# Tests are not run here: they need Docker (Testcontainers) and run in CI.
COPY src/ src/
RUN ./mvnw -B -q package -Dmaven.test.skip=true

# Split the jar into layers, ordered from least to most frequently changed.
RUN cp target/*.jar application.jar \
    && java -Djarmode=tools -jar application.jar extract --layers --destination extracted

# Runtime stage: JRE only, non-root.
FROM eclipse-temurin:25-jre-alpine
WORKDIR /application
RUN addgroup -S -g 10001 app && adduser -S -u 10001 -G app app

COPY --from=build /build/extracted/dependencies/ ./
COPY --from=build /build/extracted/spring-boot-loader/ ./
COPY --from=build /build/extracted/snapshot-dependencies/ ./
COPY --from=build /build/extracted/application/ ./

# Numeric id, so Kubernetes can verify runAsNonRoot.
USER 10001:10001
EXPOSE 8080
# Size the heap from the container's memory limit.
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"
ENTRYPOINT ["java", "-jar", "application.jar"]
