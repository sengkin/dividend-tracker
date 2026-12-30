# Stage 1 builds the jar; stage 2 keeps only Java and the jar, so the final image is smaller.
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/dividend-tracker-*.jar app.jar
USER 1000
# Inside a container the app must listen on all addresses. Publish it to this computer only: docker run -p 127.0.0.1:8099:8099 ...
ENV BIND_ADDRESS=0.0.0.0
EXPOSE 8099
ENTRYPOINT ["java", "-jar", "app.jar"]
