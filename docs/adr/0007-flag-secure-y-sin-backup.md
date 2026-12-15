# ADR-0007: FLAG_SECURE y sin copia de seguridad del sistema
- Estado: Aceptado — decisión de Toms el 2026-12-05 (se aceptan las capturas bloqueadas)
- Contexto: INI-2 exige ocultar el contenido en la vista de apps recientes; la nube queda fuera del MVP.
- Decisión: `FLAG_SECURE` en la ventana principal; `android:allowBackup="false"` y reglas de extracción de datos que excluyen todo.
- Consecuencias: el contenido no aparece en recientes, pero tampoco se pueden hacer capturas de pantalla dentro de la app (también protege los documentos). Los datos no se copian a Google Drive ni a un móvil nuevo; coherente con la clave del Keystore, que tampoco se transfiere.
- Excepción (HU-38, Toms 2026-12-15): la versión de depuración (`FLAG_DEBUGGABLE`) no pone `FLAG_SECURE`, para poder hacer las capturas de la ficha de la tienda; la versión de lanzamiento lo sigue poniendo antes de `setContent`.
