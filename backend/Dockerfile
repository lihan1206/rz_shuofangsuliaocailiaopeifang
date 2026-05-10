FROM recharge-backend:latest AS builder
WORKDIR /app
COPY settings.xml /usr/share/maven/ref/settings.xml
COPY pom.xml .
RUN mvn -s /usr/share/maven/ref/settings.xml -q -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -s /usr/share/maven/ref/settings.xml -q -DskipTests package

FROM recharge-backend:latest
WORKDIR /app
COPY --from=builder /app/target/formula-system-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
