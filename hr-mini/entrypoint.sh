#!/bin/sh
# Точка входа контейнера: собирает параметры подключения к PostgreSQL
# из переменных окружения облачной платформы и запускает приложение.
set -e

if [ -z "${SPRING_DATASOURCE_URL:-}" ] && [ -n "${POSTGRES_HOST:-}" ]; then
  export SPRING_DATASOURCE_URL="jdbc:postgresql://${POSTGRES_HOST}:${POSTGRES_PORT:-5432}/${POSTGRES_DB:-hrmini}"
  export SPRING_DATASOURCE_USERNAME="${POSTGRES_USER:-hrmini}"
  export SPRING_DATASOURCE_PASSWORD="${POSTGRES_PASSWORD:-hrmini}"
fi

exec java -jar /app/app.jar
