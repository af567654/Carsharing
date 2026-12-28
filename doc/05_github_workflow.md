# Ведение проекта на GitHub

По методичке репозиторий должен быть публичным, с файлом `.gitignore` для Android, `README.md` со скриншотами, папкой `doc/`, Kanban-доской в GitHub Projects и историей коммитов по 6 этапам.

> Коммиты нужно делать по мере работы над проектом. Ниже порядок, в котором логично разложить готовый проект по этапам, чтобы история отражала реальную структуру разработки. Даты коммитов не подделывайте: на защите могут открыть историю и спросить, что делалось на каждом этапе.

## 1. Создание репозитория

1. На github.com: **New repository** → имя `carsharing-android` → **Public** → без README (он уже есть в проекте).
2. В папке проекта:

```bash
git init
git branch -M main
git remote add origin https://github.com/<ваш_логин>/carsharing-android.git
```

## 2. Коммиты по этапам

Перед каждым коммитом проверяйте `git status`, чтобы в репозиторий не попали `build/`, `.idea/`, `local.properties` (они закрыты `.gitignore`).

### Этап 1. Инициализация и проектирование
```bash
git add .gitignore README.md doc/01_domain_analysis.md settings.gradle build.gradle gradle.properties gradle app/build.gradle app/proguard-rules.pro
git commit -m "Этап 1: инициализация проекта, .gitignore, анализ предметной области и схема БД"
```

### Этап 2. Разработка UI
```bash
git add app/src/main/AndroidManifest.xml app/src/main/res
git commit -m "Этап 2: разметка экранов (ConstraintLayout), стили, светлая и тёмная темы, навигация"
```

### Этап 3. Интеграция базы данных
```bash
git add app/src/main/java/ru/kursu/carsharing/data
git commit -m "Этап 3: SQLiteOpenHelper, 6 связанных таблиц, модели и Repository (CRUD)"
```

### Этап 4. Бизнес-логика
```bash
git add app/src/main/java
git commit -m "Этап 4: адаптеры RecyclerView, экраны, расчёт стоимости, фоновые потоки, сессия в SharedPreferences"
```

### Этап 5. Тестирование
```bash
git add doc/04_test_plan.md doc/02_user_guide.md doc/03_admin_guide.md
git commit -m "Этап 5: тест-кейсы, руководства пользователя и администратора"
```
Если во время тестирования вы находите и исправляете ошибки, делайте отдельные коммиты вида `fix: не падает при пустом поле` — это лучше всего показывает реальную работу.

### Этап 6. Защита проекта
```bash
git add doc/05_github_workflow.md doc/06_defense_qa.md doc/screenshots README.md
git commit -m "Этап 6: скриншоты, финальная документация"
git push -u origin main
```

Рекомендуется делать больше мелких коммитов (по экранам, по таблицам), а не 6 больших: критерий «отлично» требует историю по всем этапам.

## 3. Kanban-доска (GitHub Projects)

1. В репозитории: **Projects → New project → Board**.
2. Колонки: **Backlog (План)**, **In Progress (В работе)**, **Review (На проверке)**, **Done (Готово)**.
3. Создайте карточки и распределите по колонкам в соответствии с тем, что уже сделано:

| Карточка | Колонка |
|---|---|
| Создать репозиторий и .gitignore | Done |
| Описать структуру таблиц SQLite и анализ предметной области | Done |
| Верстка экранов (ConstraintLayout) и стили | Done |
| Тёмная и светлая темы | Done |
| BottomNavigationView и фрагменты | Done |
| SQLiteOpenHelper и 6 таблиц с FOREIGN KEY | Done |
| Repository и CRUD в фоновом потоке | Done |
| Адаптеры RecyclerView | Done |
| Экран бронирования с расчётом стоимости | Done |
| Панель администратора | Done |
| Сессия в SharedPreferences | Done |
| Тест-кейсы TC-01…TC-23 (прогон на эмуляторе) | Review |
| Скриншоты в README | In Progress |
| Публикация app-debug.apk в Releases | In Progress |
| Подготовка презентации | In Progress |
| Идеи: карта, онлайн-оплата, Room, MVVM | Backlog |

Карточки сдвигайте между колонками по факту выполнения, а не все сразу перед защитой.

## 4. Скриншоты

Сделайте на эмуляторе (кнопка камеры на панели эмулятора) и положите в `doc/screenshots/` под именами из README: `01_auth.png`, `02_cars.png`, `03_booking.png`, `04_trips.png`, `05_admin.png`, `06_dark.png`.

## 5. Публикация APK в Releases

1. **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
2. Файл `app/build/outputs/apk/debug/app-debug.apk`.
3. В репозитории: **Releases → Create a new release** → тег `v1.0` → название «Каршеринг 1.0» → перетащите `app-debug.apk` в область вложений → **Publish release**.
