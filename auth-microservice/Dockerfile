FROM openjdk:17-jdk-slim
EXPOSE 8082
ADD build/libs/auth-microservice-0.0.1-SNAPSHOT.jar auth.jar
ENTRYPOINT ["java","-jar","/auth.jar"]