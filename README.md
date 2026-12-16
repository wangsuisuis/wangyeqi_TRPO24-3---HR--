# HR-Справочник — информационно-справочная система отдела кадров

[![Открыть в браузере](https://github.com/codespaces/badge.svg)](https://codespaces.new/wangsuisuis/wangyeqi_TRPO24-3---HR--)
[![Java](https://img.shields.io/badge/Java-17-orange)](https://openjdk.org/projects/jdk/17/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-brightgreen)](https://spring.io/projects/spring-boot)

**Живая демонстрация:** <https://symmetrical-guacamole-4jp9grjpw9jh5qrx-8080.app.github.dev> — работает, пока запущен Codespace
(подробности и повторный запуск — в разделе «Открыть в браузере»).

**Нажмите кнопку выше** → GitHub соберёт контейнер с Java и PostgreSQL, запустит
приложение и через 3–5 минут само откроет его в новой вкладке браузера.
Ссылка вида `https://<имя>-8080.app.github.dev` работает, пока запущен Codespace.

Курсовая работа по дисциплине «Современные технологии программирования».
Студент: **Ван Еци**, группа **ТРПО24-3**, руководитель: **Цыренов Д.Г.**

Веб-приложение для автоматизации работы отдела кадров: ведение справочника
сотрудников и подразделений, поиск и сортировка, статистика по кадровому составу,
разграничение прав доступа по ролям.

## Содержание репозитория

| Путь | Что внутри |
|---|---|
| [`hr-mini/`](hr-mini) | исходный код приложения (Spring Boot 3.2, Java 17, Maven) |
| [`.devcontainer/`](.devcontainer) | запуск приложения одной кнопкой в Codespaces |
| [`render.yaml`](render.yaml) | развёртывание на Render (Docker + PostgreSQL) |
| [`screenshots/`](screenshots) | скриншоты интерфейса |
| [`figures/`](figures) | схемы: архитектура, ER-модель, диаграмма классов, варианты использования |
| [`docs/`](docs) | презентация к защите (PPTX и PDF) |

## Презентация к защите

- [Презентация (PPTX)](docs/Презентация_защита_КР.pptx) — 11 слайдов, с заметками докладчика
- [Презентация (PDF)](docs/Презентация_защита_КР.pdf)

Пояснительная записка сдаётся через личный кабинет и в репозитории не публикуется.

## Технологический стек

Java 17 · Spring Boot 3.2 (Spring MVC, Spring Data JPA, Spring Security) ·
Hibernate 6.3 · Thymeleaf · PostgreSQL · Flyway · Bootstrap 5.3 · Maven

## Возможности

- регистрация и вход, пароли хранятся в виде BCrypt-хешей;
- две роли: менеджер по кадрам (`HR`) и администратор (`ADMIN`);
- справочник сотрудников: таблица, постраничный вывод по 5 записей;
- поиск по ФИО, должности и подразделению;
- сортировка по пяти полям с переключением направления;
- добавление, редактирование и удаление карточек (удаление — только администратор);
- административный раздел управления пользователями и ролями;
- страница статистики: численность, средний стаж, распределение по подразделениям;
- валидация ввода и централизованная обработка ошибок (403/404/500);
- защита от SQL-инъекций, XSS и CSRF;
- двуязычный интерфейс: русский и китайский, переключатель RU / 中文 в шапке и на странице входа (выбор хранится в cookie lang).

## Открыть в браузере

### Одна кнопка: Codespaces

[![Открыть в браузере](https://github.com/codespaces/badge.svg)](https://codespaces.new/wangsuisuis/wangyeqi_TRPO24-3---HR--)

Кнопка ведёт на `https://codespaces.new/wangsuisuis/wangyeqi_TRPO24-3---HR--` — то же
самое, что **Code → Codespaces → Create codespace on main**, только одним кликом.

Что происходит дальше:

1. GitHub собирает контейнер из `.devcontainer` — образ Java 17, около 1–2 минут.
2. `postCreateCommand` запускает `.devcontainer/setup.sh`: ставит PostgreSQL внутрь
   контейнера, создаёт базу `hrmini` и пользователя `hrmini`, затем собирает проект
   через `sh mvnw package` (Maven скачивается wrapper-ом).
3. `postStartCommand` запускает `.devcontainer/start.sh`: поднимает PostgreSQL и
   приложение (`mvnw spring-boot:run`). Первый запуск занимает 4–6 минут из-за
   установки пакетов и скачивания зависимостей.
4. Порт **8080** объявлен публичным, поэтому браузер сам откроет приложение по адресу
   `https://<имя-codespace>-8080.app.github.dev`.

Вход: `hr / 123` (менеджер по кадрам) или `admin / 123` (администратор).

Если вкладка **Ports** открылась с пометкой Private (зависит от настроек аккаунта),
правый клик по строке 8080 → **Port Visibility** → **Public** — после этого ссылку
можно отправлять любому человеку. Лог приложения — `/tmp/app.log`.

Ограничения бесплатного тарифа: ссылка живёт, пока запущен Codespace; через 30 минут
простоя он останавливается, и адрес перестаёт отвечать. После следующего запуска
приложение поднимется само, адрес останется прежним.

### Живая ссылка на текущий запуск

<https://symmetrical-guacamole-4jp9grjpw9jh5qrx-8080.app.github.dev>

Адрес одноразовый: он живёт, пока запущен Codespace, и меняется при пересоздании
контейнера. Для проверки работы достаточно открыть ссылку и войти `hr / 123`.

### Render — постоянная ссылка

В корне лежит `render.yaml`: веб-сервис на Docker плюс бесплатная база PostgreSQL.
Развёртывание: [render.com](https://render.com) под своим GitHub-аккаунтом →
**New → Blueprint** → выбрать репозиторий → **Apply**. Через несколько минут сервис
получит адрес вида `https://hr-mini-xxxx.onrender.com`.

Бесплатный тариф засыпает после 15 минут простоя: первый запрос после паузы
занимает около минуты. Схему и демонстрационные данные Flyway создаёт сам при
первом старте.

## Быстрый старт

Нужны JDK 17, Maven 3.9 и PostgreSQL 14+ (Maven можно не ставить — в проекте есть
wrapper `./mvnw`).

```bash
docker compose -f hr-mini/docker-compose.yml up -d   # поднять PostgreSQL
cd hr-mini
./mvnw clean package
java -jar target/hr-mini-0.0.1-SNAPSHOT.jar
```

Приложение: <http://localhost:8080/login>

Схема базы данных и демонстрационные данные создаются автоматически: при старте
Flyway применяет миграции `V1–V4`, Hibernate работает в режиме `validate`.

Если PostgreSQL недоступен, есть резервный профиль со встроенной H2:

```bash
java -jar target/hr-mini-0.0.1-SNAPSHOT.jar --spring.profiles.active=h2
```

## Запуск в Docker

Образ собирается из `hr-mini/Dockerfile` (Maven внутри, на выходе JRE 17). Приложение
и база поднимаются двумя контейнерами в одной сети:

```bash
docker build -t hr-mini hr-mini
docker network create hrnet
docker run -d --name hr-db --network hrnet \
  -e POSTGRES_DB=hrmini -e POSTGRES_USER=hrmini -e POSTGRES_PASSWORD=hrmini postgres:16-alpine
docker run -d --name hr-app --network hrnet -p 8080:8080 \
  -e POSTGRES_HOST=hr-db hr-mini
```

Через полминуты приложение доступно на <http://localhost:8080/login>: Flyway сам
создаёт схему и демонстрационные данные. Конфигурация подключения передаётся
переменными `POSTGRES_HOST`, `POSTGRES_PORT`, `POSTGRES_DB`, `POSTGRES_USER`,
`POSTGRES_PASSWORD` — их же использует Render (см. `render.yaml`).

Подробности — в [`hr-mini/README.md`](hr-mini/README.md).

## Учётные записи для проверки

| Логин | Пароль | Роль |
|---|---|---|
| `hr` | `123` | менеджер по кадрам |
| `admin` | `123` | администратор |

## Скриншоты

| Каталог сотрудников | Статистика |
|---|---|
| ![Список сотрудников](screenshots/02_employees_list.png) | ![Статистика](screenshots/09_statistics.png) |

| Управление пользователями | Сообщения валидации |
|---|---|
| ![Пользователи](screenshots/13_admin_users.png) | ![Валидация](screenshots/06_validation_errors.png) |

## Документация

Пояснительная записка, презентация и материалы к защите сдаются отдельно через
личный кабинет (обучение → мои работы → курсовая работа) и в репозитории не
публикуются. В репозитории — только исходный код и результаты его работы.
