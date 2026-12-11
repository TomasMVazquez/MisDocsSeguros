# Pruebas de DEF-6: `InputStream#readNBytes` (API 33) en `:core:security`

- Origen: `lintDebug` falla en `61cc0b0` (NewApi: `readNBytes` exige API 33; minSdk 26).
- Rama `DEF-6-readnbytes-api26` → `sprint/09` (PR 51, fusionado en `efc154b`).
- Fix: `FileCipher.decrypt` lee el IV en un bucle hasta 12 bytes o fin de archivo. Test nuevo: entrada más corta que el IV.
- Revisión: el resto del código nuevo de sprint 9 no usa APIs posteriores a 26 sin guarda.

| Caso | Criterio | Resultado obtenido |
| --- | --- | --- |
| TC-1 | `lintDebug` pasa | PASA (build local de Toms en `efc154b`) |
| TC-2 | `FileCipherTest` (incluye entrada corta) | PASA (nube, `core:security` 14/14) |

Resultado: 2/2 PASA.
