FROM eclipse-temurin:25-jre
RUN useradd --system --uid 10001 --user-group --create-home procureflow
WORKDIR /app
COPY target/procureflow-api-0.1.0-SNAPSHOT.jar /app/app.jar
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java","-XX:MaxRAMPercentage=75.0","-XX:+ExitOnOutOfMemoryError","-jar","/app/app.jar"]
