FROM maven:3-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY src/ src/
RUN mvn -B package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /build/target/todo-0.0.1-SNAPSHOT.jar /app/todo.jar
USER 10001:10001
EXPOSE 10000
ENTRYPOINT ["java", "-Xms48m", "-Xmx192m", "-XX:+UseSerialGC", "-XX:MaxMetaspaceSize=128m", "-XX:ReservedCodeCacheSize=48m", "-XX:MaxDirectMemorySize=24m", "-Xss512k", "-jar", "/app/todo.jar", "--spring.profiles.active=render"]
