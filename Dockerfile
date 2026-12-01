# Stage 1: Build the JAR file
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copy the Maven project files
COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src

# Build the JAR file
RUN mvn -B clean package -DskipTests

# Stage 2: Create the final image
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/PortfolioTracker-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
