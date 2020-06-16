#!/usr/bin/env bash

version="${1:-0.0.1-SNAPSHOT}"

docker run --name sico -p 8765:8080 --rm -d "robopop/silicon-coppelia:$version"
