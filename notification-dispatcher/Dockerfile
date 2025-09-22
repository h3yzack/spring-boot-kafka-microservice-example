FROM gradle:8.14.3-jdk17 AS builder
WORKDIR /home/project
COPY . .
RUN gradle :notification-dispatcher:bootJar --no-daemon -x test

FROM eclipse-temurin:17-jre
WORKDIR /app
RUN mkdir -p /app/logs
COPY --from=builder /home/project/notification-dispatcher/build/libs/notification-dispatcher-*-SNAPSHOT.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java","-jar","/app/app.jar"]