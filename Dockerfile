FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /app
COPY pom.xml .
COPY src src

RUN ./mvnw -B -DskipTests clean package

FROM eclipse-temurin:21-jdk-alpine AS layers
WORKDIR /layers
COPY --from=builder /app/target/*.jar app.jar

RUN java -Djarmode=layertools -jar app.jar extract

FROM eclipse-temurin:21-jre-alpine

RUN addgroup --system spring && adduser --system --ingroup spring spring
USER spring:spring

WORKDIR /app

COPY --from=layers /layers/dependencies/ ./
COPY --from=layers /layers/spring-boot-loader/ ./
COPY --from=layers /layers/snapshot-dependencies/ ./
COPY --from=layers /layers/application/ ./

COPY .env .env

EXPOSE 8092

ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]