# Feature Spec: HU-1 · Crear el proyecto con el General Framework IA

- **Status**: `IMPLEMENTED` (aprobado por Toms el 2026-12-05)
- **Slug**: `HU-1-bootstrap`
- **Historia**: HU-1 (épica EP-1, iniciativa INI-1) — `docs/historias/INI-1.md`
- **Target Modules**: `build-logic`, `:core:domain`, `:core:data`, `:core:ui`, `:app`
- **Rama**: `feat/HU-1-bootstrap`
- **Last Updated**: `2026-12-05`

---

## 1. Problem Statement & Goals

El repositorio solo contiene documentación. Hay que crear el proyecto Android MisDocsSeguros con el bootstrap del General Framework IA (Prompt 1 de `README.md` del framework) para que todas las historias se construyan sobre la misma base, respetando las decisiones del sprint 0 que afectan al propio bootstrap (ADR-0001, ADR-0002).

### Acceptance Criteria (copiados de HU-1)
- [ ] Dado un proyecto Android vacío en GitHub\MisDocsSeguros, cuando se ejecuta el prompt de bootstrap del framework, entonces existen los módulos del núcleo y :app y el proyecto compila.
- [ ] Dado el proyecto creado, cuando se ejecutan las pruebas unitarias, entonces todas pasan.
- [ ] Dado el repositorio, cuando se revisa .gitignore, entonces no se versionan secretos, keystores ni local.properties.
- [ ] Dado el proyecto creado, cuando lo abro con Android Studio, entonces sincroniza sin errores ni pasos extra y puedo ejecutar y depurar la configuración «app» en un emulador o dispositivo.
- [ ] Dado el proyecto creado, cuando se revisa, entonces el applicationId y el namespace son com.applications.toms.misdocsseguros.
- [ ] Dado que el bootstrap propone versiones de librerías (zona YELLOW), cuando aún no hay aprobación, entonces no se modifica ningún archivo de Gradle.

Criterios 4 y 5 añadidos a HU-1 el 2026-12-05 a petición de Toms, con el spec ya aprobado.

Verificación:
- `./gradlew testDebugUnitTest assembleDebug` en verde.
- `git check-ignore` confirma que `local.properties`, `*.jks`, `*.keystore`, `.env*` y `keystore.properties` quedan ignorados.
- Android Studio: el agente simula la sincronización ejecutando Gradle con el JDK que trae Android Studio (`jbr`) y sin `local.properties`, que Android Studio crea solo al abrir el proyecto. Si hay un emulador o dispositivo conectado, instala la app con `installDebug` y la abre. Abrir, sincronizar y depurar en Android Studio lo confirma Toms al revisar el pull request.
- `:app` declara `namespace` y `applicationId` = `com.applications.toms.misdocsseguros`. Los módulos del núcleo usan subpaquetes (`com.applications.toms.misdocsseguros.core.domain`, `.core.data`, `.core.ui`), porque Android exige un namespace distinto por módulo.
- El historial de la rama muestra que el primer commit con archivos de Gradle es posterior a la aprobación de versiones.

### Explicit Non-Goals (YAGNI)
- **Capa de red y sincronización** (ADR-0002): no se crean Retrofit, OkHttp, Kotlinx Serialization para red, `safeApiCall`, `SyncStatus`, `SyncOutboxEntity`, WorkManager ni `enqueueUniqueSync`. El convention plugin `convention.android.feature.data` se crea sin esos bundles. Tampoco se declara el permiso `INTERNET`.
- **`:core:security`, `allowBackup=false`, reglas de extracción, `FLAG_SECURE`**: van en HU-8 (ajustes de arquitectura) e INI-2.
- **Base de datos Room / SQLCipher**: no hay `@Database` en HU-1 (llega con INI-2/INI-3). Solo se deja listo el convention plugin `convention.android.room`.
- **Pantalla de inicio real** (HU-2), **tema del sistema de diseño aprobado** (HU-5), **traducciones completas** (HU-6), **CI** (HU-3): fuera. `:core:ui` contiene el paquete `designsystem` con un `AppTheme` mínimo de Material 3 que HU-5 sustituirá por los tokens de `docs/design/design-system.md`.
- **`docs/adr/0001-initial-architecture.md`** del Prompt 1: no se crea, ya existe ADR-0001.

---

## 2. YELLOW-Zone Approvals Required

- [ ] **Dependencias en `gradle/libs.versions.toml`**: tabla de versiones del apartado 6. Se presentará la tabla definitiva verificada **antes** de escribir cualquier archivo de Gradle (criterio 4).
- [ ] **Consulta de red** para verificar las versiones estables actuales en fuentes oficiales (Google Maven, Gradle, Kotlin, Koin).
- [ ] **Nuevos módulos y `build-logic`**: `build-logic/convention` con los 7 convention plugins de `build-logic/AGENTS.md` (sin red/WorkManager); módulos `:core:domain`, `:core:data`, `:core:ui`, `:app`; `settings.gradle.kts` y `build.gradle.kts` raíz; Gradle Wrapper.
- [ ] Room database schema changes / migrations: `None`
- [ ] **`AndroidManifest.xml`** de `:app`: `Application` + `MainActivity` (launcher, `exported=true`), **sin permisos**.

---

## 3. `:domain` Contracts (Pure Kotlin, `:core:domain`)

### Domain Models & Value Objects
```kotlin
interface Error

sealed interface Result<out D, out E : Error> {
    data class Success<out D>(val data: D) : Result<D, Nothing>
    data class Failure<out E : Error>(val error: E) : Result<Nothing, E>
}
typealias EmptyResult<E> = Result<Unit, E>
// Helpers inline: map, mapError, onSuccess, onFailure, asEmptyResult

interface AppDispatchers { val io: CoroutineDispatcher; val default: CoroutineDispatcher; val main: CoroutineDispatcher }
```

### Domain & Validation Errors
```kotlin
sealed interface DataError : Error {
    enum class Local : DataError { DISK_FULL, CORRUPTED, NOT_FOUND, PERMISSION_DENIED, UNKNOWN }
}
```
Desviación del Prompt 1: **se omite `DataError.Network`** (ADR-0002, YAGNI). INI-8 la añadirá con su ADR.

### Repository Interface
- Ninguno en HU-1 (no hay feature).

### Mandatory `UseCase`s
- Ninguno en HU-1 (no hay interacción `:presentation` → `:domain` todavía).

---

## 4. `:data` Local-First Storage & Sync Strategy (`:core:data`)

### Storage Engine Selection
- **Room**: sin base de datos en HU-1.
- **DataStore**: helper de creación de `DataStore<Preferences>` (`preferencesDataStore`) expuesto en `coreDataModule`; sin claves todavía.
- **File Storage**: helper `FileStorage` sobre `filesDir` con rutas relativas y operaciones en `dispatchers.io`.
- **Errores**: `safeLocalCall` (relanza `CancellationException`, mapea `IOException`/`SQLiteException`/`Throwable` a `DataError.Local`) y `ErrorReporter` (interfaz + implementación que solo registra en `Log` sin PII; sin SDK de terceros, HU-4).
- **Koin**: `coreDataModule` con `AppDispatchers`, `ErrorReporter`, DataStore y `FileStorage`.

### Remote API Contract / Outbox & Conflictos
- No aplica (ADR-0002).

---

## 5. `:presentation` MVI-Lite & UI Contract (`:core:ui` + `:app`)

### `:core:ui`
- Paquete `<base>.core.ui.designsystem` con `color`, `typography`, `theme` (`AppTheme`, tokens de espaciado y forma) y `components` (vacío salvo lo necesario).
- `UiText` (`DynamicString` / `StringResource`) + `DataError.toUiText()` con textos en `values/strings.xml` (inglés) y `values-es/strings.xml` (español).
- `ObserveAsEvents`, `AccessibilityExtensions.kt`, `@FontScalePreviews`.

### `:app` — Navigation 3 Route Keys
- `@Serializable data object StartKey : NavKey` — ruta provisional de arranque que HU-2 sustituirá.
- `AppNavigationHost` con `NavDisplay`, `rememberSaveableStateHolderNavEntryDecorator()` y `rememberViewModelStoreNavEntryDecorator()`.
- Koin `startKoin { androidContext; modules(appModules) }` **sin** `workManagerFactory()` (ADR-0002).
- `KoinGraphVerificationTest` con `verify()`.

### `UiState`, `UiAction` & `UiEffect`
- No aplica: la pantalla provisional no tiene ViewModel (solo muestra `app_name` desde recursos, sin textos escritos a mano).

### Screen States & `MaterialTheme` Notes
- La pantalla provisional usa `AppTheme` y `MaterialTheme`; sin colores ni textos literales.

---

## 6. Configuración del proyecto y versiones propuestas

- **App Name**: MisDocsSeguros
- **Application ID / paquete base**: `com.applications.toms.misdocsseguros` (decisión de Toms, 2026-12-05).
- **Propósito**: guardar, escanear y compartir con marca de agua documentos personales, cifrados y solo en el móvil.
- **JDK 21** (toolchain; ya hay un JDK 21 en `~/.gradle/jdks`), `minSdk = 26`, `compileSdk`/`targetSdk` = última estable.

Versiones verificadas el 2026-12-05 en fuentes oficiales (`maven-metadata.xml` de Google Maven y Maven Central, `services.gradle.org`, catálogo del SDK de Android, notas de versión de AGP, Kotlin y KSP). **Aprobadas por Toms el 2026-12-05 (YELLOW).**

| Componente | Versión | Nota |
| --- | --- | --- |
| Gradle Wrapper | 9.8.1 | La última es 9.9.3, pero Kotlin 2.5.0 solo garantiza hasta 9.8.1; AGP 9.5 exige ≥ 9.6.0 |
| Android Gradle Plugin | 9.5.3 | Última estable; soporta hasta API 37 |
| Kotlin (+ plugin Compose Compiler y Serialization) | 2.5.0 | Última estable. Su tabla oficial prueba AGP hasta 9.4.1: AGP 9.5.3 queda fuera del rango probado (riesgo bajo; alternativa: AGP 9.4.x) |
| KSP | 2.3.15 | Exige KGP ≥ 2.2.10 y Gradle ≥ 8.13 |
| `compileSdk` / `targetSdk` | 37.2 / 37 | API 37 estable (canal 0); máximo de AGP 9.5. `compileSdk` pasó de 37.0 a 37.2 el 2026-12-05 (aprobado por Toms) porque Compose BOM 2026.12.00 exige 37.1 o superior |
| `minSdk` | 26 | Framework |
| Compose BOM (+ Material 3) | 2026.12.00 | |
| Navigation 3 (runtime, ui) | 1.2.2 | |
| Lifecycle (runtime-compose, viewmodel-compose, viewmodel-navigation3) | 2.11.1 | |
| Activity Compose | 1.13.0 | |
| Core KTX | 1.19.1 | |
| Koin BOM | 4.2.2 | |
| Room | 2.8.5 | Solo en el convention plugin; sin `@Database` en HU-1 |
| DataStore Preferences | 1.3.0 | |
| Kotlinx Coroutines | 1.11.0 | |
| Kotlinx Serialization (core, para `NavKey`) | 1.13.0 | |
| JUnit 4 / Turbine | 4.13.2 / 1.2.1 | |
| ~~Retrofit, OkHttp, Kotlinx Serialization JSON (red), WorkManager~~ | — | **Excluidos (ADR-0002)** |

Kotlinx Serialization (plugin) sí se incluye, porque Navigation 3 usa `@Serializable` en las `NavKey`.

---

## 7. Adaptaciones al Prompt 1 del framework

| Prompt 1 | En HU-1 | Motivo |
| --- | --- | --- |
| Rama `chore/bootstrap-architecture` | `feat/HU-1-bootstrap` | Instrucción de la historia |
| Commit inicial en `main` | Todo se commitea en la rama; nada en `main` | Git ya existe; regla RED |
| Proyecto Empty Activity de Android Studio previo | Se genera el Gradle Wrapper (versión aprobada en el apartado 6) y se crean los archivos a mano | El repo no tiene proyecto Android |
| Slice 3 con red, Outbox y WorkManager | Sin red, Outbox ni WorkManager | ADR-0002 |
| `DataError.Network` | Omitido | ADR-0002 |
| ADR `0001-initial-architecture.md` | No se crea | Ya existe ADR-0001 |
| Merge a `main` al cerrar | Pull request contra `main` que cita HU-1; sin push ni merge sin tu aprobación | Instrucción de la historia |

## 8. Decisiones que necesito de ti

1. Spec aprobado (2026-12-05).
2. Paquete: `com.applications.toms.misdocsseguros` (resuelto).
3. Consulta de versiones en la red aprobada (2026-12-05); la tabla definitiva requiere aprobación aparte.
