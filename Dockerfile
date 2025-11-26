FROM maven:3.9.9-eclipse-temurin-24-alpine AS builder
LABEL authors="williamhubaux"

WORKDIR /app
COPY pom.xml ./

RUN mvn dependency:go-offline --batch-mode
COPY src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:24-jre-alpine AS runner

EXPOSE 8081

RUN addgroup -S app-runner \
 && adduser  -S -G app-runner app-runner

USER app-runner
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar

ENV JAVA_OPTS="-Xms256m -Xmx512m"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]