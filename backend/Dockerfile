FROM eclipse-temurin:21-jdk AS build
WORKDIR /build
COPY --chmod=755 mvnw ./mvnw
COPY .mvn/ .mvn/
COPY pom.xml .
COPY src/ src/
RUN ./mvnw -B -ntp -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /build/target/hub-*.jar app.jar
USER 10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
