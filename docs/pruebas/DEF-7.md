# Pruebas de DEF-7: tests de `RoomDocumentRepository` con rutas `.enc`

- Origen: 7 de 64 tests de `:feature:library:data` fallaban en `efc154b`.
- Rama `DEF-7-tests-filestorage-enc` → `sprint/09` (PR 52, fusionado en `0442d53`).
- Causa: los tests esperaban rutas sin `.enc` y comparaban bytes en claro. La spec de HU-26 (§3c) fija `<nombre>.enc`. Además `openDocument` no comprobaba que el archivo de una imagen existiera (regresión frente a pre-HU-26): ahora devuelve `NOT_FOUND`.
- Aviso de opt-in de `ExperimentalCoroutinesApi` resuelto.

| Caso | Criterio | Resultado obtenido |
| --- | --- | --- |
| TC-1 | `:feature:library:data` 64/64 | PASA (nube 90/90 con los tests de la capa; build local de Toms en `0442d53`) |

Resultado: 1/1 PASA.
