# Feature Spec: HU-2 · Pantalla de inicio

- **Status**: `IMPLEMENTED` (PR #15 fusionado en `sprint/03` el 2026-12-08; aprobado por Toms el 2026-12-08, con la decisión de §1 —sin chips ni botones— y el módulo nuevo de §2)
- **Slug**: `HU-2-pantalla-inicio`
- **Historia**: HU-2 (épica EP-1, iniciativa INI-1) — `docs/historias/INI-1.md`
- **Target Modules**: `:feature:library:presentation` (nuevo), `:core:ui` (componente de estado vacío y recursos), `:app` (navegación)
- **Rama**: `HU-2-pantalla-de-inicio` (sale de `sprint/03`, PR hacia `sprint/03`)
- **Diseño**: `docs/design/preview.html`, pantalla «Biblioteca vacía» (aprobado el 2026-12-05)
- **Last Updated**: `2026-12-08`

---

## 1. Problem Statement & Goals

Hoy la app arranca en una pantalla provisional (`StartKey` / `StartScreen` en `:app`) que solo muestra el nombre. HU-2 la sustituye por la pantalla de inicio del diseño aprobado: la **biblioteca vacía**, que es lo que verá el usuario hasta que pueda guardar documentos (INI-3).

### Acceptance Criteria (copiados de HU-2)
- [ ] Dado que la app está instalada, cuando la abro, entonces veo la pantalla de inicio con el nombre MisDocsSeguros y el estado vacío del diseño aprobado ("Aún no tienes documentos").
- [ ] Dado que giro el móvil o cambio a modo oscuro, cuando vuelvo a la pantalla, entonces no se pierde el estado ni hay errores.

### Qué se ve (del diseño «Biblioteca vacía»)
- Barra superior con el título `MisDocsSeguros` (`titleLarge`, alineado a la izquierda).
- Centrado en la pantalla: ilustración (círculo `primaryContainer` con una carpeta `primary`, 88 dp), título «Aún no tienes documentos» (`titleMedium`, 16 sp: el diseño dibuja 18 px y la escala aprobada no tiene 18; es el estilo más cercano) y texto «Escanea o importa tu DNI, pasaporte o cualquier documento. Todo se guarda solo en este móvil.» (`bodyMedium`, `onSurfaceVariant`), con 12 dp entre elementos y 28 dp de margen lateral (se usa `spacing.large` = 24 dp, el más cercano de la escala).
- Fondo `surface`; en modo oscuro, los mismos roles del tema oscuro.

### Decisión a confirmar con esta spec: sin botones todavía
El diseño muestra también los chips de categoría, el botón «Añadir documento» y el botón flotante «+». **Decisión (Toms, 2026-12-08): no se incluyen en HU-2.** Las categorías y añadir documentos llegan con INI-3 (y escanear con INI-4); hoy esos botones no harían nada, y un botón que no responde confunde y falla en TalkBack. Se añaden en la historia que les da función. El criterio de HU-2 solo pide el nombre y el estado vacío.

### Textos (HU-6: inglés por defecto + español)

| Clave (`:core:ui` o `:feature:library:presentation`) | Inglés (`values`) | Español (`values-es`) |
| --- | --- | --- |
| `app_name` (se mueve de `:app` a `:core:ui`, `translatable="false"`) | MisDocsSeguros | — |
| `library_empty_title` | You don't have any documents yet | Aún no tienes documentos |
| `library_empty_message` | Scan or import your ID card, passport or any other document. Everything is stored only on this phone. | Escanea o importa tu DNI, pasaporte o cualquier documento. Todo se guarda solo en este móvil. |

`app_name` pasa a `:core:ui` porque la usan el manifiesto de `:app` y la barra de la biblioteca (un módulo de funcionalidad no puede leer los recursos de `:app`). El manifiesto sigue con `@string/app_name` (los recursos se combinan), sin cambios en el archivo.

### Verificación
- Manual (Toms, móvil o emulador), en `docs/pruebas/HU-2.md`: abrir la app y ver la biblioteca vacía como en el diseño, en modo claro y oscuro, en español y en inglés; girar el móvil y cambiar de modo con la app abierta: la pantalla sigue igual, sin cierres.
- Previews `@PreviewLightDark` y `@FontScalePreviews` de la pantalla y del componente de estado vacío (sirven también para HU-7).
- Pruebas JVM existentes: `ThemeTokensPolicyTest` (sin colores ni tamaños a mano fuera del sistema de diseño), `TranslationsPolicyTest` y `HardcodedTextPolicyTest` (HU-6), `KoinGraphVerificationTest`.
- `./gradlew testDebugUnitTest lintDebug assembleDebug` en verde en local antes del PR.

### Explicit Non-Goals (YAGNI)
- Chips de categoría, botón «Añadir documento» y botón flotante (ver la decisión de arriba).
- `:feature:library:domain` y `:feature:library:data`, `ViewModel`, `UseCase` y Room: la pantalla no tiene datos ni estado propio hasta INI-3, que observará los documentos. Sin `ViewModel` no hay módulo de Koin nuevo.
- Bienvenida y pantalla de bloqueo (INI-2).
- Pruebas de interfaz instrumentadas o con Robolectric: no hay dependencias para ellas y la pantalla no tiene lógica; se cubre con previews, pruebas de política y la prueba manual.
- Icono de la app (INI-6).

---

## 2. YELLOW-Zone Approvals Required

- [ ] Dependencies in `gradle/libs.versions.toml`: `None`
- [x] **Módulo nuevo `:feature:library:presentation`** (aprobado por Toms, 2026-12-08): `include(":feature:library:presentation")` en `settings.gradle.kts` (archivo raíz) y `feature/library/presentation/build.gradle.kts` con el plugin existente `convention.android.feature.presentation` y `namespace = "com.applications.toms.misdocsseguros.feature.library.presentation"`. `:app` depende de él (`implementation(projects.feature.library.presentation)`). Sin cambios en `build-logic/`.
  - Alternativa (si prefieres no crear módulos aún): dejar la pantalla en `:app`, renombrando `StartKey`/`StartScreen` a `LibraryKey`/`LibraryScreen`, sin tocar Gradle; en INI-3 habría que moverla a `:feature:library`. Recomiendo el módulo: es donde la pone `docs/architecture.md` (`:feature:library`, D1) y evita mover código en INI-3.
- [ ] Room database schema changes / migrations: `None`
- [ ] `AndroidManifest.xml`: `None` (sigue usando `@string/app_name`).

---

## 3. `:domain` Contracts

Sin cambios (no hay datos hasta INI-3).

## 4. `:data` Storage

Sin cambios.

## 5. `:presentation` MVI-Lite & UI Contract

### 5.1 `:core:ui` — componente de estado vacío (`designsystem/components/EmptyState.kt`)
- `EmptyState(title: String, message: String, modifier: Modifier = Modifier, illustration: Painter = painterResource(R.drawable.ic_empty_folder))`: columna centrada con la ilustración dentro de un círculo `primaryContainer` (tinte `primary`), `title` (`titleMedium`, `onSurface`, semántica `heading()`) y `message` (`bodyMedium`, `onSurfaceVariant`, centrado). Los textos no se fuerzan a una línea (letra al 200 %).
- Tamaños (88 dp de la ilustración, espaciados) desde el tema o constantes del paquete `designsystem` (el único sitio donde se permiten `dp`, según `ThemeTokensPolicyTest`).
- La ilustración es decorativa: `contentDescription = null`; TalkBack lee el título y el mensaje.
- Recurso `ic_empty_folder.xml` (vector con la carpeta del diseño, color de relleno neutro y tinte desde Compose, sin hex de marca en el XML).
- `app_name` se mueve aquí desde `:app`.

### 5.2 `:feature:library:presentation`
- `LibraryKey`: `@Serializable data object LibraryKey : NavKey` (sin argumentos).
- `LibraryScreen(modifier)`: `Scaffold` con `TopAppBar` (título `app_name`) y `EmptyState` con los textos de la tabla, en el área segura (`innerPadding`).
- `EntryProviderScope<NavKey>.libraryEntries()`: registra `entry<LibraryKey> { LibraryScreen() }`.
- Sin `UiState`/`UiAction`/`UiEffect` ni `ViewModel`: la pantalla no tiene estado ni acciones (YAGNI). Llegan con INI-3.

### 5.3 `:app`
- `AppNavigationHost`: `rememberNavBackStack(LibraryKey)` y `libraryEntries()`. La pila se guarda con `rememberNavBackStack` (sobrevive al giro y al cambio de modo, criterio 2).
- Se borran `StartKey.kt` y `StartScreen.kt` (deuda técnica «Provisional start screen» de `PROJECT_STATE.md`).

### Screen States & `MaterialTheme` Notes
- **Loading / Content / Error**: no aplican hasta INI-3.
- **Empty**: el estado vacío descrito arriba (único estado).
- **Accessibility**: título de la barra y del estado vacío como encabezados; ilustración decorativa; textos sin cortar a 150 % y 200 % (se revisa en las previews de escala; la verificación completa es HU-7).
