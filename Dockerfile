# Multi-stage Docker build for Unity Bank + Unity Pay (Java 17 / Jakarta Servlet 6 / Tomcat 10.1)
# Ready for Railway, Render, Fly.io, or any Docker host with MySQL/MariaDB.
#
# Option 1 (Explicit env vars):
#   BANK_DB_URL=jdbc:mysql://<host>:3306/bank_management_system?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata
#   BANK_DB_USERNAME=<db_user>
#   BANK_DB_PASSWORD=<db_password>
#
# Option 2 (Railway MySQL plugin — auto-detected):
#   MYSQLHOST, MYSQLPORT, MYSQLDATABASE, MYSQLUSER, MYSQLPASSWORD

FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests clean package

FROM tomcat:10.1-jdk17-temurin
RUN rm -rf /usr/local/tomcat/webapps/*
# Deploy as ROOT.war so the app serves directly at "/" (e.g. https://your-app.up.railway.app/)
COPY --from=builder /build/target/bank-system.war /usr/local/tomcat/webapps/ROOT.war

# Enable gzip compression & dynamically bind to cloud-injected ${PORT:-8080}
RUN sed -i 's/port="8080"/port="8080" compression="on" compressionMinSize="1024" compressibleMimeType="text\/html,text\/xml,text\/plain,text\/css,application\/javascript,application\/json,image\/svg+xml"/' /usr/local/tomcat/conf/server.xml

EXPOSE 8080
CMD ["sh", "-c", "sed -i \"s/port=\\\"8080\\\"/port=\\\"${PORT:-8080}\\\"/\" /usr/local/tomcat/conf/server.xml && exec catalina.sh run"]
