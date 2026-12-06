# Мое Приложение (bolsyn) — Android

Учебное Android-приложение на **Kotlin + Jetpack Compose** с несколькими функциями в одном проекте: контакты, задачи, погода, таймер, виджет календаря.

## Возможности

- **Контакты (Person):** список, добавление, просмотр и редактирование. Имя, телефон, email, описание, фото. Хранятся в Room.
- **Задачи (Task):** название, описание, срок выполнения.
- **Погода:** прогноз через [WeatherAPI](https://www.weatherapi.com/) (Retrofit + Gson), кэш в Room.
- **Таймер:** фоновый `TimerService` с обновлением интерфейса через broadcast.
- **Батарея:** `BatteryStatusReceiver` отслеживает состояние заряда.
- **Виджет:** календарь событий на рабочем столе (`EventCalendarWidget`).
- **Языки:** русский, английский, казахский (`values`, `values-en`, `values-kk`) с переключением в настройках.
- **Анимации:** Lottie (`res/raw/*.json`).

## Технологии

Kotlin · Jetpack Compose · Material 3 · Navigation Compose · Room · Retrofit · Coil · Lottie · minSdk 24, targetSdk 36

## Структура

Весь код лежит в `app/src/main/java/com/example/myapplication3/`:

| Файлы | Что это |
|---|---|
| `MainActivity`, `NavGraph` | точка входа и навигация |
| `Person*`, `AddEditPersonScreen` | экраны и база контактов |
| `Task*` | задачи |
| `Weather*` | погода: API, DAO, репозиторий, ViewModel |
| `TimerService`, `TimerUpdateReceiver` | таймер |
| `AppDatabase`, `DatabaseHelper` | база данных |
| `LocaleHelper`, `SettingsActivity` | язык и настройки |

## Запуск

1. Открыть папку в **Android Studio**.
2. Дождаться Gradle Sync.
3. Запустить на эмуляторе или устройстве (Android 7.0+).
