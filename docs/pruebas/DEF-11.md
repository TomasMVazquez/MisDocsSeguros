# Pruebas de DEF-11: el selector de archivos volvía a pedir la huella

- Origen: en la prueba manual, al elegir un PDF en el selector del sistema y volver, la app pedía la huella y el documento no se añadía.
- Causa: `onStop` marcaba la app en segundo plano mientras el selector estaba abierto; al volver `AppLock` bloqueaba y la biblioteca se desmontaba antes de recibir el archivo.
- Decisión de Toms (2026-12-11): al volver de un selector que abre la propia app no se pide huella; el resto de casos mantiene desbloquear siempre al volver.
- Rama `DEF-11-selector-pdf` → `sprint/10` (PR 59, fusionado en `b7b0795`).
- Fix: `AppLock.onExternalLaunch()`; `LocalExternalActivityLaunches` (`:core:ui`) lo avisa desde `LibraryScreen` antes de lanzar el selector de foto o de archivo; `MainActivity` lo provee.

| Caso | Criterio | Resultado obtenido |
| --- | --- | --- |
| TC-1 | Añadir un PDF desde «Importar de archivos» no pide huella al volver y el documento se añade | PASA (prueba conjunta sprint/10 en `b195be5`, Toms, 2026-12-11) |
| TC-2 | Tras volver del selector, salir de la app y volver pide el desbloqueo | PASA (automático: `AppLockTest`, el selector ya volvió y una salida posterior bloquea) |

Resultado: 2/2 PASA.
