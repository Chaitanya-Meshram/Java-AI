## --- Stage 1: Build the application ---
#FROM maven:3.9-eclipse-temurin-21-alpine AS builder
#WORKDIR /build
#
#COPY pom.xml .
#COPY src ./src
#
## Build the JAR and remove any non-runnable plain JARs
#RUN mvn clean package -DskipTests && rm -f target/*-plain.jar





# --- Stage 2: Create the lightweight runtime image ---
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app

# Copy the remaining runnable Spring Boot JAR
#COPY --from=builder /build/target/*.jar /app/javaAI-docker.jar
COPY ./target/*.jar /app/javaAI-docker.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "javaAI-docker.jar"]


