#!/usr/bin/env bash
set -e
cd "$(dirname "$0")/.."
cd deploy/docker
docker-compose up --build
