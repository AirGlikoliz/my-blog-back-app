# Blog Backend Application

REST API для блога с постами и комментариями. Построен на Spring Framework, использует PostgreSQL для хранения данных и работает в сервлет-контейнере Tomcat.

## Технологии

- **Java 21** - основой язык программирования
- **Spring Framework 6.1** - контейнер, Dependency Injection, транзакции, MVC
- **Spring Data JDBC** - работа с базой данных
- **PostgreSQL** - основная база данных
- **H2 Database** - для интеграционных тестов
- **Lombok** - сокращение кода (геттеры, сеттеры, билдеры)
- **MapStruct** - маппинг между моделями и DTO
- **Jackson** - JSON сериализация/десериализация
- **JUnit 5 + Mockito** - юнит-тестирование
- **Gradle** - сборка проекта
- **Tomcat 10.1** - сервлет-контейнер


## Требования

- **Java 21** (JDK 21 или выше)
- **PostgreSQL** (15.x или выше)
- **Apache Tomcat** 10.1.x
- **Gradle** 8.x (или использовать обёртку ./gradlew)

## Сборка

```bash
./gradlew clean build
```

## Запуск тестов
```bash
./gradlew test
```


## Запуск в tomcat

```bash
cp build/libs/ROOT.war $CATALINA_HOME/webapps/

$CATALINA_HOME/bin/startup.sh
```
