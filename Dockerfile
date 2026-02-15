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

# Copy the built JAR from build stage
COPY --from=build /app/build/libs/calculator-1.0.0.jar ./calculator.jar

# Copy sample input file
COPY sample_input.txt ./sample_input.txt

# Expose web server port
EXPOSE 8080

# Default command: run web server
CMD ["java", "-jar", "calculator.jar", "--web"]

# Alternative commands:
# CLI mode: docker run calculator java -jar calculator.jar sample_input.txt
# Interactive: docker run -it calculator java -jar calculator.jar
