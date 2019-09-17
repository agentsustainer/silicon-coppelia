FROM openjdk:8
# ADD build/distributions/sico-0.1-SNAPSHOT.tar ./

EXPOSE 8080
ENV SICO_DATA_SOURCE="file"

WORKDIR sico-0.1-SNAPSHOT
CMD ./bin/sicoWebServer -WebServer.preferredPort 8080 examples/silicon-coppelia-webserver.xml
