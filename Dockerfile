FROM eclipse-temurin:8-jre-jammy

WORKDIR /app

COPY target/bp-calculator-1.0.0.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
