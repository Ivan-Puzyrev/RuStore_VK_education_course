# Архитектура проекта

Документ описывает устройство приложения **RuStore VK education course**: слои, ответственность пакетов, путь данных до карточки приложения и механизм, которым Compose узнаёт об изменении состояния. Все пути указаны относительно `app/src/main/java/com/ivanpuzyrev/rustorevkeducationcourse/`.

## 1. Общая схема

Приложение одномодульное (`:app`) и построено по «луковичной» схеме: `presentation` зависит от `domain`, `data` реализует интерфейсы `domain`, а связывание выполняется через Hilt. `domain` не знает ни об Android, ни о `data`.

```
┌──────────────────────────── presentation ────────────────────────────┐
│ MainActivity → AppNavGraph → AppListScreen / AppDetailsScreen        │
│        ↑ state (StateFlow)          ↓ вызовы методов ViewModel        │
│ AppListViewModel / AppDetailsViewModel (UDF: State + Events)         │
└───────────────────────────────┬──────────────────────────────────────┘
                                │ AppRepository (интерфейс из domain)
┌───────────────────────────────▼──────────────────────────────────────┐
│ domain: App, AppDetails, AppRepository, Result, DataError            │
└───────────────────────────────▲──────────────────────────────────────┘
                                │ реализация
┌───────────────────────────────┴──────────────────────────────────────┐
│ data: AppRepositoryImpl, Mapper, api (Retrofit/DTO), db (Room),      │
│       utils/SafeCall                                                 │
└───────────────────────────────┬──────────────────────────────────────┘
                                │
                     Retrofit → HTTP  /  Room → SQLite
```

Точки входа:

- `StoreApp` — `@HiltAndroidApp`, корень графа зависимостей.
- `presentation/MainActivity` — `@AndroidEntryPoint`, `enableEdgeToEdge()`, `setContent { RuStoreVKEducationCourseTheme { AppNavGraph() } }`.
- `presentation/navigation/AppNavGraph` — type-safe маршруты (`@Serializable` destinations в `AppListDestination`), `SharedTransitionLayout` для анимаций иконки/заголовка между списком и карточкой.

## 2. Ответственность пакетов

### `presentation`

UI-слой: Activity, навигация, экраны, ViewModel, общие компоненты и тема.

- `MainActivity.kt`, `navigation/` — хост Compose и граф навигации.
- `applistscreen/` — экран списка: `AppListScreen`, `AppListViewModel`, `AppListState`, `AppListEvents`, `components/` (карточка списка, поиск).
- `appdetailsscreen/` — экран карточки: `AppDetailsScreen`, `AppDetailsViewModel`, `AppDetailsState`, `AppDetailsEvents`, `components/` (описание, скриншоты, прогресс установки, витрина, избранное).
- `systemdesign/` — переиспользуемые элементы для разных экранов (`AppListToolBar`, `AppListImage`, `ErrorMessage`).
- `utils/NetworkErrorToUIText.kt` — `DataError.toUIText()`, перевод доменных ошибок в строковые ресурсы.
- `ui/theme/` — `Color`, `Type`, `Theme` (Material 3).

Ключевые правила слоя:

- Каждый экран — UDF/MVI: состояние `sealed interface <Screen>State` (`Initial` / `Loading` / `Error` / `Content`), одноразовые события `<Screen>Events` через `Channel` + `receiveAsFlow()`.
- ViewModel не знает о Compose, хранит `private val _state = MutableStateFlow(...)` и отдаёт наружу `state = _state.asStateFlow()`.
- Строки берутся из ресурсов (`stringResource`), цвета и типографика — из `MaterialTheme`.

### `domain`

Модель предметной области и контракт доступа к данным. Чистый Kotlin без Android-зависимостей.

- `App.kt` — элемент списка (`id`, `title`, `iconUrl`, `category`, `description`, опциональные `appDetails`).
- `AppDetails.kt` — подробная карточка (`developer`, `ageRating`, `size`, `screenshotsUrls`, `description`, `isInWishlist`, `isInstalled`).
- `AppRepository.kt` — интерфейс: `downloadApps()`, `getApps(): Flow<List<App>>`, `getAppDetailsById(): Flow<AppDetails>`, `installApp(): Flow<Int>`, `deinstallApp()`, `getShowcaseApps()`, `toggleWishlistStatus()`.
- `Result.kt` — собственный `Result<D, E>` (`Success` / `Failure`), `Error` и `DataError` (`Network.*`, `DataBase`).

Благодаря этому слою ViewModel работает с доменными моделями и не знает ни о Retrofit, ни о Room, ни о DTO/Entity.

### `data`

Реализация `domain`-контракта и работа с внешними источниками.

- `AppRepositoryImpl.kt` (`@Singleton`, `@Inject constructor`) — объединяет сеть и БД:
  - `getApps()` / `getAppDetailsById()` отдают `Flow` прямо из Room, поэтому данные «живые»;
  - `downloadApps()` через `safeCall` грузит `/catalog`, затем в `coroutineScope` + `async` параллельно грузит детали каждого приложения и пишет в Room;
  - `installApp()` — имитация установки: `flow` последовательно эмитит прогресс и в конце переключает `isInstalled` в БД;
  - `toggleWishlistStatus()` / `deinstallApp()` — простые апдейты в DAO.
- `Mapper.kt` (`@Singleton`) — единственное место преобразований `DTO → Entity → Domain`.
- `api/` — `AppListApi` (Retrofit: `GET /catalog`, `GET /catalog/{id}`) и DTO (`AppInfoDTO`, `AppDetailsDTO`).
- `db/` — `AppDatabase` (Room, `@TypeConverters(StringListConverter)`), `AppDAO` (Flow-запросы и `UPDATE`-запросы), сущности `AppInfoEntity`, `AppDetailsEntity`, связка `AppEntity` (`@Embedded` + `@Relation`).
- `utils/SafeCall.kt` — `safeCall { }`: ловит `HttpException`/`IOException`, пробрасывает `CancellationException`, возвращает `Result<T, DataError.Network>`.

### `di`

Hilt-модули, связывающие абстракции с реализациями.

- `DataModule` (`@Module @InstallIn(SingletonComponent::class)`):
  - `@Binds fun bindAppRepository(impl: AppRepositoryImpl): AppRepository` — подставляет реализацию туда, где запрошен интерфейс;
  - `@Provides @Singleton provideAppListApi()` — собирает `OkHttpClient` с логирующим интерсептором и `Retrofit` с `GsonConverterFactory`;
  - `@Provides @Singleton provideAppDAO(@ApplicationContext context)` — создаёт `AppDatabase` и отдаёт DAO.
- ViewModel-и не объявляются в модулях: Hilt генерирует их сам по `@HiltViewModel` и `@Inject`/`@AssistedInject` конструкторам.

## 3. Как карточка приложения получает данные

Рассмотрим `AppDetailsScreen` и `AppDetailsViewModel`.

1. **Навигация.** В `AppNavGraph` нажатие на карточку списка вызывает `navController.navigate(AppListDestination.AppScreen(id))`. В `composable<AppListDestination.AppScreen>` из `backStackEntry.toRoute<...>().appId` извлекается идентификатор и передаётся в `AppDetailsScreen(appId = ...)`.
2. **Создание ViewModel.** Внутри `AppDetailsScreen`:
   ```kotlin
   val viewModel = hiltViewModel<AppDetailsViewModel, AppDetailsViewModel.Factory>(
       creationCallback = { factory -> factory.create(appId) }
   )
   ```
   `appId` — это `@Assisted`-параметр, поэтому создаётся отдельный экземпляр ViewModel на каждую карточку.
3. **Запрос данных.** В `init` вызывается `loadApp(appId)`. ViewModel:
   - получает витрину рекомендаций `appRepository.getShowcaseApps(appId)` (из Room, без сети: перемешивание + `take(12)`);
   - подписывается на `appRepository.getAppDetailsById(appId)`.
4. **Репозиторий → Room.** `AppRepositoryImpl.getAppDetailsById()` берёт `appDAO.getAppDetailsById(appId): Flow<AppDetailsEntity>` и маппит через `Mapper.appDetailsEntityToAppDetails(...)` в доменную `AppDetails`. Это холодный `Flow` поверх запроса Room, поэтому любое изменение строки в `app_details_entities` (избранное, установка) автоматически приходит новым значением.
5. **Состояние.** На каждый элемент потока ViewModel делает `_state.update { ... }`: первый эмит даёт `AppDetailsState.Content(appDetails, showCaseApps)`, последующие — `currentState.copy(appDetails = appDetails)`, чтобы не потерять UI-поля (`installationProgress`, полноэкранный режим скриншотов). Исключения (кроме `CancellationException`) превращаются в `AppDetailsState.Error(DataError.DataBase)`.
6. **Отрисовка.** `AppDetailsScreen` читает `state` и в `when (state)` показывает контент, `ErrorMessage` с кнопкой повтора (повторный `viewModel.loadApp(appId)`) или пустоту для `Initial`.
7. **Действия пользователя.** Клики не меняют данные напрямую: `onInstallClick()`, `toggleWishlistStatus()`, `openFullscreenScreenshotMode()`, `shareApp()` вызывают ViewModel. Установка/избранное уходят в `AppRepository` → `AppDAO` → Room, после чего шаг 4–5 повторяется и UI обновляется сам.

Откуда данные появились в БД изначально: `AppListViewModel.loadApps()` при пустом списке или незаполненных деталях вызывает `appRepository.downloadApps()`; тот через `safeCall` загружает `/catalog` и `/catalog/{id}` и складывает результат в Room через `Mapper`. Ошибка сети возвращается как `Result.Failure(DataError)` и показывается через `toUIText()`.

Схема последовательности для карточки:

```
AppDetailsScreen
   │ hiltViewModel(creationCallback = factory.create(appId))
   ▼
AppDetailsViewModel.loadApp(appId)
   │ getShowcaseApps(appId) ────────────────┐
   │ getAppDetailsById(appId)               │
   ▼                                        │
AppRepository (интерфейс, domain)           │
   ▼                                        │
AppRepositoryImpl                           │
   │ appDAO.getAppDetailsById(appId)        │
   ▼                                        │
Room (Flow<AppDetailsEntity>) ── UPDATE isInWishlist / isInstalled
   │ Mapper.appDetailsEntityToAppDetails
   ▼
Flow<AppDetails> → _state.update { AppDetailsState.Content(...) }
   ▼
AppDetailsScreen: state by viewModel.state.collectAsStateWithLifecycle()
```

## 4. Как Compose узнаёт об изменении состояния

Используются два независимых канала.

### Состояние: `StateFlow` → `collectAsStateWithLifecycle`

```kotlin
// AppDetailsViewModel
private val _state = MutableStateFlow<AppDetailsState>(AppDetailsState.Initial)
val state = _state.asStateFlow()
```

```kotlin
// AppDetailsScreen
val state by viewModel.state.collectAsStateWithLifecycle()
```

- `asStateFlow()` не даёт внешнему коду менять состояние, запись возможна только через `_state.update { }` внутри ViewModel.
- `collectAsStateWithLifecycle()` подписывается на поток и **останавливает сбор, когда экран уходит в STOPPED** (приложение в фоне, экран перекрыт), затем собирает снова при возврате. Каждое новое значение — это новый объект `AppDetailsState`, поэтому Compose перерисовывает только читающие его composable-функции.
- Так как состояние иммутабельно и приходит из `Flow` Room, вся цепочка «изменение в БД → репозиторий → ViewModel → Compose» работает без ручного обновления UI: достаточно `appDAO`-запроса с `UPDATE`.

### События: `Channel` → `receiveAsFlow()` → `LaunchedEffect`

Одноразовые действия (снекбар «установлено», шаринг через `Intent`) не должны повторяться при рекомпозиции или повороте экрана, поэтому они вынесены в отдельный канал:

```kotlin
// ViewModel
private val _events = Channel<AppDetailsEvents>()
val events = _events.receiveAsFlow()
...
if (progress == 100) _events.send(AppDetailsEvents.Installed(title))
```

```kotlin
// AppDetailsScreen
ObserveEvents(viewModel.events, snackbarHostState)

@Composable
private fun ObserveEvents(events: Flow<AppDetailsEvents>, snackbarHostState: SnackbarHostState) {
    LaunchedEffect(Unit) {
        events.collectLatest { event -> /* snackbar / startActivity(chooser) */ }
    }
}
```

`Channel` доставляет событие ровно одному подписчику, а `LaunchedEffect(Unit)` запускает сбор один раз на вход в композицию. Аналогично устроен `AppListScreen` (`ObserveEvents` + `AppListEvents.Sorted/AppsDownloaded`).

### Локальное UI-состояние

То, что не переживает пересоздание экрана, остаётся в Compose: `remember { SnackbarHostState() }`, `rememberScrollState()`, `rememberLazyListState()`, `rememberLazyGridState()`, `TopAppBarDefaults.*ScrollBehavior()`. Всё, что должно пережить пересоздание Activity, живёт в ViewModel.

## 5. Как ViewModel получает зависимости

### Простой случай: `@HiltViewModel` + `@Inject`

```kotlin
@HiltViewModel
class AppListViewModel @Inject constructor(
    val appRepository: AppRepository
) : ViewModel()
```

Compose создаёт её через `hiltViewModel<AppListViewModel>()`. Hilt видит `@HiltViewModel`, читает конструктор, ищет в графе биндинг для `AppRepository` — его предоставляет `DataModule.bindAppRepository` — и создаёт `AppRepositoryImpl`, которому, в свою очередь, нужны `AppListApi` и `AppDAO` (оба `@Provides` в том же модуле), а `Mapper` создаётся сам через `@Inject constructor`.

Цепочка разрешения зависимостей:

```
AppListViewModel
  └─ AppRepository ⇐ @Binds → AppRepositoryImpl
       ├─ AppListApi ⇐ @Provides (Retrofit + OkHttp + Gson)
       ├─ AppDAO ⇐ @Provides (Room AppDatabase)
       └─ Mapper (@Inject constructor, @Singleton)
```

### С параметром: `@AssistedInject` + `@AssistedFactory`

`AppDetailsViewModel` нужен `appId`, известный только во время навигации, поэтому используется assisted-инъекция:

```kotlin
@HiltViewModel(assistedFactory = AppDetailsViewModel.Factory::class)
class AppDetailsViewModel @AssistedInject constructor(
    @Assisted val appId: String,
    val appRepository: AppRepository
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(@Assisted appId: String): AppDetailsViewModel
    }
}
```

```kotlin
val viewModel = hiltViewModel<AppDetailsViewModel, AppDetailsViewModel.Factory>(
    creationCallback = { factory -> factory.create(appId) }
)
```

- `@Assisted`-параметр передаётся вручную через фабрику;
- остальные (`AppRepository`) Hilt подставляет из графа, как в обычном `@Inject`-конструкторе;
- `@HiltViewModel` привязывает фабрику к `ViewModelProvider.Factory`, поэтому `hiltViewModel` может создать ViewModel с нужным `appId`.

Тесты используют тот же контракт: в `app/src/test/` ViewModel создаётся напрямую `AppDetailsViewModel(appId = "...", appRepository = mock)`, что возможно благодаря инъекции через конструктор.

## 6. Сквозные соглашения

- **Ошибки.** Сеть оборачивается в `safeCall` → `Result<T, DataError.Network>`; UI переводит `DataError` в текст через `toUIText()`. `CancellationException` всегда пробрасывается.
- **Асинхронность.** Только `viewModelScope` и `suspend`/`Flow`; блокирующих вызовов в главном потоке нет. `installJob` отменяется при повторном нажатии и при выходе из ViewModel.
- **Идентификаторы.** Ключ приложения (`appId`) — общий для DTO, Entity, домена и навигации; `AppInfoEntity.appInfoId` связан с `AppDetailsEntity.appDetailsId` внешним ключом с `CASCADE`.
- **Строки и локали.** Только `res/values/strings.xml` (ru) и `res/values-en/strings.xml` (en), в Compose — `stringResource(...)`.
