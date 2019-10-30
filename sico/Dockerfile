FROM openjdk:8
ARG BUILD_VERSION

EXPOSE 8080
ENV SICO_DATA_SOURCE="file"

ADD sico-${BUILD_VERSION}.jar /sico-${BUILD_VERSION}/

WORKDIR sico-${BUILD_VERSION}
CMD ./bin/sicoWebServer -WebServer.preferredPort 8080 examples/silicon-coppelia-webserver.xml
