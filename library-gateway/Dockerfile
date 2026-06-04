# 多阶段：从官方镜像取 SkyWalking Java Agent，再打入运行镜像
FROM apache/skywalking-java-agent:9.2.0-java17 AS agent

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=agent /skywalking/agent /skywalking/agent
COPY target/library-gateway.jar app.jar
ENV TZ=Asia/Shanghai
# 通过 JAVA_OPTS 注入 -javaagent 即可开启链路追踪（见 docker-compose-app.yml）
ENTRYPOINT ["sh","-c","java $JAVA_OPTS -jar app.jar"]
