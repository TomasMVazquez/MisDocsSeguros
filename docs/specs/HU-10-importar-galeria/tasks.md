# Implementation Tasks: HU-10 · Importar una foto de la galería

- **Spec**: `docs/specs/HU-10-importar-galeria/spec.md` (APPROVED, Toms 2026-12-08)
- **Orden**: de abajo arriba (Slice 0 → 1 → 2 y 3 → 4), TDD `RED → GREEN → REFACTOR`, pruebas `given …, when …, then …`.
- **Dónde se confirma RED/GREEN**: `:feature:library:domain` en la nube con `kotlinc` + JUnit; `:data` y `:presentation` en la compilación local de Toms (AGENTS.md regla 2).

## Pre-Flight
- [x] `spec.md` APPROVED.
- [x] YELLOW aprobado: módulos nuevos, Coil 3.7.0, Room v1, sin cambios en el manifiesto.

## Slice 0: Gradle (YELLOW aprobado)
- [x] `settings.gradle.kts`: `:feature:library:domain` y `:feature:library:data`.
- [x] `gradle/libs.versions.toml`: `coil = "3.7.0"` y `coil-compose`.
- [x] Build de los módulos nuevos; `presentation` depende de su `domain`, `activity-compose` y Coil; `:app` depende de `data` y agrega Kover de los dos módulos.

## Slice 1: `:feature:library:domain`
- [x] Esqueleto: modelos, `ImportDocumentError`, repositorios, UseCases con `TODO("TDD RED")`, repositorios falsos en `src/test`.
- [x] RED: pruebas de los 3 UseCases (commit aparte).
- [x] GREEN + REFACTOR.

## Slice 2: `:feature:library:data`
- [x] Esqueleto: entidades, DAO, `LibraryDatabase` (siembra de categorías), mappers, `DocumentSourceReader`, `RoomDocumentRepository`, `RoomCategoryRepository`, `FileStorage.copyFrom`/`move`/espacio libre.
- [x] RED: pruebas del repositorio (espacio, archivos a medias, inserción, orden) y de los mappers (commit aparte).
- [x] GREEN + REFACTOR; `libraryDataModule`.

## Slice 3: `:feature:library:presentation`
- [x] Esqueleto: contratos MVI de la biblioteca y de «Datos del documento», ViewModels con `TODO("TDD RED")`.
- [x] RED: pruebas de los 2 ViewModels con Turbine (commit aparte).
- [x] GREEN: ViewModels, `LibraryRoute`/`LibraryScreen`, hoja «Añadir», tarjeta, `DocumentDetailsRoute`/`Screen`, textos en/es, `DocumentDetailsKey` y entradas de navegación, `libraryPresentationModule`.

## Slice 4: `:app`
- [x] Koin: módulos de la biblioteca en `appModules` (cubiertos por `KoinGraphVerificationTest`).
- [x] Navegación: `libraryEntries` con los callbacks de abrir «Datos del documento» y volver.
- [x] Compilación local de Toms (en verde en b4ca8e5, 2026-12-08; se repite tras las correcciones de la revisión): `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug` (también confirma RED/GREEN de `:data` en Gradle y de `:presentation`).
- [x] `PROJECT_STATE.md` actualizado.

## Correcciones de la revisión (`review.md`)
- [x] B1 RED: pruebas de cancelación durante la copia y durante el `insert` (fallan: queda `abc.jpg.part` y `abc.jpg`).
- [x] B1 GREEN: limpieza en `NonCancellable` ante la cancelación (si la fila no llegó a guardarse) y `BackHandler` mientras se guarda. 31/31 en la nube.
- [x] M5, M6, M7, M9: pruebas de permiso revocado y ruta fuera de la raíz, bloques Given/When/Then separados, prueba del UseCase simplificada, chips como grupo.
- [x] M2, M8: spec §5 con el contrato real (aprobado por Toms el 2026-12-08) y documentos al día.
- [x] M1 (Toms, b9b3862): añadir `feature/library/data/schemas/…/1.json` que genera la compilación local de Toms.
- [x] Nueva compilación local de Toms en verde en b9b3862 (2026-12-08). [x] Prueba en el móvil de los casos PENDIENTE de `docs/pruebas/HU-10.md`.
- Para después: M3 (la tarjeta conoce la raíz de los archivos) antes o dentro de HU-18; M4 (disco lleno con tamaño desconocido) al backlog.
