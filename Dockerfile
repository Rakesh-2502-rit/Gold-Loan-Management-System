# ============================================================================
# Stage 1: Build WAR with Maven & JDK 21
# ============================================================================
FROM maven:3.9.9-eclipse-temurin-21 AS builder
WORKDIR /build

COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B clean package -DskipTests

# ============================================================================
# Stage 2: Run on Apache Tomcat 10.1 (Jakarta EE 10 / JDK 21)
# ============================================================================
FROM tomcat:10.1-jdk21-temurin

# Remove default sample webapps and deploy as ROOT.war
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=builder /build/target/gold-loan-management-system.war /usr/local/tomcat/webapps/ROOT.war

# Enable RemoteIpValve for HTTPS reverse proxies (Render / Vercel) and bind dynamic PORT
RUN sed -i 's|<Engine name="Catalina" defaultHost="localhost">|<Engine name="Catalina" defaultHost="localhost"><Valve className="org.apache.catalina.valves.RemoteIpValve" protocolHeader="x-forwarded-proto" remoteIpHeader="x-forwarded-for" />|' /usr/local/tomcat/conf/server.xml

EXPOSE 8080

CMD ["sh", "-c", "sed -i \"s/port=\\\"8080\\\"/port=\\\"${PORT:-8080}\\\"/\" /usr/local/tomcat/conf/server.xml && catalina.sh run"]
