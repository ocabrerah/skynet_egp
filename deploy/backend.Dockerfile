FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY backend ./backend
RUN mvn -B -f backend/pom.xml package -DskipTests
ARG MODULE
RUN mkdir /result && cp backend/${MODULE}/target/${MODULE}-1.0.0.jar /result/app.jar
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
RUN groupadd --system skynet && useradd --system --gid skynet skynet && mkdir -p /app/storage/evidencias && chown -R skynet:skynet /app
COPY --from=build /result/app.jar /app/app.jar
USER skynet
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
