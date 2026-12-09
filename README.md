# AutoCare Hub — сервис заказа автоуслуг и расходников

Учебный стартап-проект в рамках **Java Startup Lab (OOP × Java × SQL)**.

## Идея продукта
Веб-сервис для автовладельцев: хранение автомобилей в личном гараже, выбор услуг СТО и выездной помощи с прозрачными ценами, расчёт скидок и хранение истории обслуживания.

## Участник и распределение задач
Проект выполняется индивидуально — закрыты все 5 направлений:
- **Product Owner**: концепция, пользовательские сценарии, план спринтов.
- **Backend Dev**: Spring Boot 4, Spring Security, BCrypt, валидация, `@ControllerAdvice`.
- **Database Eng**: PostgreSQL (Neon), ER-схема (`users` 1 → N `vehicles`), Spring Data JPA.
- **Frontend Dev**: Thymeleaf, HTML5, CSS3.
- **QA / Integration**: тестирование успешных и ошибочных сценариев, Git, переносимая сборка `.jar`.

## Архитектура и ООП
- Слои: `controller → service → repository → PostgreSQL`.
- **Инкапсуляция**: `private`-поля в `User`, `Vehicle`, `RegisterRequest`, `VehicleRequest`.
- **Интерфейсы и DI через конструктор**: `UserService` / `UserServiceImpl`, `VehicleService` / `VehicleServiceImpl`.
- **Коллекции**: `List<Vehicle>`, `Set<String>` (список слабых паролей).
- **Исключения**: `UserAlreadyExistsException`, `InvalidRegistrationException`, `ResourceNotFoundException` + глобальный обработчик `@ControllerAdvice`.

## Схема БД (Спринт 01)
- `users` (`id` PK, `full_name`, `email` UNIQUE, `password_hash` BCrypt, `role`, `demo_balance`, `created_at`)
- `vehicles` (`id` PK, `user_id` FK → `users.id`, `brand`, `model`, `manufacture_year`, `plate_number`)

## Запуск проекта
1. Установите переменную окружения `DB_PASSWORD` (пароль от БД PostgreSQL).
2. Запустите через Maven Wrapper:
```bash
./mvnw spring-boot:run
```
или из собранного JAR:
```bash
java -jar autocare-hub-0.0.1-SNAPSHOT.jar
```
3. Откройте в браузере: `http://localhost:8080`