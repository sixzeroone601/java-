# syntax=docker/dockerfile:1

# ---------- 构建阶段：在容器内用 Maven 打包，无需服务器安装 JDK/Maven ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

# 先只复制 pom.xml 并预下载依赖，利用 Docker 层缓存加速后续构建
COPY pom.xml .
RUN mvn -B dependency:go-offline

# 再复制源码并打包（跳过测试以加快构建）
COPY src ./src
RUN mvn -B clean package -DskipTests

# ---------- 运行阶段：仅包含 JRE，镜像更小 ----------
FROM eclipse-temurin:17-jre
WORKDIR /app

# 时区设置为上海
ENV TZ=Asia/Shanghai

# 从构建阶段复制生成的可执行 jar
COPY --from=build /build/target/CRM-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8086

# 使用 prod 配置启动；容器友好的 JVM 内存参数
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar", "--spring.profiles.active=prod"]
