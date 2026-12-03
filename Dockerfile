FROM eclipse-temurin:25-jre
WORKDIR /app
COPY target/spring-otel-demo-0.0.1-SNAPSHOT.jar app.jar
USER 10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
