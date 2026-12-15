# Feature Spec: Tarea · Navegación de la biblioteca en el paquete `navigation`

- **Status**: `APPROVED` (Toms, 2026-12-08) · implementada y verificada (PR #18; revisión y QA en `review.md`)
- **Slug**: `chore-paquete-navegacion-biblioteca`
- **Origen**: retrospectiva del sprint 3, acción 3 (Toms, 2026-12-08) · Trello vx4FTRJS · 1 punto
- **Target Modules**: `:feature:library:presentation`, `:app` (solo imports)
- **Rama**: `chore-paquete-navegacion-biblioteca` (sale de `sprint/04`, PR hacia `sprint/04`)
- **Last Updated**: `2026-12-08`

---

## 1. Problema y objetivo

`LibraryKey` y `libraryEntries()` están en la raíz de `feature.library.presentation`. El framework (`docs/templates/module-rules/presentation.AGENTS.md`, `.agents/skills/android-navigation/SKILL.md`) pide que las claves de Navigation 3 y las extensiones `EntryProviderScope` vivan en el subpaquete `navigation`.

### Criterios de «hecho» (de la tarjeta)
- [x] `LibraryKey.kt` y `LibraryEntries.kt` están en `com.applications.toms.misdocsseguros.feature.library.presentation.navigation`.
- [x] `AppNavigationHost` de `:app` los importa desde ahí; la app compila y arranca en la biblioteca vacía.
- [x] `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug` en verde en la máquina de Toms.

## 2. Cambios

| Archivo | Cambio |
| --- | --- |
| `feature/library/presentation/.../presentation/LibraryKey.kt` | Se mueve a `.../presentation/navigation/LibraryKey.kt` (cambia solo el `package`) |
| `feature/library/presentation/.../presentation/LibraryEntries.kt` | Se mueve a `.../presentation/navigation/LibraryEntries.kt` (cambia el `package` e importa `LibraryScreen` del paquete padre) |
| `app/.../navigation/AppNavigationHost.kt` | Actualiza los dos imports |
| `docs/context/PROJECT_STATE.md` | Registro de módulos y deuda técnica al día |

- El nombre serializado de `LibraryKey` cambia con el paquete. No afecta a nada guardado: la pila de navegación solo se restaura dentro de la misma instalación y versión.
- Kover: el paquete `*.navigation.*` ya está excluido del informe global (framework v1.2.1).

## 3. TDD

Es un refactor sin cambio de comportamiento, así que no hay prueba RED nueva. Protegen el cambio las pruebas existentes (`KoinGraphVerificationTest` y las de política de `:app`), la compilación de `:app` y la prueba manual de arranque.

## 4. Fuera de alcance

`LibraryRoute`/`LibraryViewModel` y `LibraryScreen(state, onAction)`: llegan con la primera historia de INI-3, cuando la pantalla tenga datos.

## 5. Zona YELLOW

Ninguna: no toca Gradle, el manifiesto, dependencias ni el esquema de Room.
