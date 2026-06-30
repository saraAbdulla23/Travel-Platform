FROM eclipse-temurin:21-jdk-alpine

WORKDIR /app

COPY ./target/report-service-0.0.1-SNAPSHOT.jar /app/app.jar

EXPOSE 8038

CMD ["java", "-jar", "app.jar"]
