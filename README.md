# Blog Backend Application

REST API для блога с постами и комментариями. Построен на Spring Boot 3.2, использует PostgreSQL для хранения данных, 
запускается во встроенном сервлет-контейнере.
## Технологии

- **Java 21** - основной язык программирования
- **Spring Boot 3.2** - автоконфигурация, встроенный сервер
- **Spring Data JDBC** - работа с базой данных
- **PostgreSQL** - основная база данных
- **H2 Database** - для интеграционных тестов
- **Lombok** - сокращение кода
- **MapStruct** - маппинг между моделями и DTO
- **JUnit 5 + Mockito** - тестирование
- **Gradle** - сборка проекта

## Требования

- Java 21 (JDK 21 или выше)
- PostgreSQL 15.x или выше
- Gradle 8.x

## Сборка
```bash
./gradlew clean build
```

## Запуск тестов
```bash
./gradlew test
```

## Запуск
```bash
java -jar build/libs/blog-backend-1.0.0.jar
```
