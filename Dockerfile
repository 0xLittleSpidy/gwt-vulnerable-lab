# Stage 1: Build the GWT application and package the WAR file
FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /app

# Copy pom.xml and source code
COPY pom.xml .
COPY src ./src

# Compile GWT client and package WAR
RUN mvn clean package -DskipTests

# Stage 2: Runtime Tomcat container
FROM tomcat:9.0-jre17-temurin-jammy

# Remove default ROOT application
RUN rm -rf /usr/local/tomcat/webapps/ROOT /usr/local/tomcat/webapps/ROOT.war

# Copy compiled WAR from builder stage as ROOT.war
COPY --from=builder /app/target/ROOT.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080

CMD ["catalina.sh", "run"]
