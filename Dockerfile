FROM node:26-alpine AS frontend-build
WORKDIR /app/frontend
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

FROM maven:3.10.2-eclipse-temurin-27 AS backend-build
WORKDIR /app/backend
COPY backend/pom.xml ./
COPY backend/src ./src
COPY --from=frontend-build /app/frontend/dist ./src/main/resources/static
RUN mvn --batch-mode --no-transfer-progress -DskipTests package

FROM eclipse-temurin:25-jre
RUN useradd --system --uid 10001 --user-group --create-home procureflow
WORKDIR /app
COPY --from=backend-build /app/backend/target/procureflow-api-0.1.0-SNAPSHOT.jar /app/app.jar
ENV SERVER_PORT=8080 SERVER_FORWARD_HEADERS_STRATEGY=framework SESSION_COOKIE_SECURE=true
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java","-XX:MaxRAMPercentage=75.0","-XX:+ExitOnOutOfMemoryError","-jar","/app/app.jar"]
