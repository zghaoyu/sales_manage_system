FROM maven:3.9.9-eclipse-temurin-17 AS build

ARG SERVICE_NAME
WORKDIR /workspace

COPY backend ./backend
WORKDIR /workspace/backend

RUN test -n "$SERVICE_NAME"
RUN mvn -pl "$SERVICE_NAME" -am -DskipTests package

FROM eclipse-temurin:17-jre

ARG SERVICE_NAME
ENV JAVA_OPTS=""
ENV TZ=Asia/Shanghai

WORKDIR /app
COPY --from=build /workspace/backend/${SERVICE_NAME}/target/${SERVICE_NAME}-*.jar /app/app.jar

EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
