# Лабораторная работа №7. Создание веб-приложения (Sockets HTTP + аннотации)

Самописный HTTP-сервер на сокетах с собственными аннотациями `@Controller` и `@Route`, маршрутизацией через рефлексию (`Router`), поддержкой `GET` и `POST` и REST API `/tasks` в JSON.

## Запуск

В каталоге `Lab08` выполните команды (JDK 21 или новее):

```sh
javac -encoding UTF-8 AnnotationHttpServer.java
java AnnotationHttpServer
```

Проверка маршрутов:

```sh
curl http://localhost:8080/hello
curl http://localhost:8080/time
curl http://localhost:8080/tasks
curl -X POST -d "Сдать лабораторную" http://localhost:8080/tasks
```
