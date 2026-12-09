# Revisión del General Framework IA · sprint 7

Fecha: 2026-12-09 · Fuente: `C:\Users\tomiv\Documents\Android\General Framework IA` (commit 2ef384f, **v1.3.5**).
El proyecto usa el framework **v1.3.4** (revisión anterior: `docs/framework/revision-v1.3.4.md`).

**Decisión de Toms:** pendiente.

## Qué cambió en el framework (v1.3.4 → v1.3.5)

Un solo cambio (commit 05b21c4): **límites en la firma de los `@Composable`**.

1. **Más de 3 datos → un `data class`.** Si un `@Composable` necesita más de 3 parámetros de datos (sin contar `modifier` ni las lambdas), se agrupan en un modelo `<Componente>UiModel`.
2. **3 o más lambdas de eventos → un `sealed class` y una sola lambda.** Si necesita 3 o más callbacks (sin contar los slots `@Composable () -> Unit`), se agrupan en `On<Componente>Action` y se pasa `onAction: (On<Componente>Action) -> Unit`.

Archivos del framework que cambian: skills `android-compose-ui`, `android-presentation-mvi` y `multi-agent-workflow` (puerta 6 del Reviewer), y la plantilla `presentation.AGENTS.md`. Los demás (`FRAMEWORK_STATE.md`, `android_ai_framework_prompt.md`) son del framework y no se copian.

## Cómo está el proyecto hoy frente a v1.3.5

Cinco componentes de pantalla superan algún límite:

| Componente | Datos | Lambdas | Incumple |
| --- | --- | --- | --- |
| `library/components/AddDocumentSheet` | 0 | 3 (galería, archivos, cerrar) | lambdas |
| `library/components/DocumentCard` | 2 | 4 (abrir, ⋮, cerrar menú, eliminar) | lambdas |
| `library/components/DocumentList` | 3 | 4 (abrir, ⋮, cerrar menú, eliminar) | lambdas |
| `viewer/components/PdfPage` | 5 (índice, nº de páginas, tamaño, nombre, renderer) | 2 | datos |
| `viewer/components/PdfPages` | 3 | 3 (toque, zoom, fallo al pintar) | lambdas |

Además, `rememberLibraryState` (3 parámetros) y `rememberDocumentDetailsState` (4) son `@Composable`, pero son fábricas del `<Pantalla>State` con valores por defecto (`rememberCoroutineScope()`, `LocalContext.current`…), no componentes de UI.

## Propuesta: qué adoptar

| # | Cambio | Propuesta | Por qué |
| --- | --- | --- | --- |
| 1 | Skills y plantilla v1.3.5 (`android-compose-ui`, `android-presentation-mvi`, `multi-agent-workflow`, `presentation.AGENTS.md`) | **Adoptar** (copiar sin cambios, como en v1.3.4) | Es la regla en sí; el Reviewer la comprueba en la puerta 6. |
| 2 | Migrar los 5 componentes que incumplen | **Adoptar y migrar ahora**, en esta rama y antes de las historias | HU-14 añade «Editar» al menú ⋮: `DocumentCard` y `DocumentList` pasarían a 5 lambdas, y HU-13 y HU-14 tocan esos mismos archivos. Migrar antes evita conflictos y doble trabajo, como pasó con v1.3.4. Es un refactor sin cambio de comportamiento: las acciones nuevas pasan por el `LibraryUiAction` existente donde ya encaja, y las pruebas actuales deben seguir en verde. |
| 3 | Fábricas `remember<Pantalla>State(...)` | **No aplicar el límite** (excepción anotada en `AGENTS.md`, regla 1d) | No son componentes: sus parámetros solo existen para inyectar valores por defecto en pruebas, y el patrón de v1.3.4 que pediste (Context y Locale dentro del State) los hace crecer. Agruparlos en un `data class` no aporta legibilidad. |
| 4 | Comprobación automática en Konsist | **Adoptar**: una regla más en `ArchitectureBoundaryTest` que falla si un `@Composable` de `:feature:*:presentation` tiene más de 3 datos o 3 o más lambdas (salvo `remember*`) | Konsist ya está en el proyecto, así que no hay cambio de Gradle. Lo convierte en prueba en vez de depender del Reviewer, y se ejecuta también en la nube. |

Nada de esta propuesta toca Gradle, el manifiesto, Room ni CI.
