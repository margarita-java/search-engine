# 🔍 Search Engine (Spring Boot)

Поисковый движок по сайтам — backend-приложение на Spring Boot, которое индексирует страницы сайтов и выполняет поиск по ним с использованием лемматизации и поискового индекса.

Проект реализован в рамках учебного задания и демонстрирует навыки работы с:

- Java
- Spring Boot
- JPA / Hibernate
- многопоточностью
- REST API
- алгоритмами поиска

---

## 🚀 Возможности

- Индексация одного или нескольких сайтов
- Асинхронный обход страниц сайта
- Лемматизация текстов страниц
- Построение поискового индекса
- Полнотекстовый поиск по запросу
- Ранжирование результатов по релевантности
- REST API для управления индексацией и поиском
- Сбор статистики по индексируемым сайтам

---

## 🛠️ Технологии

- Java 17
- Spring Boot
- Spring Data JPA
- Hibernate
- MySQL / PostgreSQL (через JPA)
- JSoup — загрузка и парсинг HTML
- Liquibase — миграции БД
- Lombok
- Maven

---

## 📂 Структура проекта

```text
searchengine
├── config        # конфигурация (async, crawler, sites)
├── controllers   # REST API
├── dto           # DTO для API
├── exceptions    # обработка ошибок
├── model         # JPA сущности
├── repository    # Spring Data репозитории
├── services      # бизнес-логика
├── siteparser    # обход сайта и сбор ссылок
└── resources
    ├── application.yaml
```
   


# ⚙️ Конфигурация
Перед запуском приложения укажите сайты для индексации в application.yaml:

```text
sites:
sites:
- url: http://www.playback.ru/
name: PlayBack
```

## ▶️ Запуск проекта

mvn clean install
mvn spring-boot:run
Приложение будет доступно по адресу:

http://localhost:8080

# 🔌 REST API
### ▶️ Запуск индексации
GET /api/startIndexing
```text
{
"result": true,
"error": null
}
```

Повторный запуск:

```text
{
"result": false,
"error": "Индексация уже запущена"
}
```

### ⏹️ Остановка индексации
GET /api/stopIndexing

```text
{
"result": true,
"error": null
}
```

### 📄 Индексация отдельной страницы
POST /api/indexPage?url=http://www.playback.ru/

```text
{
"result": true,
"error": null
}
```

### 📊 Статистика
GET /api/statistics

```text
{
"result": true,
"statistics": {
"total": {
"sites": 1,
"pages": 1,
"lemmas": 86,
"indexing": true
},
"detailed": [
{
"url": "http://www.playback.ru/",
"name": "PlayBack",
"status": "INDEXED",
"statusTime": 1765577910,
"error": null,
"pages": 1,
"lemmas": 86
}
]
}
}
```

### 🔎 Поиск
GET /api/search?query=подставка

```text
{
"result": true,
"count": 1,
"data": [
{
"site": "http://www.playback.ru/",
"siteName": "PlayBack",
"url": "",
"title": "Интернет магазин PlayBack",
"snippet": "Интернет магазин PlayBack ...",
"relevance": 1.0
}
],
"error": null
}
```

# 🧠 Принципы работы поискового движка
- Сайты задаются в конфигурационном файле
- Движок рекурсивно обходит страницы сайтов
- Страницы индексируются:
- - текст → леммы
- - леммы → страницы
- Поисковый запрос лемматизируется
- В индексе ищутся страницы, содержащие все леммы запроса
- Результаты сортируются по релевантности

# 👩‍💻 Автор
Маргарита Арюткина
Java Developer 
