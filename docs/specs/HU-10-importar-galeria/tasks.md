# Implementation Tasks: HU-10 · Importar una foto de la galería

- **Spec**: `docs/specs/HU-10-importar-galeria/spec.md` (APPROVED, Toms 2026-12-08)
- **Orden**: de abajo arriba (Slice 0 → 1 → 2 y 3 → 4), TDD `RED → GREEN → REFACTOR`, pruebas `given …, when …, then …`.
- **Dónde se confirma RED/GREEN**: `:feature:library:domain` en la nube con `kotlinc` + JUnit; `:data` y `:presentation` en la compilación local de Toms (AGENTS.md regla 2).

## Pre-Flight
- [x] `spec.md` APPROVED.
- [x] YELLOW aprobado: módulos nuevos, Coil 3.7.0, Room v1, sin cambios en el manifiesto.

## Slice 0: Gradle (YELLOW aprobado)
- [ ] `settings.gradle.kts`: `:feature:library:domain` y `:feature:library:data`.
- [ ] `gradle/libs.versions.toml`: `coil = "3.7.0"` y `coil-compose`.
- [ ] Build de los módulos nuevos; `presentation` depende de su `domain`, `activity-compose` y Coil; `:app` depende de `data` y agrega Kover de los dos módulos.

## Slice 1: `:feature:library:domain`
- [ ] Esqueleto: modelos, `ImportDocumentError`, repositorios, UseCases con `TODO("TDD RED")`, repositorios falsos en `src/test`.
- [ ] RED: pruebas de los 3 UseCases (commit aparte).
- [ ] GREEN + REFACTOR.

## Slice 2: `:feature:library:data`
- [ ] Esqueleto: entidades, DAO, `LibraryDatabase` (siembra de categorías), mappers, `DocumentSourceReader`, `RoomDocumentRepository`, `RoomCategoryRepository`, `FileStorage.copyFrom`/`move`/espacio libre.
- [ ] RED: pruebas del repositorio (espacio, archivos a medias, inserción, orden) y de los mappers (commit aparte).
- [ ] GREEN + REFACTOR; `libraryDataModule`.

## Slice 3: `:feature:library:presentation`
- [ ] Esqueleto: contratos MVI de la biblioteca y de «Datos del documento», ViewModels con `TODO("TDD RED")`.
- [ ] RED: pruebas de los 2 ViewModels con Turbine (commit aparte).
- [ ] GREEN: ViewModels, `LibraryRoute`/`LibraryScreen`, hoja «Añadir», tarjeta, `DocumentDetailsRoute`/`Screen`, textos en/es, `DocumentDetailsKey` y entradas de navegación, `libraryPresentationModule`.

## Slice 4: `:app`
- [ ] Koin: módulos de la biblioteca en `appModules` (cubiertos por `KoinGraphVerificationTest`).
- [ ] Navegación: `libraryEntries` con los callbacks de abrir «Datos del documento» y volver.
- [ ] Compilación local de Toms: `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug`.
- [ ] `PROJECT_STATE.md` actualizado.
