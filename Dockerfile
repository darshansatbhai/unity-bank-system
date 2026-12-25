# Multi-stage build for deploying Unity Bank + Unity Pay (Java 17 / Tomcat 10.1 WAR)
# Ready for Railway, Render, Fly.io, or any Docker host with MySQL/MariaDB.
# Required runtime env vars:
#   BANK_DB_URL=jdbc:mysql://<host>:3306/bank_management_system?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata
#   BANK_DB_USERNAME=<db_user>
#   BANK_DB_PASSWORD=<db_password>

FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests clean package

FROM tomcat:10.1-jdk17-temurin
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=builder /build/target/bank-system.war /usr/local/tomcat/webapps/bank-system.war
EXPOSE 8080
CMD ["catalina.sh", "run"]
