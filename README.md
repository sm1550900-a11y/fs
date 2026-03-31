# Parking Management System (Kotlin + PostgreSQL)

Backend-прототип для управления парковочными местами: регистрация пользователей, просмотр парковок, создание и отмена бронирований.

## Что реализовано
- `POST /auth/register` — регистрация с валидацией email и сложности пароля.
- `POST /auth/login` — вход по email/паролю (bcrypt).
- `GET /parking-spots` — список парковок с фильтрами `maxPrice` и `status`.
- `POST /bookings` — создание бронирования с проверкой пересечений.
- `GET /bookings/my?userId=...` — список бронирований пользователя.
- `DELETE /bookings/{id}` — отмена бронирования.

## Архитектура
- `com.parking.auth` — auth-модуль (DTO + сервис).
- `com.parking.parking` — парковочные места (DTO + сервис).
- `com.parking.booking` — бронирования (DTO + сервис).
- `com.parking.db` — подключение к БД и описание таблиц (Exposed).
- `com.parking.common` — общие ошибки API.

## Технологии
- Kotlin + Ktor
- PostgreSQL + Exposed + HikariCP
- bcrypt для хранения паролей

## Переменные окружения
- `JDBC_URL` (пример: `jdbc:postgresql://localhost:5432/parking_db`)
- `DB_USER`
- `DB_PASSWORD`

## Быстрый старт
1. Поднять PostgreSQL.
2. Задать переменные окружения.
3. Запустить сервер (`gradle run` или `./gradlew run`, если wrapper добавлен).

## Примечание
При старте автоматически создаются таблицы:
- `users`
- `parking_spots`
- `bookings`
