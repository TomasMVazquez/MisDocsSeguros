# Tasks: HU-11 · Importar una imagen o un PDF desde Archivos

Spec: `docs/specs/HU-11-importar-archivos/spec.md` (aprobado por Toms el 2026-12-08). Orden de abajo arriba; cada capa con RED y GREEN en commits separados.

- [x] 0. Spec aprobado por Toms.
- [x] 1. `:domain` RED: `InspectImportSourceUseCaseTest`, con `DocumentType.PDF`, `SourceInfo`, `ImportCandidate`, `InspectSourceError` y stubs `TODO("TDD RED")`. 8 fallan por el stub; GREEN 14/14 en la nube.
- [x] 1. `:domain` GREEN.
- [x] 2. `:data` RED: `inspectSource`, importar un PDF y mapeos de MIME (lector e inspector falsos). 8 fallan; GREEN 38/38 en la nube.
- [x] 2. `:data` GREEN: `displayName`, `PdfInspector` + `PdfRendererInspector`, repositorio y Koin.
- [x] 3. `:presentation` RED: `LibraryViewModelTest` (archivos, PDF ilegible, nombre propuesto).
- [x] 3. `:presentation` GREEN: opción en la hoja, `OpenDocument`, snackbar, `DocumentDetailsKey.suggestedName`, `PdfPageDecoder`, `ImageLoader` de la biblioteca, textos e icono.
- [ ] 4. Compilación local de Toms: `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug`. Por decisión de Toms (2026-12-08) se hace en `sprint/05`, con HU-10, HU-11 y HU-18 juntas.
- [x] 5. PR #24 a `sprint/05`, revisión sin bloqueantes (mejoras M1–M5 aplicadas) y QA (a) en `docs/pruebas/HU-11.md` (casos manuales PENDIENTE).

## Notas de implementación
- `:app`: una línea en `AppNavigationHost` (`onOpenDocumentDetails` recibe ya la `DocumentDetailsKey`, que ahora lleva el nombre propuesto). El spec decía «sin cambios en `:app»`; es el único cambio y no toca dependencias.
- El `ImageLoader` de Koin llega a la tarjeta y a la vista previa con un `CompositionLocal` que ponen las Routes (`LocalDocumentImageLoader`), para que las previews de Compose funcionen sin Koin (usan el cargador por defecto de Coil).
- RED/GREEN de `:presentation` se confirman en la compilación local de Toms (no corre en la nube).
