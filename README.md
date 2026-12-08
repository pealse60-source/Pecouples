# Pecouples

Android-приложение для расписания и автобусов.

## Стек

- Kotlin
- Jetpack Compose
- Material 3
- Room (KSP)

## Сборка

```bash
./gradlew assembleDebug
```

Готовый APK: `app/build/outputs/apk/debug/app-debug.apk`.

APK также собирается автоматически в GitHub Actions (`.github/workflows/build.yml`).

## Этап 1

- Каркас Android-проекта и настройка Gradle
- Room: сущности `Subject` и `Bus`, DAO и `AppDatabase`
- Экран-заглушка «Pecouples»

## Этап 2

- Главный экран `MainScreen`: список пар на сегодня (`LazyColumn`)
- ViewModel получает данные из Room и фильтрует их по дню недели
- Чётность недели рассчитывается от даты начала семестра (меняется в настройках)
- Текущая пара подсвечивается синим акцентом
- Карточки пар: время, название, аудитория и преподаватель
- Тёмная тема в стиле Apple Notes
