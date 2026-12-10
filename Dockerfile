# Step 3: the simplest version. It needs the JAR to be built first, on your Mac:
#   ./gradlew :server:shadowJar
# (Step 4 improves this, so Docker builds the JAR itself.)

# 1. Start from an image that already contains Linux and Java 21 (made by the Eclipse Temurin project).
FROM eclipse-temurin:21-jre

# 2. Copy our fat JAR from your Mac into the image.
COPY server/build/libs/server-all.jar /app/app.jar

# 3. The command that runs when a container starts from this image.
CMD ["java", "-jar", "/app/app.jar"]
