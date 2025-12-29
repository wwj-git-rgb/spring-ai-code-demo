# Spring AI Code Dockerfile
# 基于ailpha项目结构优化，保持路径兼容性

FROM openjdk:17-jre-slim

ENV TZ=Asia/Shanghai

EXPOSE 8081/tcp

WORKDIR /usr/hdp/20231103/springai

RUN mkdir -p \
    /usr/hdp/20231103/springai/dbapp \
    /usr/hdp/20231103/springai/conf \
    /usr/hdp/20231103/springai/logs \
    /usr/hdp/20231103/springai/system \
    /usr/hdp/20231103/springai/web \
    /usr/hdp/20231103/springai/config \
    /usr/hdp/20231103/springai/license

COPY spring-ai-code-start/target/spring-ai-code-start-*.jar /usr/hdp/20231103/springai/dbapp/
COPY docker/docker-entrypoint.sh /usr/local/bin/docker-entrypoint.sh
RUN chmod u+x /usr/local/bin/docker-entrypoint.sh

CMD ["/usr/local/bin/docker-entrypoint.sh"]
