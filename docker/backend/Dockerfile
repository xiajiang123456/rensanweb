# 构建阶段：在容器内编译后端，宿主机无需安装 Maven / JDK
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY backend/pom.xml ./pom.xml
COPY backend/src ./src
RUN mvn -B -q -DskipTests package

# 运行阶段：仅保留 JRE 与 jar
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /build/target/ninja-video-hub-backend-1.0.0.jar /app/app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
