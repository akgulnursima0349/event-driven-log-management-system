FROM eclipse-temurin:17-jdk-alpine as build
WORKDIR /workspace/app

# Maven wrapper ve parent pom'u kopyala
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

# Common-lib'i kopyala
COPY common-lib common-lib

# Processor service'i kopyala
COPY processor-service/pom.xml processor-service/
COPY processor-service/src processor-service/src

# Build
RUN chmod +x mvnw
RUN ./mvnw install -pl common-lib -am -DskipTests
RUN ./mvnw package -pl processor-service -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

COPY --from=build /workspace/app/processor-service/target/processor-service-1.0.0.jar app.jar

EXPOSE 8082

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
