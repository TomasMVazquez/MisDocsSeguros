# Revisión del framework v1.3.6 (sprint 9)

- Fecha: 2026-12-11 · Estado: PROPUESTA, pendiente de aprobación de Toms
- Origen: General Framework IA en el PC de Toms, `develop` 7886045. Versión actual del proyecto: v1.3.5 (sin cambios desde el sprint 7).
- Tarea: `chore-revisar-framework-3` (sprint 9, primera en orden).

## Cambios en el framework (v1.3.6, commit af68202, 2026-12-10)

Auditoría obligatoria de reutilización de componentes de Compose y escalera de promoción en 3 niveles:

1. **Antes de crear un `@Composable`**, revisar en este orden: `core.ui.designsystem.components` (`:core:ui`), `feature/<name>/presentation/components/` y `screens/<screen>/components/`.
2. **Nivel 1 · Privado de la pantalla**: `screens/<screen>/components/`, usado por una sola pantalla.
3. **Nivel 2 · Compartido en la feature**: `feature/<name>/presentation/components/`, en cuanto lo usan 2 pantallas de la misma feature.
4. **Nivel 3 · Sistema de diseño**: `core.ui.designsystem.components`, cuando lo usan 2 o más módulos `:feature:*:presentation` (o 3 o más lugares de la app).
5. La spec declara la auditoría de reutilización, y el Reviewer (puerta 6) rechaza componentes duplicados o no promocionados.

## Impacto en el proyecto

- Hallazgo de la auditoría: el botón «✕» de borrar nombre aparece **duplicado** en `screens/categories/components/CategoryDialog.kt` (DEF-4) y en `screens/details/components/DocumentDetailsForm.kt` (HU-20). Es un caso de Nivel 2: dos pantallas de la misma feature (`:feature:library:presentation`).
- Propuesta: mover el botón a `feature/library/presentation/components/ClearNameIcon.kt` (1 `@Composable` por archivo) y usarlo en las dos pantallas. Sin cambio de comportamiento; tests existentes deben seguir en verde.
- Otros componentes de vacío (`CategoryEmptyState`, `LibraryEmptyState`, `SearchEmptyState`) y el `EmptyState` de `:core:ui`: se revisan en la auditoría de HU-24/HU-28, no en esta tarea.
- Reglas de texto: `presentation.AGENTS.md`, `_SPEC_TEMPLATE.md` y la puerta 6 del Reviewer ganan la sección de reutilización. Se adoptan como reglas del proyecto (`AGENTS.md` §6 y `docs/dod.md`).
- Sin cambios de Gradle, manifiesto, Room ni dependencias.

## Decisión propuesta

1. Adoptar v1.3.6 (solo reglas; nada de código salvo el punto siguiente).
2. Hacer la promoción del botón «✕» a `ClearNameIcon.kt` como `chore-` en `sprint/09` (Tier S: refactor de 2 archivos, sin comportamiento nuevo).
3. Anotar en `docs/dod.md` la auditoría de reutilización (puerta 6).

Pendiente: aprobación de Toms («Aprobar todo y migrar ahora» u otra decisión).
