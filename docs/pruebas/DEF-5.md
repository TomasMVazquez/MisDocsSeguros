# Pruebas de DEF-5: `SCHEME_FILE` interno de Coil rompe la compilación de presentación

- Origen: la prueba conjunta de `sprint/09` en `7b165f3` no compilaba `:feature:library:presentation` (INVISIBLE_REFERENCE en `EncryptedFileFetcher.kt`).
- Rama `DEF-5-visibilidad-scheme-file` → `sprint/09` (PR 50, fusionado en `61cc0b0`).
- Fix: `SCHEME_FILE` de Coil es interno; se usa la constante local `"file"`.

| Caso | Criterio | Resultado obtenido |
| --- | --- | --- |
| TC-1 | `:feature:library:presentation` compila (debug y release) | PASA (build local de Toms en `61cc0b0`) |

Resultado: 1/1 PASA.
