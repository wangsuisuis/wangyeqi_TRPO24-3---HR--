#!/bin/sh
# Запуск приложения при каждом старте контейнера (postStartCommand).
# PostgreSQL и приложение поднимаются в фоне, логи — в /tmp/app.log.
set -e

sudo service postgresql start >/dev/null 2>&1 || true

# ждём, пока PostgreSQL начнёт принимать подключения
i=0
while [ $i -lt 30 ]; do
  if pg_isready -h 127.0.0.1 -p 5432 -q; then break; fi
  sleep 1
  i=$((i + 1))
done

# приложение уже запущено — второй экземпляр не нужен
if curl -sf -o /dev/null http://127.0.0.1:8080/login; then
  echo "Приложение уже работает: http://localhost:8080/login"
  exit 0
fi

cd hr-mini
nohup sh mvnw -q spring-boot:run > /tmp/app.log 2>&1 &
echo "Приложение запускается: http://localhost:8080/login (лог: /tmp/app.log)"
