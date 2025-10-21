FROM eclipse-temurin:17-jdk-alpine as build
WORKDIR /workspace/app

# Maven wrapper ve parent pom'u kopyala
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

# Common-lib'i kopyala
COPY common-lib common-lib

# Search service'i kopyala
COPY search-service/pom.xml search-service/
COPY search-service/src search-service/src

# Build
RUN chmod +x mvnw
RUN ./mvnw install -pl common-lib -am -DskipTests
RUN ./mvnw package -pl search-service -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

COPY --from=build /workspace/app/search-service/target/search-service-1.0.0.jar app.jar

EXPOSE 8083

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
