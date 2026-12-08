# Revisión: PR #24 · HU-11

- Fecha: 2026-12-08
- Rama: `HU-11-importar-desde-archivos` → `sprint/05` (cabeza revisada: d219111)
- Reviewer: subagente de contexto limpio. Es una revisión estática del diff `origin/sprint/05...HU-11-importar-desde-archivos`, con una pasada de compilación línea por línea de `:presentation` y `:app`, que aún no se han compilado: Toms compila y prueba todo junto en `sprint/05`. Las APIs se compararon con las fuentes de Coil 3.7.0 y los POM de Koin 4.2.2.
- Veredicto: SIN BLOQUEANTES (6 mejoras)

## Puertas del framework (`.agents/skills/multi-agent-workflow/SKILL.md` §4)

1. Fidelidad al spec: OK. AC1 a AC5 están implementados y se respeta el fuera de alcance. Hay dos desvíos menores anotados en `tasks.md`: una línea en `:app`, y el `ImageLoader` que llega por `LocalDocumentImageLoader`.
2. Pureza Onion: OK.
3. UseCases obligatorios: OK.
4. Local-first: OK (no hay sincronización, ADR-0002).
5. Manejo de errores: OK, con mejora (M1).
6. Compose, tema y accesibilidad: OK, con mejoras (M2, M3).
7. Grafo de Koin: OK, con mejora (M5).
8. TDD, GIVEN-WHEN-THEN y cobertura: OK, con mejoras (M4, M6). RED va antes que GREEN en las tres capas.
9. Seguridad: OK. Todo es local, no se registran datos personales y la ruta sale del id, nunca del nombre del archivo.

Revisión de compilación: no encontró errores probables. Las firmas de Coil y Koin coinciden, los `when` son exhaustivos, todas las llamadas están actualizadas y no faltan imports. También pasan las pruebas de política: `ThemeTokens`, `HardcodedText`, `Translations`, `Accessibility` y `KoinGraph`.

## Hallazgos

| Tipo | Archivo:línea | Problema | Propuesta |
| --- | --- | --- | --- |
| MEJORA (M1) | `PdfRendererInspector.kt:14-24` | `PdfRenderer` lanza `IllegalArgumentException` si el descriptor no admite saltos (una tubería de un proveedor de nube). El descriptor no se cierra y el usuario ve «No se puede leer el archivo». | Cerrar el descriptor ante cualquier fallo y decidir cómo tratar ese caso. |
| MEJORA (M2) | `strings.xml:17` (en y es) | La vista previa se anuncia como «Foto elegida» también cuando es un PDF. | Usar un texto neutro. |
| MEJORA (M3) | `strings.xml:24` (en y es) | Si falla el guardado de un PDF, el mensaje habla de «la foto». | Generalizar el texto. |
| MEJORA (M4) | `LibraryViewModelTest.kt:128,173` | `uiState.value` con `WhileSubscribed` y sin nadie que lo recoja siempre vale el estado inicial, así que la comprobación de que la hoja se cierra no prueba nada. | Recoger `uiState` con Turbine. |
| MEJORA (M5) | `LibraryPresentationModule.kt:21` | `single { … }` con lambda, cuando la puerta 7 pide el DSL por constructor. | `singleOf(::documentImageLoader)`. |
| MEJORA (M6) | `PdfPageDecoder.kt`, `DocumentImageLoader.kt`, `PdfRendererInspector.kt`, `ContentResolverSourceReader.kt` | Clases solo de Android, sin pruebas JVM y no excluidas de Kover. Pueden bajar la cobertura global. | Comprobar `koverVerify` en la compilación local. Si baja, excluir los adaptadores de plataforma (cambio en `build-logic`, zona YELLOW). |

- Recomendación: pasar a QA. Conviene resolver M1–M3 antes de fusionar.

## Seguimiento (2026-12-08)

- M1: el descriptor se cierra en todos los fallos de creación. Una tubería que no admite saltos se acepta, porque aquí no se puede comprobar: la miniatura sale de la copia de Coil o, si no, del icono genérico.
- M2: «Vista previa del documento» / «Document preview».
- M3: «No se puede leer el archivo. Vuelve a elegirlo.» / «The file can't be read. Pick it again.»
- M4: las pruebas de la galería y de archivos recogen `uiState` con Turbine.
- M5: `singleOf(::documentImageLoader)`.
- M6: pendiente de `koverVerify` en la compilación de Toms en `sprint/05`.
