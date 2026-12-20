# Сервис по ремонту техники — REST API

Java 17 приложение для учета клиентов, устройств и заказов ремонта. Вместо консольного меню HTTP API реализовано сервлетом и предназначено для запросов из Postman/curl (frontend не требуется). Слои Controller → Service → Repository и SQLite JDBC сохранены.

## Стек
- Java 17, Maven (packaging WAR)
- Servlet API 4.0 (javax.servlet, подходит Apache Tomcat 9)
- Gson для JSON
- SQLite JDBC

## Сборка
В корне репозитория выполни:
mvn clean package

Артефакт: target/repair-service.war.

## Развертывание на Tomcat 9 (Windows)
1. Установи JDK 17 и Apache Tomcat 9 (Tomcat 9 использует namespace javax.servlet; Tomcat 10+ использует jakarta.servlet и с этой версией приложения напрямую несовместим).
2. Собери WAR командой выше.
3. Скопируй target/repair-service.war в папку <TOMCAT>/webapps/.
4. Запусти <TOMCAT>/bin/startup.bat. Для диагностики запускай catalina.bat run и смотри консоль/логи.
5. API base URL: http://localhost:8080/repair-service/api.
6. При старте web application listener создаст таблицы SQLite автоматически.

### Расположение SQLite файла
По умолчанию URL SQLite относительный (jdbc:sqlite:repair-service.db), поэтому файл создается относительно рабочей директории процесса Tomcat. Чтобы задать однозначный путь, создай/отредактируй <TOMCAT>/bin/setenv.bat и добавь:

set "JAVA_OPTS=%JAVA_OPTS% -Drepair.db.url=jdbc:sqlite:C:/data/repair-service.db"

Создай папку C:\data заранее. Для другого пути используй абсолютный путь и корректный URL JDBC.

## API routes
Все запросы и ответы в JSON, кроме GET без тела. Идентификаторы — integer.

| HTTP | Route | Назначение |
|---|---|---|
| GET | /clients | Все клиенты |
| POST | /clients | Создать клиента: fullName, phone, email? |
| GET | /clients/{id} | Клиент по ID |
| PUT | /clients/{id} | Обновить: поля fullName, phone, email (все необязательные) |
| DELETE | /clients/{id} | Удалить клиента |
| GET | /clients/phone/{phone} | Найти по телефону |
| GET | /clients/search/{name} | Поиск по имени |
| GET | /devices | Все устройства |
| POST | /devices | Регистрация: clientId, deviceType, brand, model, serialNumber? |
| GET | /devices/{id} | Устройство по ID |
| DELETE | /devices/{id} | Удалить устройство |
| GET | /devices/client/{clientId} | Устройства клиента |
| GET | /devices/serial/{serialNumber} | Поиск по серийному номеру |
| GET | /orders | Все заказы |
| POST | /orders | Создать заказ: deviceId, problemDescription, technicianName? |
| GET | /orders/{id} | Заказ по ID |
| DELETE | /orders/{id} | Удалить заказ |
| GET | /orders/status/{status} | Фильтр по enum статусу (NEW, IN_PROGRESS, WAITING_PARTS, READY, COMPLETED, CANCELLED) |
| GET | /orders/device/{deviceId} | Заказы устройства |
| GET | /orders/details/{id} | Сводка заказа с данными устройства и клиента |
| PUT | /orders/{id}/status | Тело: {"status":"IN_PROGRESS"} |
| PUT | /orders/{id}/cost | Тело: {"cost":1250.0} |
| PUT | /orders/{id}/technician | Тело: {"technicianName":"Иван"} |

Коды ответа: 200 — успешно; 201 — ресурс создан; 400 — некорректные данные/enum; 404 — ресурс не найден; 405 — неподдерживаемый метод/route; 500 — ошибка сервера/БД. Ошибка возвращается JSON-объектом вида {"message":"..."}.

## Примеры curl
Создать клиента:
curl.exe -i -X POST http://localhost:8080/repair-service/api/clients -H "Content-Type: application/json" -d "{\"fullName\":\"Иван Иванов\",\"phone\":\"+358401234567\",\"email\":\"ivan@example.com\"}"

Получить список клиентов:
curl.exe http://localhost:8080/repair-service/api/clients

Создать устройство (укажи существующий clientId):
curl.exe -i -X POST http://localhost:8080/repair-service/api/devices -H "Content-Type: application/json" -d "{\"clientId\":1,\"deviceType\":\"Laptop\",\"brand\":\"Lenovo\",\"model\":\"ThinkPad\",\"serialNumber\":\"SN-001\"}"

Создать заказ (укажи существующий deviceId):
curl.exe -i -X POST http://localhost:8080/repair-service/api/orders -H "Content-Type: application/json" -d "{\"deviceId\":1,\"problemDescription\":\"Не включается\",\"technicianName\":\"Иван\"}"

Изменить статус:
curl.exe -i -X PUT http://localhost:8080/repair-service/api/orders/1/status -H "Content-Type: application/json" -d "{\"status\":\"IN_PROGRESS\"}"

## Заметки
- Бизнес-валидация выполняется сервисами; ограничения связей и уникальности — SQLite.
- Удаление родительских записей может быть запрещено внешними ключами, если существуют дочерние записи.
- Схема создается автоматически через Database.initialize() при старте web application.
