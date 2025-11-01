FROM openjdk:17-jdk-slim
EXPOSE 8081
ADD build/libs/api-gateway-0.0.1-SNAPSHOT.jar gateway.jar
ENTRYPOINT ["java","-jar","/gateway.jar"]