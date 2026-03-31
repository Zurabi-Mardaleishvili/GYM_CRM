FROM eclipse-temurin:21-jdk-jammy
WORKDIR /app

COPY target/workload_service-0.0.1-SNAPSHOT.jar workload_service.jar

EXPOSE 8082

ENTRYPOINT ["java", "-jar", "workload_service.jar"]