# Pruebas de DEF-10: biblioteca nativa de SQLCipher sin cargar

- Origen: en la prueba manual de HU-27 la app se cerraba al migrar con `UnsatisfiedLinkError: No implementation found for ... SQLiteConnection.nativeOpen`.
- Causa: sqlcipher-android 4.21 registra sus métodos JNI en `JNI_OnLoad` de `libsqlcipher.so` y nada la carga por sí mismo (sin `loadLibrary` en sus clases).
- Rama `DEF-10-cargar-sqlcipher` → `sprint/10` (PR 58, fusionado en `6510897`).
- Fix: `System.loadLibrary("sqlcipher")` en `MisDocsSegurosApp.onCreate`, antes de abrir cualquier base de datos (migración y Room).

| Caso | Criterio | Resultado obtenido |
| --- | --- | --- |
| TC-1 | La app arranca y la migración abre la base | PASA (prueba conjunta sprint/10 en `b195be5`, Toms, 2026-12-11; el log muestra la carga de `libsqlcipher.so`) |

Sin test JVM posible (depende de la biblioteca nativa). Resultado: 1/1 PASA.
