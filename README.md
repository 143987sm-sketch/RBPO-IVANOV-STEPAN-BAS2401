## Тема
Редакция новостного издания (вариант 27).

## Основные сущности
- `User` — пользователь
- `EditorialSection` — рубрика (уникальна по названию)
- `Article` — статья
- `EditorialReview` — редакторская проверка (уникальна для пары (article, reviewer))
- `EditionIssue` — выпуск издания

## Возможности сервиса
- `POST/GET/PUT/DELETE`
  - `/api/users`
  - `/api/editorial-sections`
  - `/api/articles`
  - `/api/editorial-reviews`
  - `/api/edition-issues`

### Бизнес-операции (Задание 3)
- `POST /api/articles/{id}/submit-for-review` — отправить статью на проверку.
- `POST /api/editorial-reviews/{id}/apply-decision` — применить решение проверки к статье.
- `POST /api/editorial-reviews/set` — установить проверку (create или update) для пары (article, reviewer).
- `POST /api/articles/{id}/publish` — публикация одобренной статьи (рубрика должна быть открыта).
- `POST /api/edition-issues/{id}/assign-article` — добавить статью в выпуск (тело: `{"articleId": 1}`).
- `POST /api/edition-issues/{id}/publish` — выпустить номер.

## Postman
Коллекция запросов:
- `postman/RBPOLAB.postman_collection.json`

## Пользователь БД (Задание 3 — разные привилегии)
- **postgres** — администратор: создаёт пользователя и выдаёт права 
- **news_service** — учётная запись приложения: без прав администратора.