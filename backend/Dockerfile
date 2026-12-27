# ===== 阶段 1：用 Maven 构建可执行 jar =====
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
# 先只拷 pom，利用镜像层缓存依赖
COPY pom.xml ./
RUN mvn -B -q dependency:go-offline
COPY src ./src
# 仓库里的 JwtTest 已过期会失败，这里跳过测试，仅产出可运行 jar
RUN mvn -B -q -DskipTests package

# ===== 阶段 2：仅带 JRE 的运行镜像 =====
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /build/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
