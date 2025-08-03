FROM maven:3.9.0-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/brokerage-1.0.0.jar ./brokerage.jar
EXPOSE 8080
ENV jwt.secret=ReplaceThisWithAStrongRandomSecretKey_ChangeMe
ENTRYPOINT ["java","-jar","/app/brokerage.jar"]
