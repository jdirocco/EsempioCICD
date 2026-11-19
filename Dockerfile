FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/diario-allenamenti.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
