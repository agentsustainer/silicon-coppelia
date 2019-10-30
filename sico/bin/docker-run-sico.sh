#!/usr/bin/env bash

docker run --name sico -p 8765:8080 --rm -d robopop/silicon-coppelia java -jar sico-0.0.1-SNAPSHOT.jar