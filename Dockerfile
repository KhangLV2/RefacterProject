FROM maven:3.9.6-amazoncorretto-17-debian AS build
# mkdir directory
WORKDIR /app
# copy <source> <dest>
COPY pom.xml .
# copy src
COPY src ./src
RUN mvn clean package -DskipTests

FROM openjdk:17-ea-oracle

WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
COPY uploads ./uploads
EXPOSE 8080

ENTRYPOINT ["java","-jar","app.jar"]