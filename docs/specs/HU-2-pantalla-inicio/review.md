# Revisión: PR #15 · HU-2

- Veredicto: SIN BLOQUEANTES
- Revisado por: Reviewer (subagente de contexto limpio), 2026-12-08, sobre `HU-2-pantalla-de-inicio` contra `sprint/03`
- Contra: `docs/specs/HU-2-pantalla-inicio/spec.md` (aprobada; sin chips, botones ni botón flotante; módulo `:feature:library:presentation` aprobado), HU-2 en `docs/historias/INI-1.md`, `docs/design/preview.html` («Biblioteca vacía») y `design-system.md`
- Puertas del framework: 1 Fidelidad a la spec: OK · 2 Onion: OK · 3 UseCases: OK (no aplica, sin ViewModel) · 4 Local-first: OK (no aplica hasta INI-3) · 5 Errores: OK (no aplica) · 6 Compose, tema y accesibilidad: OK · 7 Koin: OK (sin módulo nuevo; `KoinGraphVerificationTest` en verde en local) · 8 Pruebas: OK (pruebas de política; la spec excluye pruebas de UI) · 9 Seguridad y manifiesto: OK (sin cambios)

Comprobado sin hallazgos: estado vacío fiel al SVG del diseño (ruta de la carpeta, círculo de 88 dp `primaryContainer`, tinte `primary`, 12 dp entre elementos); sin estado propio y pila con `rememberNavBackStack` (giro y modo oscuro); módulo con el plugin de convención existente, sin tocar `build-logic` ni `libs.versions.toml`; `EntryProviderScope<NavKey>.libraryEntries()` y `LibraryKey` correctos; `app_name` en `:core:ui` resuelta por el manifiesto y la pantalla, sin referencias al `R` antiguo; `BoxWithConstraints` + `verticalScroll` + `heightIn(min = maxHeight)` centra y desplaza bien; `ColorFilter.tint` solo afecta a la carpeta; sin valores fijos fuera de `designsystem`; ilustración decorativa y títulos como encabezados; textos en `values` y `values-es`; cierre de HU-6 coherente.

## Hallazgos

| Tipo (BLOQUEANTE / MEJORA) | Archivo:línea | Problema | Propuesta | Seguimiento |
| --- | --- | --- | --- | --- |
| MEJORA | `spec.md` §5.1 | Nombraba `ic_folder.xml`; el código usa `ic_empty_folder.xml`. | Corregir el nombre. | HECHO |
| MEJORA | `spec.md` §5.1 | La firma no mostraba el valor por defecto de `illustration`. | Añadirlo. | HECHO |
| MEJORA | `PROJECT_STATE.md` («Pendiente») | Seguía pidiendo la compilación local y la prueba manual, ya hechas. | Actualizar. | HECHO |
| MEJORA | `sprint-03.md` («Estado») | La última línea seguía con la spec pendiente de aprobación. | Añadir el estado actual. | HECHO |

- Recomendación: pasar a QA (a).
