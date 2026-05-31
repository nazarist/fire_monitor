# Система моніторингу пожеж в Україні

Веб-застосунок для відстеження теплових аномалій та пожеж на території України на основі супутникових даних NASA FIRMS та EFFIS. Призначений для інформування населення і підтримки рятувальних служб.

## Функціональність

- Інтерактивна карта пожеж з фільтрацією за датою, інструментом та достовірністю
- Автоматична синхронізація даних з NASA FIRMS кожні 4 години (MODIS + VIIRS)
- Статистика та аналітика по регіонах, датах, датчиках
- Стрічка новин про пожежі з RSS-джерел
- Управління користувачами та ролями (адмін-панель)
- Журнал аудиту дій адміністраторів

## Технічний стек

| Шар | Технологія |
|---|---|
| Backend | Java 17, Spring Boot 3.2 |
| Security | Spring Security 6, BCrypt |
| ORM | Spring Data JPA, Hibernate |
| База даних | PostgreSQL 14+ |
| Frontend | Thymeleaf, HTML5, CSS3, JavaScript |
| Карта | Leaflet.js |
| Зовнішні API | NASA FIRMS, EFFIS (Copernicus) |
| CSV-парсинг | OpenCSV |
| RSS | Rome |

## Вимоги

- Java 17+
- Maven 3.8+
- PostgreSQL 14+
- NASA FIRMS API Key — отримати безкоштовно на [firms.modaps.eosdis.nasa.gov](https://firms.modaps.eosdis.nasa.gov/api/area/)

## Запуск

### 1. Створити базу даних

```bash
psql -U postgres -c "CREATE DATABASE fire_monitoring;"
```

Або ініціалізувати зі скриптом (таблиці, індекси, початкові ролі):

```bash
psql -U postgres -d fire_monitoring -f database/init.sql
```

### 2. Налаштувати змінні середовища

```bash
cp .env.example .env
```

Відредагувати `.env`:

```env
NASA_FIRMS_API_KEY=ваш_ключ_тут

DB_HOST=localhost
DB_PORT=5432
DB_NAME=fire_monitoring
DB_USERNAME=postgres
DB_PASSWORD=ваш_пароль

REMEMBER_ME_KEY=довгий-випадковий-рядок-мінімум-32-символи

ADMIN_INITIAL_PASSWORD=пароль_адміністратора
```

### 3. Зібрати та запустити

```bash
mvn clean package -DskipTests
java -jar target/fire-monitoring-1.0.0.jar
```

Або через Maven:

```bash
mvn spring-boot:run
```

Застосунок доступний за адресою: **http://localhost:8080**

При першому запуску автоматично створюється обліковий запис `admin` з паролем із `.env`.

## Ролі користувачів

| Роль | Доступ |
|---|---|
| Гість | Головна сторінка, статистика, відео, новини |
| Користувач (`ROLE_USER`) | + Деталі пожеж, карта, особистий кабінет |
| Адміністратор (`ROLE_ADMIN`) | + Управління користувачами, ручна синхронізація, аналітика, аудит |

## Структура проекту

```
├── database/
│   ├── init.sql                  — DDL: таблиці, індекси, початкові дані
│   └── seed_recent_fires.sql     — тестові дані про пожежі
├── src/main/java/ua/edu/fires/
│   ├── config/                   — Security, Web, DataInitializer
│   ├── controller/               — MVC та REST контролери
│   ├── dto/                      — DTO для форм і відповідей API
│   ├── entity/                   — JPA-сутності
│   ├── repository/               — Spring Data JPA репозиторії
│   ├── scheduler/                — Планувальник синхронізації (кожні 4 год)
│   └── service/                  — Бізнес-логіка
└── src/main/resources/
    ├── templates/
    │   ├── admin/                — Адмін-панель
    │   ├── auth/                 — Вхід та реєстрація
    │   ├── fragments/            — Спільні layout, navbar, footer
    │   ├── public/               — Публічні сторінки
    │   └── user/                 — Кабінет користувача
    ├── static/
    │   ├── css/style.css
    │   └── js/main.js
    └── application.properties
```

## Джерела даних

**NASA FIRMS** — Fire Information for Resource Management System  
Дані оновлюються кожні 4 години. Використовуються три набори:
- `MODIS_NRT` — Terra/Aqua, роздільна здатність 1 км
- `VIIRS_SNPP_NRT` — Suomi NPP, роздільна здатність 375 м
- `VIIRS_NOAA20_NRT` — NOAA-20, роздільна здатність 375 м

**EFFIS** — European Forest Fire Information System (Copernicus)  
Дані про пожежі в Європі через ArcGIS FeatureServer.

## Продакшн-розгортання

Для запуску в продакшн-режимі додати до `.env`:

```env
SPRING_PROFILES_ACTIVE=prod
```

Профіль `prod` вмикає кешування Thymeleaf та встановлює `ddl-auto=validate`.
