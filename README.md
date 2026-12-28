# Каршеринг — Android-приложение

Мобильное приложение для аренды автомобилей по часам. Работает автономно: все данные хранятся локально в базе SQLite. Учебный индивидуальный проект (блок 3 «Сфера услуг и Бронирование»).



## Возможности

**Клиент**
- регистрация и вход (пароли хранятся как SHA-256, сессия сохраняется в SharedPreferences);
- каталог из 30 автомобилей: поиск в реальном времени (SearchView) и фильтр по категории (Spinner);
- карточка автомобиля: характеристики, рейтинг, отзывы;
- бронирование: выбор даты (DatePickerDialog), времени (TimePickerDialog), длительности (SeekBar) и дополнительных услуг (CheckBox) с пересчётом стоимости в реальном времени;
- проверка занятости автомобиля на выбранный период;
- «Мои поездки»: вкладки «Активные» и «История» (ViewPager2 + TabLayout), отмена брони;
- профиль: редактирование данных, переключение светлой и тёмной темы, выход.

**Администратор** (пункт «Админ» в нижнем меню)
- автопарк: добавление, изменение, удаление автомобилей (с валидацией);
- брони: просмотр всех броней и смена статуса;
- справочник дополнительных услуг.

## Скриншоты

Положите скриншоты в `doc/screenshots/` и подключите их здесь:

| Вход | Каталог | Бронирование |
|---|---|---|
| ![auth](doc/screenshots/01_auth.png) | ![cars](doc/screenshots/02_cars.png) | ![booking](doc/screenshots/03_booking.png) |

| Мои поездки | Админ-панель | Тёмная тема |
|---|---|---|
| ![trips](doc/screenshots/04_trips.png) | ![admin](doc/screenshots/05_admin.png) | ![dark](doc/screenshots/06_dark.png) |

## Технологии

| Что | Как реализовано |
|---|---|
| Язык, SDK | Java 8, minSdk 24 (Android 7.0), targetSdk 34 |
| База данных | SQLite через `SQLiteOpenHelper`, 6 связанных таблиц с `FOREIGN KEY` |
| Доступ к данным | Паттерн Repository (`data/Repository.java`) |
| Фоновые потоки | Все операции CRUD выполняются в `ExecutorService`, результат возвращается в UI-поток через `Callback` |
| Интерфейс | `ConstraintLayout`, `RecyclerView` + собственные адаптеры и `ViewHolder`, `BottomNavigationView`, `ViewPager2` + `TabLayout`, Material 3 |
| Ориентации | Портретная и альбомная (`layout-land`, `values-land`), состояние сохраняется |
| Ресурсы | Все строки в `strings.xml`, цвета в `colors.xml`, размеры в `dimens.xml` |
| Темы | Светлая и тёмная (`values/themes.xml`, `values-night/themes.xml`), переключатель в профиле |

## Схема базы данных

```mermaid
erDiagram
    USERS ||--o{ BOOKINGS : "оформляет"
    CARS ||--o{ BOOKINGS : "бронируется"
    BOOKINGS ||--o{ BOOKING_SERVICES : "включает"
    SERVICES ||--o{ BOOKING_SERVICES : "выбирается"
    USERS ||--o{ REVIEWS : "пишет"
    CARS ||--o{ REVIEWS : "получает"

    USERS { int id PK
            text login UK
            text password_hash
            text full_name
            text phone
            text role }
    CARS { int id PK
           text brand
           text model
           int year
           text plate UK
           text category
           int price_per_hour
           int seats
           text fuel
           text description
           int available }
    SERVICES { int id PK
               text name UK
               int price }
    BOOKINGS { int id PK
               int user_id FK
               int car_id FK
               int start_ts
               int end_ts
               int hours
               int total
               text status
               int created_at }
    BOOKING_SERVICES { int booking_id FK
                       int service_id FK }
    REVIEWS { int id PK
              int user_id FK
              int car_id FK
              int rating
              text comment
              int created_at }
```

Подробное описание полей — в [doc/01_domain_analysis.md](doc/01_domain_analysis.md).

## Тестовые аккаунты

| Роль | Логин | Пароль |
|---|---|---|
| Клиент | `demo` | `demo123` |
| Администратор | `admin` | `admin123` |

## Запуск

1. Установите Android Studio (Hedgehog 2023.1.1 или новее, встроенный JDK 17).
2. `File → Open` и выберите папку проекта. Gradle 8.2 скачается автоматически при синхронизации.
3. Запустите эмулятор (Pixel, API 24 и выше) или подключите телефон и нажмите **Run ▶**.
4. Готовый APK: **Build → Build Bundle(s) / APK(s) → Build APK(s)**, файл `app/build/outputs/apk/debug/app-debug.apk`.

Если база данных меняется во время разработки, удалите приложение с эмулятора или очистите его данные (в проекте `DB_VERSION = 1`, миграция при повышении версии пересоздаёт таблицы).

## Структура проекта

```
app/src/main/
├── java/ru/kursu/carsharing/
│   ├── CarsharingApp.java        применяет сохранённую тему
│   ├── data/                     DatabaseHelper, Repository, SeedData, model/
│   ├── ui/                       Activity: Auth, Main, CarDetail, Booking, Admin, EditCar
│   │   ├── adapters/             адаптеры RecyclerView
│   │   └── fragments/            каталог, поездки, профиль, админ-вкладки
│   └── util/                     SessionManager, PriceCalculator, FormatUtil, HashUtil
└── res/
    ├── layout/, layout-land/     разметка (портрет и альбом)
    ├── values/, values-night/    строки, цвета, размеры, стили, темы
    └── drawable/, menu/
```

## Документация

- [Анализ предметной области](doc/01_domain_analysis.md)
- [Руководство пользователя](doc/02_user_guide.md)
- [Руководство системного администратора](doc/03_admin_guide.md)
- [План тестирования](doc/04_test_plan.md)
- [Ведение проекта на GitHub: этапы, коммиты, Kanban](doc/05_github_workflow.md)
- [Вопросы и ответы для защиты](doc/06_defense_qa.md)

## Расчёт стоимости

```
Итого = часы × тариф − скидка + дополнительные услуги
скидка = 10 % от стоимости аренды, если автомобиль берут от 8 часов
```
