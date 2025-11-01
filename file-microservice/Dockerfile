FROM openjdk:17-jdk-slim
EXPOSE 8083
ADD build/libs/file-microservice-0.0.1-SNAPSHOT.jar file.jar
ENTRYPOINT ["java","-jar","/file.jar"]