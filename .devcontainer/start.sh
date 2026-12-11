#!/bin/sh
# Запуск приложения при каждом старте контейнера (postStartCommand).
# PostgreSQL и приложение поднимаются в фоне, логи — в /tmp/app.log.
set -e

sudo service postgresql start >/dev/null 2>&1 || true

cd hr-mini
nohup sh mvnw -q spring-boot:run > /tmp/app.log 2>&1 &
echo "Приложение запускается: http://localhost:8080/login (лог: /tmp/app.log)"
