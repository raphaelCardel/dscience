FROM eclipse-temurin:17-jdk-alpine
ARG JAR_FILE=target/*.jar
COPY ./target/recruitment_task_ii-0.0.1-SNAPSHOT.jar app.jar
CMD ["java", "-jar", "/app.jar"]