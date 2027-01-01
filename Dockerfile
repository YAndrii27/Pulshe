FROM eclipse-temurin:25-jdk

WORKDIR /app

COPY gradlew .
COPY gradle gradle/
COPY build.gradle.kts settings.gradle.kts ./

RUN chmod +x gradlew

COPY src src/

RUN ./gradlew bootJar --no-daemon

ENTRYPOINT ["sh", "-c", "java -jar build/libs/*.jar"]