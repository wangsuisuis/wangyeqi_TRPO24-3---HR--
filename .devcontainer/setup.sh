#!/bin/sh
# Установка PostgreSQL и первичная сборка проекта.
# Запускается один раз при создании Codespace (postCreateCommand).
set -e

echo "==> Устанавливаю PostgreSQL"
sudo apt-get update -qq
sudo DEBIAN_FRONTEND=noninteractive apt-get install -y -qq postgresql postgresql-contrib >/dev/null

echo "==> Поднимаю сервер"
sudo service postgresql start

echo "==> Создаю пользователя и базу"
cat > /tmp/init_role.sql <<'SQL'
DO $$
BEGIN
   IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'hrmini') THEN
      CREATE ROLE hrmini LOGIN PASSWORD 'hrmini';
   END IF;
END
$$;
SQL
sudo su postgres -c "psql -q -f /tmp/init_role.sql"

if ! sudo su postgres -c "psql -tAc \"SELECT 1 FROM pg_database WHERE datname='hrmini'\"" | grep -q 1; then
  sudo su postgres -c "createdb -O hrmini hrmini"
fi

echo "==> Собираю приложение"
cd hr-mini
sh mvnw -q -B -DskipTests package

echo "==> Готово"
