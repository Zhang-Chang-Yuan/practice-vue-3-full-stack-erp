# ---------- 构建阶段：Maven + JDK8 ----------
FROM maven:3.9-eclipse-temurin-8 AS build
WORKDIR /build

# 先只拷 pom，利用镜像层缓存依赖（改代码不会重新下依赖）
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q -DskipTests package

# ---------- 运行阶段：只要 JRE ----------
FROM eclipse-temurin:8-jre
WORKDIR /app
ENV TZ=Asia/Shanghai
COPY --from=build /build/target/erp-server.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-Duser.timezone=Asia/Shanghai", "-Xms256m", "-Xmx512m", "-jar", "app.jar"]
