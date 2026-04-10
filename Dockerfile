# 多阶段构建
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY yejian-common/ yejian-common/
COPY yejian-domain-identity/ yejian-domain-identity/
COPY yejian-domain-vote/ yejian-domain-vote/
COPY yejian-domain-repair/ yejian-domain-repair/
COPY yejian-domain-finance/ yejian-domain-finance/
COPY yejian-domain-payment/ yejian-domain-payment/
COPY yejian-admin-api/ yejian-admin-api/
COPY yejian-boot/ yejian-boot/
RUN mvn clean package -DskipTests -pl yejian-boot -am

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/yejian-boot/target/yejian-server.jar app.jar
EXPOSE 8080
ENV JAVA_OPTS="-Xms256m -Xmx512m"
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
