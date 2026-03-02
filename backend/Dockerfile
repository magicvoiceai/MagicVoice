# Stage 1: Build the application
FROM maven:3.9.6-eclipse-temurin-17 AS builder

WORKDIR /app

# Copy the project files
COPY pom.xml .

RUN mvn dependency:go-offline -B

COPY src ./src

# Build the application
# Skip tests to speed up the build process
RUN mvn clean package -DskipTests

# Stage 2: Run the application
FROM eclipse-temurin:17-jre

WORKDIR /app

# Copy the built JAR file from the builder stage
COPY --from=builder /app/target/smart-serve-backend-1.0.0.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
