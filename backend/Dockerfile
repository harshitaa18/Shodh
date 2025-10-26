FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Install Docker CLI to communicate with host Docker
RUN apk add --no-cache docker-cli

COPY --from=build /app/target/*.jar app.jar

# Create temp directory for submissions
RUN mkdir -p /tmp/submissions

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]