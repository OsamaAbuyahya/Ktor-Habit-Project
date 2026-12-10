# The server's image, in two stages:
#   1. build: a full JDK + Gradle compile the server into one fat JAR, inside Docker.
#   2. run:   only a small Java runtime + that JAR. No source, no Gradle, no compiler.
# So the image can be built anywhere (Railway, CI), is smaller, and has less that could be attacked.

# ---------- Stage 1: build ----------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /src

# The Gradle project also contains the Android app, and Android modules need an Android SDK *path*
# just to load. We only build the server, so no Android task runs: an empty folder is enough.
ENV ANDROID_HOME=/opt/android-sdk
RUN mkdir -p $ANDROID_HOME

# Layer caching: copy only the Gradle files first and let Gradle download itself in its own layer.
# Docker reuses this layer while these files don't change, so code-only changes rebuild faster.
COPY gradlew settings.gradle.kts build.gradle.kts gradle.properties ./
COPY gradle ./gradle
RUN ./gradlew --version --no-daemon

# Now the code, then build the fat JAR.
COPY . .
RUN ./gradlew :server:shadowJar --no-daemon --console=plain

# ---------- Stage 2: run ----------
# Alpine Linux: a tiny base system, instead of a full Ubuntu.
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Don't run as root: create a normal user with no special rights, and switch to it.
RUN adduser -S -H hayya
USER hayya

# Take ONLY the JAR from stage 1. Everything else in stage 1 (source, Gradle, JDK) is thrown away.
COPY --from=build /src/server/build/libs/server-all.jar app.jar

# The host sets PORT (application.yaml reads it); 8080 is the default.
EXPOSE 8080
# Java may use up to 75% of the container's memory, instead of guessing from the whole machine.
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
