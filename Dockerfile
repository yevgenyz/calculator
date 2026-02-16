# Multi-stage build for smaller final image
FROM gradle:9.3.1-jdk25-alpine AS build

WORKDIR /app

# Copy Gradle files
COPY build.gradle settings.gradle ./
COPY gradle ./gradle

# Download dependencies (cached layer)
RUN gradle dependencies --no-daemon

# Copy source code
COPY src ./src

# Build the application
RUN gradle shadowJar --no-daemon

# Final stage - minimal runtime image
FROM eclipse-temurin:25-jre-alpine

WORKDIR /app

COPY --from=build /app/build/libs/calculator-*-all.jar ./calculator.jar

# Copy sample input file
COPY sample_input.txt ./sample_input.txt

# Expose web server port
EXPOSE 8080

# Default entrypoint with JVM args to suppress Guice warnings on Java 21+
ENTRYPOINT ["java", \
            "--add-opens=java.base/java.lang=ALL-UNNAMED", \
            "--add-opens=java.base/java.util=ALL-UNNAMED", \
            "-XX:+EnableDynamicAgentLoading", \
            "--sun-misc-unsafe-memory-access=allow", \
            "-jar", \
            "calculator.jar"]

# Run ommands for different operating modes:
# Interactive: docker run -it calculator
# Web: docker run calculator --web
# CLI: docker run calculator sample_input.txt
