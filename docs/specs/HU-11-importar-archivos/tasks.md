# Tasks: HU-11 · Importar una imagen o un PDF desde Archivos

Spec: `docs/specs/HU-11-importar-archivos/spec.md` (aprobado por Toms el 2026-12-08). Orden de abajo arriba; cada capa con RED y GREEN en commits separados.

- [x] 0. Spec aprobado por Toms.
- [ ] 1. `:domain` RED: `InspectImportSourceUseCaseTest`, con `DocumentType.PDF`, `SourceInfo`, `ImportCandidate`, `InspectSourceError` y stubs `TODO("TDD RED")`.
- [ ] 1. `:domain` GREEN.
- [ ] 2. `:data` RED: `inspectSource`, importar un PDF y mapeos de MIME (lector e inspector falsos).
- [ ] 2. `:data` GREEN: `displayName`, `PdfInspector` + `PdfRendererInspector`, repositorio y Koin.
- [ ] 3. `:presentation` RED: `LibraryViewModelTest` (archivos, PDF ilegible, nombre propuesto).
- [ ] 3. `:presentation` GREEN: opción en la hoja, `OpenDocument`, snackbar, `DocumentDetailsKey.suggestedName`, `PdfPageDecoder`, `ImageLoader` de la biblioteca, textos e icono.
- [ ] 4. Compilación local de Toms: `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug`.
- [ ] 5. PR a `sprint/05`, revisión en contexto limpio y QA (a) en `docs/pruebas/HU-11.md`.
