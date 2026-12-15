# Pruebas de DEF-13: migración de la base cifrada

- Origen: en la prueba manual de HU-27, `ATTACH ... KEY` fallaba con `cannot open file .../library.db.encrypted` (errno 2) y SQLite dejaba la clave hexadecimal en logcat con la sentencia fallida.
- Causa del ENOENT: la conexión en claro se abría sin `CREATE_IF_NECESSARY`; ATTACH hereda esas banderas y no puede crear la copia.
- Rama `DEF-13-attach-sqlcipher` → `sprint/10` (PR 61, fusionado en `b195be5`).
- Fix: `CREATE_IF_NECESSARY` en la apertura (`729f95a`); sin `ATTACH ... KEY`: la copia se abre con la clave por API y se copian esquema, filas, `sqlite_sequence` y `user_version` tabla a tabla en una transacción (`ee48ae1`); tipo explícito en el `UPDATE` de `sqlite_sequence` (`9438215`); el plan de copia (orden de tablas, filtrado de `sqlite_`, quoting, inserción) pasa a `SchemaCopyPlan` con 4 pruebas para volver a superar el 70 % global de Kover (`38ea33d`, `22b6dcf`).
- Decisión de Toms (2026-12-11): copiar tabla a tabla para que la clave no viaje en ninguna sentencia SQL.

| Caso | Criterio | Resultado obtenido |
| --- | --- | --- |
| TC-1 | La migración de la base con 10 documentos y 3 categorías termina y todo aparece | PASA (prueba conjunta sprint/10 en `b195be5`, Toms, 2026-12-11) |
| TC-2 | La clave no viaja en ninguna sentencia SQL | PASA (revisión del código: en `SqlCipherDatabaseStore` la clave solo pasa por `openDatabase`; la prueba conjunta en `b195be5` no mostró fallos de migración) |
| TC-3 | `koverVerify` supera el 70 % global | PASA (build local de Toms sobre `22b6dcf`) |
| TC-4 | `SchemaCopyPlanTest` | PASA (nube: 4/4) |

Resultado: 4/4 PASA.
