# Learning Platform - Учебная платформа

Веб-приложение учебной платформы на базе Spring Boot с использованием Hibernate/JPA для работы с базой данных PostgreSQL.

## Описание проекта

Проект представляет собой полнофункциональную учебную платформу, которая обеспечивает:
- Управление курсами и учебными материалами
- Управление пользователями (студенты, преподаватели, администраторы)
- Запись студентов на курсы
- Выполнение домашних заданий
- Прохождение тестов и викторин
- Систему отзывов о курсах

## Технологический стек

- **Java 17+**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **Hibernate**
- **PostgreSQL**
- **Maven**
- **Lombok**
- **MapStruct** (для маппинга Entity ↔ DTO)

## Структура базы данных

Проект содержит 15 сущностей с различными типами связей:

### Основные сущности:

1. **User** - Пользователи системы (студенты, преподаватели, администраторы)
2. **Profile** - Профили пользователей (One-to-One с User)
3. **Category** - Категории курсов
4. **Course** - Учебные курсы
5. **Enrollment** - Записи студентов на курсы (Many-to-Many через промежуточную сущность)
6. **Module** - Модули курса
7. **Lesson** - Уроки модуля
8. **Assignment** - Задания к урокам
9. **Submission** - Решения заданий студентов
10. **Quiz** - Тесты/викторины
11. **Question** - Вопросы теста
12. **AnswerOption** - Варианты ответов
13. **QuizSubmission** - Результаты прохождения тестов
14. **CourseReview** - Отзывы о курсах
15. **Tag** - Теги для курсов (Many-to-Many)

### Типы связей:

- **One-to-One**: User ↔ Profile, Module ↔ Quiz
- **One-to-Many**: Course → Modules → Lessons → Assignments, Quiz → Questions → AnswerOptions
- **Many-to-Many**: Course ↔ Tags, Course ↔ Students (через Enrollment)

Все связи настроены с ленивой загрузкой (Lazy Loading) по умолчанию для коллекций.

## Требования

- Java 17 или выше
- Maven 3.6+
- PostgreSQL 12+
- (Опционально) IDE с поддержкой Lombok

## Установка и настройка

### 1. Клонирование репозитория

```bash
git clone <repository-url>
cd orm
```

### 2. Настройка базы данных PostgreSQL

Создайте базу данных PostgreSQL:

```sql
CREATE DATABASE learning_platform;
```

### 3. Настройка конфигурации

Проект поддерживает несколько профилей конфигурации:

- **dev** (по умолчанию) - для разработки
- **test** - для тестирования (использует H2)
- **prod** - для продакшена

Для разработки используйте профиль `dev`:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

Или установите переменную окружения:
```bash
export SPRING_PROFILES_ACTIVE=dev
```

Параметры подключения к БД настраиваются в `application-dev.properties` или через переменные окружения.

### 4. Сборка проекта

```bash
mvn clean install
```

### 5. Запуск приложения

#### Локальный запуск

```bash
mvn spring-boot:run
```

Приложение будет доступно по адресу: `http://localhost:8080`

**Примечание:** При первом запуске автоматически создаются демонстрационные данные (пользователи, курсы, модули, уроки, задания, тесты).

#### Запуск с Docker

1. **Создайте файл `.env`** на основе примера:
   ```bash
   cp .env.example .env
   ```
   
2. **Отредактируйте файл `.env`** и укажите ваши данные:
   - `POSTGRES_DB` - имя базы данных (например, `learning_platform`)
   - `POSTGRES_USER` - имя пользователя PostgreSQL (например, `postgres`)
   - `POSTGRES_PASSWORD` - пароль пользователя PostgreSQL
   - `POSTGRES_PORT` - порт для внешнего доступа к PostgreSQL (например, `15432`)
   - `APP_PORT` - порт, на котором будет доступно приложение (например, `8089`)
   - `SPRING_DATASOURCE_USERNAME` - логин для подключения приложения к БД (обычно такой же как `POSTGRES_USER`)
   - `SPRING_DATASOURCE_PASSWORD` - пароль для подключения приложения к БД (обычно такой же как `POSTGRES_PASSWORD`)

3. **Запуск всего стека** (приложение + PostgreSQL):
   ```bash
   docker-compose up -d
   ```

4. **Просмотр логов**:
   ```bash
   docker-compose logs -f app
   ```

5. **Остановка**:
   ```bash
   docker-compose down
   ```

Docker Compose автоматически:
- Создаёт и настраивает PostgreSQL
- Собирает и запускает приложение
- Настраивает сеть между контейнерами

**Настройки Docker:**
Все настройки Docker находятся в файле `.env`. Перед первым запуском **обязательно** отредактируйте файл `.env` и укажите:
- Имя базы данных (`POSTGRES_DB`)
- Пользователя и пароль PostgreSQL (`POSTGRES_USER`, `POSTGRES_PASSWORD`)
- Порт для доступа к PostgreSQL (`POSTGRES_PORT`)
- Порт приложения (`APP_PORT`)
- Данные для подключения приложения к БД (`SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`)

**Важно:** 
- URL подключения к базе данных автоматически формируется из переменных `POSTGRES_HOST` и `POSTGRES_DB` в `.env` файле
- Профиль Spring по умолчанию: `dev`
- После изменения настроек перезапустите контейнеры: `docker-compose down && docker-compose up -d`

## API Endpoints

> **💡 Совет:** Для удобного тестирования API используйте готовую [Postman коллекцию](Learning_Platform_API.postman_collection.json).

### Пользователи (Users)

- `POST /api/users` - Создать пользователя
- `GET /api/users` - Получить всех пользователей (опционально: `?role=STUDENT|TEACHER|ADMIN`)
- `GET /api/users/{id}` - Получить пользователя по ID
- `PUT /api/users/{id}` - Обновить пользователя
- `DELETE /api/users/{id}` - Удалить пользователя

### Курсы (Courses)

- `POST /api/courses` - Создать курс
- `GET /api/courses` - Получить все курсы (опционально: `?categoryId={id}` или `?teacherId={id}`)
- `GET /api/courses/{id}` - Получить курс по ID
  - `?withModules=true` - загрузить модули
  - `?fullStructure=true` - загрузить полную структуру (модули и уроки)
- `PUT /api/courses/{id}` - Обновить курс
- `DELETE /api/courses/{id}` - Удалить курс

### Записи на курсы (Enrollments)

- `POST /api/enrollments` - Записать студента на курс
- `GET /api/enrollments/student/{studentId}` - Получить записи студента
- `GET /api/enrollments/course/{courseId}` - Получить записи на курс
- `DELETE /api/enrollments?courseId={id}&studentId={id}` - Отписать студента
- `PUT /api/enrollments/{id}/status` - Обновить статус записи

### Модули (Modules)

- `POST /api/modules` - Создать модуль
- `GET /api/modules/{id}` - Получить модуль по ID
- `GET /api/modules/course/{courseId}` - Получить модули курса
- `PUT /api/modules/{id}` - Обновить модуль
- `DELETE /api/modules/{id}` - Удалить модуль

### Уроки (Lessons)

- `POST /api/lessons` - Создать урок
- `GET /api/lessons/{id}` - Получить урок по ID
- `GET /api/lessons/module/{moduleId}` - Получить уроки модуля
- `PUT /api/lessons/{id}` - Обновить урок
- `DELETE /api/lessons/{id}` - Удалить урок

### Задания (Assignments)

- `POST /api/assignments` - Создать задание
- `GET /api/assignments/{id}` - Получить задание по ID
  - `?withSubmissions=true` - загрузить решения
- `GET /api/assignments/lesson/{lessonId}` - Получить задания урока
- `POST /api/assignments/{id}/submit` - Отправить решение задания
- `GET /api/assignments/{id}/submissions` - Получить решения задания
- `PUT /api/assignments/submissions/{submissionId}/grade` - Оценить решение

### Тесты (Quizzes)

- `POST /api/quizzes` - Создать тест
- `POST /api/quizzes/{quizId}/questions` - Добавить вопрос
- `POST /api/quizzes/questions/{questionId}/options` - Добавить вариант ответа
- `GET /api/quizzes/{id}` - Получить тест с вопросами
- `GET /api/quizzes/{id}/questions` - Получить вопросы теста
- `GET /api/quizzes/questions/{questionId}/options` - Получить варианты ответа
- `POST /api/quizzes/{quizId}/take` - Пройти тест
- `GET /api/quizzes/{id}/submissions` - Получить результаты теста
- `GET /api/quizzes/students/{studentId}/submissions` - Получить результаты студента

### Категории (Categories)

- `POST /api/categories` - Создать категорию
- `GET /api/categories` - Получить все категории
- `GET /api/categories/{id}` - Получить категорию по ID
- `PUT /api/categories/{id}` - Обновить категорию
- `DELETE /api/categories/{id}` - Удалить категорию

### Отзывы (Reviews)

- `POST /api/reviews` - Создать отзыв
- `GET /api/reviews/course/{courseId}` - Получить отзывы курса
- `GET /api/reviews/student/{studentId}` - Получить отзывы студента
- `PUT /api/reviews/{id}` - Обновить отзыв
- `DELETE /api/reviews/{id}` - Удалить отзыв

## Примеры использования API

### Создание преподавателя и курса

```bash
# Создать преподавателя
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Иван Преподаватель",
    "email": "teacher@example.com",
    "role": "TEACHER"
  }'

# Создать категорию
curl -X POST http://localhost:8080/api/categories \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Программирование",
    "description": "Курсы по программированию"
  }'

# Создать курс
curl -X POST http://localhost:8080/api/courses \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Основы Java",
    "description": "Введение в программирование на Java",
    "categoryId": 1,
    "teacherId": 1
  }'
```

### Запись студента на курс

```bash
# Создать студента
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Петр Студент",
    "email": "student@example.com",
    "role": "STUDENT"
  }'

# Записать на курс
curl -X POST http://localhost:8080/api/enrollments \
  -H "Content-Type: application/json" \
  -d '{
    "courseId": 1,
    "studentId": 2
  }'
```

## Тестирование

### Запуск интеграционных тестов

```bash
mvn test
```

Тесты используют H2 in-memory базу данных и проверяют:
- CRUD операции для всех сущностей
- Каскадное сохранение и удаление
- Работу с ленивой загрузкой
- Бизнес-логику (запись на курс, отправка решений, прохождение тестов)

### Основные тестовые классы:

- `CourseIntegrationTest` - тесты для курсов и модулей
- `EnrollmentIntegrationTest` - тесты для записей на курсы
- `AssignmentIntegrationTest` - тесты для заданий и решений
- `QuizIntegrationTest` - тесты для тестов и викторин
- `LazyLoadingTest` - тесты ленивой загрузки

## Обработка ошибок

Приложение использует централизованную обработку ошибок через `@RestControllerAdvice`:

- **400 Bad Request** - для ошибок валидации и некорректных данных
- **404 Not Found** - для отсутствующих сущностей
- **500 Internal Server Error** - для неожиданных ошибок

Все ошибки возвращаются в формате:
```json
{
  "status": 400,
  "message": "Описание ошибки",
  "timestamp": "2024-01-01T12:00:00"
}
```

## Предзаполнение данными

При запуске приложения (кроме тестового профиля) автоматически создаются демонстрационные данные:

- 2 преподавателя
- 2 студента
- 2 категории курсов
- 3 курса с модулями и уроками
- Задания к урокам
- Тесты с вопросами и вариантами ответов
- Записи студентов на курсы

Это позволяет сразу начать тестирование API без ручного создания данных.

## CI/CD

Проект включает настройку CI/CD через GitHub Actions (`.github/workflows/ci.yml`):

- Автоматический запуск тестов при push и pull request
- Использование PostgreSQL в CI окружении
- Автоматическая сборка приложения

## Особенности реализации

### Ленивая загрузка (Lazy Loading)

Все связи One-to-Many и Many-to-Many настроены с ленивой загрузкой. Это означает, что:
- При загрузке курса его модули не загружаются автоматически
- При попытке доступа к ленивым коллекциям вне транзакции может возникнуть `LazyInitializationException`

Для решения этой проблемы используются:
- Методы репозиториев с `JOIN FETCH` (например, `findByIdWithModules`)
- Транзакционные методы сервисов (`@Transactional`)
- Параметр `open-in-view` (не рекомендуется для продакшена)

### Каскадные операции

Настроены каскадные операции для:
- Удаление курса → удаление модулей и уроков
- Удаление модуля → удаление уроков
- Удаление урока → удаление заданий
- Удаление задания → удаление решений

## Структура проекта

```
src/
├── main/
│   ├── java/com/education/platform/
│   │   ├── entity/          # JPA сущности
│   │   ├── repository/      # Spring Data JPA репозитории
│   │   ├── service/         # Сервисный слой
│   │   ├── controller/      # REST контроллеры
│   │   ├── exception/       # Обработка ошибок
│   │   ├── config/          # Конфигурация (DataInitializer)
│   │   └── LearningPlatformApplication.java
│   └── resources/
│       ├── application.properties
│       ├── application-dev.properties
│       ├── application-prod.properties
│       └── application-test.properties
└── test/
    ├── java/com/education/platform/
    │   └── integration/     # Интеграционные тесты
    └── resources/
        └── application-test.properties

Dockerfile              # Docker образ приложения
docker-compose.yml      # Docker Compose конфигурация
.github/workflows/      # CI/CD настройки
```

## Лицензия

Этот проект создан в учебных целях.

## Автор

Проект разработан в рамках изучения Spring Boot и Hibernate/JPA.

