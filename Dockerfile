# Multi-stage Docker build for Unity Bank + Unity Pay (Java 17 / Jakarta Servlet 6 / Tomcat 10.1)
# Ready for Railway, Render, Fly.io, or any Docker host with MySQL/MariaDB.
# Pure-JDBC DatabaseBootstrapListener auto-initializes an empty database on first startup.

FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests clean package

FROM tomcat:10.1-jdk17-temurin
RUN rm -rf /usr/local/tomcat/webapps/*

# Deploy as ROOT.war so the app serves directly at "/"
COPY --from=builder /build/target/bank-system.war /usr/local/tomcat/webapps/ROOT.war

# Bundle SQL schema & seed scripts for one-time pure-JDBC auto-bootstrap on empty cloud DB
RUN mkdir -p /opt/unity-sql
COPY database.sql database_unity_upgrade.sql database_unity_seed_500.sql database_upi_prod_upgrade.sql /opt/unity-sql/

# Enable gzip compression on Tomcat HTTP connector
RUN sed -i 's/port="8080"/port="8080" compression="on" compressionMinSize="1024" compressibleMimeType="text\/html,text\/xml,text\/plain,text\/css,application\/javascript,application\/json,image\/svg+xml"/' /usr/local/tomcat/conf/server.xml

COPY docker-entrypoint.sh /usr/local/bin/docker-entrypoint.sh
RUN sed -i 's/\r$//' /usr/local/bin/docker-entrypoint.sh && chmod +x /usr/local/bin/docker-entrypoint.sh

EXPOSE 8080
CMD ["/usr/local/bin/docker-entrypoint.sh"]
