# Pruebas de DEF-20: volver de la cámara pedía el desbloqueo

- Origen: en la prueba del sprint 16, Toms vio que al volver de sacar una foto la app pedía el desbloqueo; al ser un flujo interno no debe pedirlo (regla de DEF-11: no bloquear al volver de pantallas del sistema que abre la propia app).
- Causa probable: la petición del permiso de cámara en la biblioteca no avisaba a `AppLock` (los otros lanzadores sí: cámara, selectores, Ajustes, compartir, navegador). Si el diálogo del permiso detiene la actividad, al volver se bloqueaba. No se pudo reproducir en la nube.
- Fix: `LibraryScreen` avisa antes de pedir el permiso. Además `AppLock.onResumed()` (desde `MainActivity.onResume`) descarta el aviso si el lanzamiento no detuvo la actividad, para que no se trague una salida real a segundo plano más tarde.
- Revisados todos los lanzadores (Library, Pages, Viewer, Settings, Watermark): todos avisan.
- Rama `DEF-20-no-bloquear-al-volver-de-camara` → `sprint/16`.

| Caso | Criterio | Resultado obtenido |
| --- | --- | --- |
| TC-1 | Primera foto (con permiso de cámara por conceder): conceder, sacar la foto y volver no pide desbloqueo | PENDIENTE (Toms, móvil) |
| TC-2 | Foto con permiso ya concedido: volver no pide desbloqueo | PENDIENTE (Toms, móvil) |
| TC-3 | Añadir página desde «Escanear»/páginas con la cámara: volver no pide desbloqueo | PENDIENTE (Toms, móvil) |
| TC-4 | Tras volver de la cámara, salir de la app a segundo plano y volver pide el desbloqueo | PASA (automático: `AppLockTest`) |
| TC-5 | Un diálogo del sistema que no detiene la actividad no impide bloquear en una salida posterior | PASA (automático: `AppLockTest`) |

Limitación conocida: si el usuario sale a segundo plano mientras el diálogo del permiso sigue abierto, esa salida cuenta como la del lanzamiento y no bloquea (igual que con los demás lanzadores); no tiene arreglo barato.
