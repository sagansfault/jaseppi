FROM maven:3.9-eclipse-temurin-25 AS build
RUN apt-get update && apt-get install -y --no-install-recommends git && rm -rf /var/lib/apt/lists/*

# sf6j is not on any Maven repository, so build it and install it into this image's local Maven repository.
# Docker caches this step: to pick up new sf6j commits, rebuild with "docker compose build --no-cache jaseppi".
RUN git clone https://github.com/sagansfault/sf6j.git /usr/src/sf6j
RUN mvn -B -f /usr/src/sf6j/pom.xml clean install

# Download the bot's libraries before copying the source, so a code-only change reuses this cached step.
WORKDIR /usr/src/app
COPY pom.xml .
RUN mvn -B dependency:resolve dependency:resolve-plugins
COPY src src
RUN mvn -B clean package

FROM eclipse-temurin:25-jre
WORKDIR /usr/app
COPY --from=build /usr/src/app/target/jaseppi-0.1.0.jar jaseppi.jar
# The bot reads config.json from this folder. docker-compose.yml mounts the Pi's config.json here.
# jdave loads Discord's native voice encryption library, which newer Java versions only allow when native access is turned on.
CMD ["java", "--enable-native-access=ALL-UNNAMED", "-jar", "jaseppi.jar"]
