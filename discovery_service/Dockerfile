FROM eclipse-temurin:21-jdk-jammy
WORKDIR /app

COPY target/discovery_service-0.0.1-SNAPSHOT.jar discovery_service.jar

EXPOSE 8761

ENTRYPOINT ["java", "-jar", "discovery_service.jar"]