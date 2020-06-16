#!/usr/bin/env bash

BIN="$(cd "$(dirname "$0")" ; pwd)"
PROJECT="$(dirname "${BIN}")"

curl -sS -D - http://localhost:8765/actuator/health
echo

curl -H "Content-Type: application/json" --request POST -d "@${PROJECT}/data/input.json" -sS -D - http://localhost:8765/api/appraise/test
echo
