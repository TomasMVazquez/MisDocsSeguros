# Revisión: PR #22 · HU-10

- Fecha: 2026-12-08
- Rama: `HU-10-importar-foto-galeria` → `sprint/05` (cabeza revisada: b4ca8e5)
- Reviewer: subagente de contexto limpio, revisión estática del diff `origin/sprint/05...HU-10-importar-foto-galeria` (aquí no hay SDK de Android; la compilación local completa de Toms en b4ca8e5 salió en verde y la importación funcionó en el móvil).
- Veredicto: CON BLOQUEANTES (1 bloqueante y 9 mejoras)

## Puertas del framework (`.agents/skills/multi-agent-workflow/SKILL.md` §4)

1. Fidelidad al spec: OK, con observaciones. AC1 a AC7 están implementados y probados, y se respeta el fuera de alcance. Hay desviaciones menores del contrato de §5 y falta el esquema de Room (M1, M2).
2. Pureza Onion: OK. El dominio no importa `android.*` ni `androidx.*`, y la presentación no importa nada de `:data`.
3. UseCases obligatorios: OK.
4. Local-first: OK. Room es la fuente única de verdad, con `Flow`.
5. Manejo de errores: **FALLA** (B1).
6. Compose, tema y accesibilidad: OK. Los tamaños están en `AppSizes`, hay `contentDescription`, chips con rol `RadioButton`, previews y textos en en y es.
7. Grafo de Koin: OK.
8. TDD, GIVEN-WHEN-THEN y cobertura: OK, con mejoras (M5, M6, M7). Los commits RED van antes que los GREEN.
9. Seguridad: OK. Sin red ni logs nuevos, con protección contra rutas fuera de la raíz y sin cambios en el manifiesto.

## Hallazgos

| Tipo | Archivo:línea | Problema | Propuesta |
| --- | --- | --- | --- |
| BLOQUEANTE (B1) | `RoomDocumentRepository.kt:56-78`, `FileStorage.kt:27-39`, `DocumentDetailsScreen.kt:125-129` | Si la importación se cancela (gesto atrás del sistema mientras se guarda, porque no hay `BackHandler`), la `CancellationException` sale sin borrar el `.part`, o deja el archivo definitivo sin fila si la cancelación llega entre `move` y el `insert`. Queda una copia sin cifrar que el usuario no ve ni puede borrar. Contradice AC5, AC6 y la puerta 5. | Limpiar los archivos en `NonCancellable` ante la cancelación y volver a lanzarla. Añadir `BackHandler(enabled = isSaving)`. Añadir una prueba RED que cancele durante el `insert`. |
| MEJORA (M1) | `LibraryDatabase.kt:16` | `exportSchema = true`, pero no está en la rama el `schemas/…/1.json`. | Añadir el esquema generado por la compilación local. |
| MEJORA (M2) | `DocumentDetailsContract.kt`, `LibraryContract.kt` | El contrato MVI se aparta del de spec §5 (`OnNameSuggested`, `OnPhotoPicked`, `NavigateToDocumentDetails`, `createdAt: Instant`). | Actualizar spec §5 y pedir el OK. |
| MEJORA (M3) | `DocumentCard.kt:35` | La presentación arma la ruta con `File(context.filesDir, …)` y conoce la raíz de `FileStorage`. | Resolver la ruta en `:data` o en un helper de `:core:data` antes de HU-18. |
| MEJORA (M4) | `RoomDocumentRepository.kt:48`, `SafeLocalCall.kt` | Con tamaño desconocido, un disco lleno durante la copia se informa como «No se puede leer la foto». | Reconocer ENOSPC o volver a comprobar el espacio tras el fallo. |
| MEJORA (M5) | `FileStorage.kt:34-37` | La limpieza condicional de `copyFrom` y el caso `SecurityException` (pérdida del permiso de la URI) no tienen prueba. | Añadir esas pruebas. |
| MEJORA (M6) | `FileStorageTest.kt:131`, `LibraryMappersTest.kt:34`, `LibraryViewModelTest.kt:37` | Bloques `// When / Then` juntos. | Separarlos. |
| MEJORA (M7) | `ObserveUseCasesTest.kt:17-28` | La prueba del orden comprueba el repositorio falso, no el UseCase. | Simplificarla y dejar el orden de AC7 para QA (a). |
| MEJORA (M8) | `spec.md`, `tasks.md`, `sprint-05.md`, `PROJECT_STATE.md` | El estado de los documentos está desactualizado. | Actualizarlos. |
| MEJORA (M9) | `DocumentDetailsScreen.kt:176-186` | El `FlowRow` de chips no se declara como grupo, así que TalkBack no anuncia «1 de 5». | Añadir `Modifier.selectableGroup()`. |

- Recomendación: volver a «En curso», corregir B1 (con M1 y M8 en el mismo ciclo) y después pasar a QA (a).

## Seguimiento (2026-12-08)

- B1: corregido con TDD. RED en 39a71e1 (las 2 pruebas de cancelación fallan dejando `.part` y el archivo definitivo); GREEN en el commit siguiente, con la limpieza en `NonCancellable` y `BackHandler(enabled = isSaving)`. 31/31 pruebas de `:data` en la nube.
- Aplicadas: M2 (spec §5 actualizado y aprobado por Toms el 2026-12-08), M5, M6, M7, M8 y M9.
- M1: esquema `1.json` añadido por Toms (b9b3862).
- Para después: M3 (antes o dentro de HU-18; resuelta en HU-18: la ruta legible la calcula `FileStorage.pathOf` en `:data`) y M4 (backlog).
- Sin bloqueantes abiertos: pasa a QA (a).
