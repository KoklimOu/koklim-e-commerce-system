# Use GraalVM Community JDK 25 (or replace with 21 / 17)
FROM ghcr.io/graalvm/jdk-community:25

WORKDIR /app

# Copy your pre-built JAR file
COPY ./*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "-Dserver.port=8080", "app.jar"]
