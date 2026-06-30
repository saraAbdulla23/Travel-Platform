FROM eclipse-temurin:21-jdk-alpine

WORKDIR /app

COPY ./target/booking-service-0.0.1-SNAPSHOT.jar /app/app.jar

EXPOSE 8084

CMD ["java", "-jar", "app.jar"]
