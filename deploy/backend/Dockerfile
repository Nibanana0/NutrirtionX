# 后端镜像：只负责运行已打包好的 app.jar（构建在 Windows 本机完成）
FROM eclipse-temurin:17-jre-jammy

WORKDIR /app

COPY app.jar /app/app.jar

ENV TZ=Asia/Shanghai \
    JAVA_OPTS="-Xms256m -Xmx512m -XX:MaxMetaspaceSize=160m -Duser.timezone=Asia/Shanghai"

EXPOSE 8088

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
