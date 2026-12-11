# Лабораторная работа №6. Работа с базами данных MySQL в Java (OpenServer)

Сложное задание. Связанные таблицы `students`, `courses` и `enrollments` (M:N), DAO-слой на JDBC (`PreparedStatement`, `JOIN`) и Swing-интерфейс для просмотра и редактирования записей студентов на курсы.

## Запуск

1. Запустите MySQL в OpenServer и выполните `schema.sql`.
2. Положите драйвер `mysql-connector-j.jar` в каталог `Lab07` и выполните:

```sh
javac -encoding UTF-8 UniversityApp.java
java -cp .;mysql-connector-j.jar UniversityApp
```

На Linux/macOS используйте `:` вместо `;` в параметре `-cp`.
