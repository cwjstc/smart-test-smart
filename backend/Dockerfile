# ---------- 构建阶段 ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace

# 先拷贝 pom 预下载依赖，利用镜像层缓存
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q -DskipTests package

# ---------- 运行阶段 ----------
FROM eclipse-temurin:21-jre
WORKDIR /app

RUN useradd --system --uid 10001 appuser
COPY --from=build /workspace/target/CaseController-0.0.1-SNAPSHOT.jar app.jar
USER appuser

EXPOSE 8089
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
