# AGENTS.md

Руководство для AI-агентов и разработчиков по работе с проектом **RuStore VK education course**.

## О проекте

Одномодульное Android-приложение (`:app`) — учебный магазин приложений с двумя экранами:

- **AppListScreen** — список приложений: загрузка из сети в Room, поиск, сортировка, избранное, сетка в landscape.
- **AppDetailsScreen** — карточка приложения: описание, скриншоты (включая полноэкранный просмотр), установка с прогрессом, шаринг, витрина рекомендаций.

**Стек:** Kotlin, Jetpack Compose + Material 3, Navigation Compose (type-safe маршруты), Retrofit + Gson, OkHttp, Room + KSP, Hilt, Coroutines/Flow, Coil, kotlinx.serialization.

**Параметры сборки:** `applicationId = com.ivanpuzyrev.rustorevkeducationcourse`, `minSdk = 26`, `compileSdk/targetSdk = 37`, AGP 9.4.1, Gradle 9.6.0, Kotlin 2.4.20. Debug-сборка имеет суффикс `.debug`, release — `.release`.

**Структура пакетов** (`app/src/main/java/com/ivanpuzyrev/rustorevkeducationcourse/`):

- `data/` — `api/` (Retrofit API и DTO), `db/` (Room entities, DAO, database), `utils/` (например, `safeCall`), `Mapper.kt`, `AppRepositoryImpl.kt`.
- `domain/` — доменные модели (`App`, `AppDetails`), интерфейс `AppRepository`, `Result`/`DataError`. Не должен зависеть от Android и `data`.
- `presentation/` — `MainActivity`, `navigation/`, `applistscreen/`, `appdetailsscreen/`, `systemdesign/` (общие UI-компоненты), `utils/`, `ui/theme/`.
- `di/` — Hilt-модули (`DataModule.kt`).
- `app/src/test/` — JVM-юнит-тесты (JUnit 4, Mockito/Mockito-Kotlin, `kotlinx-coroutines-test`). Инструментальных тестов пока нет.

## Стиль кода

### Общие правила Kotlin

- Официальный стиль Kotlin (`kotlin.code.style=official`), отступ 4 пробела, явные импорты без wildcard.
- Имена: классы/интерфейсы — `PascalCase`, функции и свойства — `camelCase`, константы — `UPPER_SNAKE_CASE`. Суффиксы слоёв сохранять как в проекте: `*DTO`, `*Entity`, `*ViewModel`, `*Screen`, `*State`, `*Events`.
- Не переформатировать и не менять несвязанные файлы; изменения должны быть минимальными и в стиле окружающего кода.
- Новые зависимости добавлять только через version catalog `gradle/libs.versions.toml` (без хардкода версий в `build.gradle.kts`).
- Пользовательские строки — только через ресурсы: `res/values/strings.xml` (русский по умолчанию) и `res/values-en/strings.xml` (английский). Новый ключ добавлять в оба файла; в Compose использовать `stringResource(...)`.

### Архитектура и ViewModel

- Слои: `presentation` зависит от `domain`, `data` реализует `domain`; связывание через Hilt (`@Module`, `@Binds`, `@Provides`, `@InstallIn(SingletonComponent::class)`).
- Использовать паттерн UDF/MVI как в существующих экранах:
  - состояние экрана — `sealed interface <Screen>State` (`Initial`, `Loading`, `Error`, `Content`);
  - одноразовые события — `sealed interface <Screen>Events`, доставляются через `Channel` + `receiveAsFlow()`;
  - ViewModel хранит приватные `_state`/`_events`, наружу отдаёт `state = _state.asStateFlow()` и `events = _events.receiveAsFlow()`.
- В Compose состояние собирать через `collectAsStateWithLifecycle()`, события обрабатывать в `LaunchedEffect` (как в `ObserveEvents`).
- ViewModel создавать через `@HiltViewModel` + `@Inject constructor(...)`; для параметризованных (например, `appId`) — `@AssistedInject` + `@AssistedFactory` и `hiltViewModel<VM, VM.Factory>(creationCallback = ...)`.
- Асинхронность — корутины и `viewModelScope`. В `catch` всегда пробрасывать `CancellationException`. Не выполнять блокирующие операции в главном потоке.
- Ошибки сети оборачивать через `safeCall` в `Result<T, DataError>`; в UI переводить через `DataError.toUIText()`.
- Преобразования DTO/Entity/Domain держать в `Mapper`.

### Compose

- Экраны называть `<Feature>Screen`, переиспользуемые элементы выносить в `<screen>/components/`, общие для разных экранов — в `presentation/systemdesign/`.
- У composable-функций параметр `modifier: Modifier = Modifier` должен быть первым необязательным параметром; состояние и колбэки передавать сверху вниз.
- Цвета, типографику и отступы брать из `MaterialTheme` и темы (`presentation/ui/theme/`), не хардкодить цвета без необходимости.
- Поддерживать edge-to-edge (`enableEdgeToEdge()` в `MainActivity`) и адаптивность: в проекте уже есть portrait/landscape-варианты для списка и карточки — проверять оба режима.
- Все кликабельные иконки должны иметь осмысленный `contentDescription` из ресурсов.

### Тесты

- Тесты размещать в `app/src/test/java/com/ivanpuzyrev/rustorevkeducationcourse/`.
- Именование тестов в стиле проекта: `` `after mapping ... EXPECT ...` `` или `` `action EXPECT result` ``.
- Для корутин использовать `runTest`, для моков — Mockito/Mockito-Kotlin; проверять и успешные, и ошибочные сценарии.

## Правила коммитов

- Сообщения коммитов — на английском, краткие (как в истории репозитория: `Scrolling to the first element after sorting`, `Snackbar visual improvements`, `FailureState fixed`). Строгий Conventional Commits не требуется.
- Один коммит — одно логическое изменение; не смешивать рефакторинг с изменением поведения.
- Не коммитить сгенерированные и локальные файлы: `local.properties`, `.idea/`, `.gradle/`, `build/`, `captures/`, `app/schemas/...` (уже в `.gitignore`). Перед коммитом проверять `git status --short` и `git diff --cached --stat`.
- Не создавать коммиты и не делать `push` без явной просьбы пользователя. Основная ветка — `master`; изменения вести в отдельных ветках.

## Порядок проверки изменений

1. **До правок:** изучить затронутые файлы и `git status --short`, убедиться, что не перезаписываются чужие незакоммиченные изменения.
2. **После правок кода:**
   - собрать debug-сборку и убедиться в отсутствии ошибок компиляции/KSP/Hilt;
   - запустить юнит-тесты; при изменении логики/мапперов добавить или обновить тесты.
3. **При изменении UI или поведения:** собрать APK, установить на эмулятор, открыть оба экрана и проверить затронутый сценарий (загрузка, контент, пустой результат, ошибка/повтор, поиск/сортировка/избранное, установка/удаление, полноэкранные скриншоты) в portrait и landscape. Убедиться, что в logcat нет крашей.
4. **При изменении строк:** проверить обе локали (`ru` и `en`).
5. **Перед завершением:** просмотреть `git diff`, `git status --short`, убедиться, что нет лишних файлов, и сообщить, какие команды проверки были выполнены и с каким результатом.

## Команды

Для Windows PowerShell используется `.\gradlew.bat`; на macOS/Linux — `./gradlew`.

### Сборка

```powershell
# Debug APK -> app\build\outputs\apk\debug\app-debug.apk
.\gradlew.bat :app:assembleDebug

# Быстрая проверка компиляции Kotlin без упаковки APK
.\gradlew.bat :app:compileDebugKotlin
```

### Модульные тесты

```powershell
# Все юнит-тесты debug-варианта
.\gradlew.bat :app:testDebugUnitTest

# Один тестовый класс
.\gradlew.bat :app:testDebugUnitTest --tests "com.ivanpuzyrev.rustorevkeducationcourse.MapperTest"

# Один тест
.\gradlew.bat :app:testDebugUnitTest --tests "com.ivanpuzyrev.rustorevkeducationcourse.MapperTest.after mapping AppInfoDTO to AppInfo EXPECT the same id"
```

HTML-отчёт после запуска: `app/build/reports/tests/testDebugUnitTest/index.html`.

### Проверка экрана на эмуляторе

В окружении доступен AVD `Pixel_9_Pro`, SDK обычно лежит в `%LOCALAPPDATA%\Android\Sdk` (путь также указан в `local.properties`). Если `adb` и `emulator` не в `PATH`, вызывайте их по полному пути или добавьте `platform-tools` и `emulator` в `PATH`.

```powershell
# 1. Запустить эмулятор (в отдельном окне/терминале)
& "$env:LOCALAPPDATA\Android\Sdk\emulator\emulator.exe" -avd Pixel_9_Pro

# 2. Дождаться загрузки устройства
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb wait-for-device
& $adb devices

# 3. Собрать, установить и запустить debug-сборку
.\gradlew.bat :app:installDebug
& $adb shell am start -n com.ivanpuzyrev.rustorevkeducationcourse.debug/com.ivanpuzyrev.rustorevkeducationcourse.presentation.MainActivity
```

Проверка экрана и диагностика:

```powershell
# Снимок экрана (каталог captures/ в .gitignore)
New-Item -ItemType Directory -Force captures | Out-Null
& $adb shell screencap -p /sdcard/screen.png
& $adb pull /sdcard/screen.png captures\screen.png

# Иерархия UI-элементов для поиска текста/координат
& $adb shell uiautomator dump /sdcard/window_dump.xml
& $adb pull /sdcard/window_dump.xml captures\window_dump.xml

# Проверить ошибки в logcat
& $adb logcat -d -t 200 "*:E"

# Переключение ориентации для проверки landscape/portrait
& $adb shell settings put system accelerometer_rotation 0
& $adb shell settings put system user_rotation 1   # landscape; 0 — portrait
```

Если установлен `android` CLI, для осмотра UI также можно использовать `android layout` и `android screen capture -o captures/screen.png`.

**Что учитывать при проверке:** при первом запуске приложение скачивает список и детали с `http://185.103.109.134/` в Room, поэтому эмулятору нужен интернет; возможны состояния загрузки, ошибки с кнопкой повтора и снекбары. Debug-пакет имеет суффикс `.debug`, не путайте его с release-пакетом.
