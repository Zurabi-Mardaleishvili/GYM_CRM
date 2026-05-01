FROM eclipse-temurin:21-jdk-jammy
WORKDIR /app

COPY target/gym_crm_service-0.0.1-SNAPSHOT.jar gym_crm_service.jar

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "gym_crm_service.jar"]