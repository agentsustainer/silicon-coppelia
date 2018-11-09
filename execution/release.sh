#!/bin/bash

set -e

cd ..

rm -rf bin
mkdir bin

gradle clean distZip
unzip sico/build/distributions/sico-0.1-SNAPSHOT.zip -d bin

mv bin/sico-0.1-SNAPSHOT/* bin
rmdir bin/sico-0.1-SNAPSHOT

cd -
