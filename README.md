# Pecouples

Android-приложение для расписания и автобусов.

## Стек

- Kotlin
- Jetpack Compose
- Material 3
- Room (KSP)
- Jetpack Glance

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

## Этап 3

- Навигация между главным экраном и настройками (`Navigation Compose`)
- `SettingsScreen` с иконкой шестерёнки на главном экране
- DataStore Preferences: дата начала семестра и время пешком до остановки
- Выбор даты начала семестра через Material 3 `DatePicker`
- Управление автобусами: добавление через `TimePicker` и удаление, хранение в Room
- Единый тёмный дизайн со списком автобусов

## Этап 4

- Виджет рабочего стола на `Jetpack Glance` (`PecouplesWidget`)
- `GlanceAppWidgetReceiver` и конфигурация `pecouples_widget_info.xml`
- Тёмный дизайн в стиле Apple Notes со скруглёнными углами
- Заголовок «Pecouples», тестовое расписание на сегодня и следующий автобус
- Нажатие на виджет открывает приложение
