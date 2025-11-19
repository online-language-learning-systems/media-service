FROM openjdk:17
COPY target/media-service*.jar media-service.jar
ENTRYPOINT ["java", "-jar", "/media-service.jar"]