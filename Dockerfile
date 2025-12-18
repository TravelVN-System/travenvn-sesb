# Stage 1: build
# Start with a Maven image that includes JDK 21
FROM maven:3.9.8-amazoncorretto-21 AS build

# Copy source code and pom.xml file to /app folder
WORKDIR /app
COPY . .
COPY src/main/resources/kafka-ssl /app/ssl

# Build source code with maven
RUN mvn install -DskipTests=true

#Stage 2: create image
# Start with Amazon Correto JDK 21
FROM amazoncorretto:21.0.4

# Set working folder to App and copy complied file from above step
WORKDIR /run
COPY --from=build /app/target/tourbookingsytem-0.0.1-SNAPSHOT.jar /run/tourbookingsytem-0.0.1-SNAPSHOT.jar
COPY --from=build /app/ssl /run/ssl

# Command to run the application
ENTRYPOINT ["java", "-jar", "/run/tourbookingsytem-0.0.1-SNAPSHOT.jar"]