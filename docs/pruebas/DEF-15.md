# QA (a): DEF-15, DEF-16 y DEF-17 (flujo de compartir)

| Defecto | Caso | Evidencia | Estado |
| :-- | :-- | :-- | :-- |
| DEF-15 | Al preparar el archivo (biblioteca, selección, visor, marca de agua) no se puede tocar nada: capa modal con progreso que consume los toques | `SharePreparingOverlay` en las tres pantallas | PENDIENTE (manual, Toms) |
| DEF-15 | «Atrás» (flecha y gesto) no hace nada mientras se prepara | Tests nuevos `when going back / tapping back / closing the selection` en los tres ViewModel; `BackHandler {}` en la capa | RED en 9a4a49f (3 tests fallan), GREEN con el arreglo (JVM en cloud); manual PENDIENTE |
| DEF-16 | Tras compartir con marca de agua y volver a la app, se sale de la pantalla de marca de agua a la anterior | Test `given a share was launched, when the screen resumes, then it navigates back once` | Test PENDIENTE (local); manual PENDIENTE |
| DEF-16 | Sin compartir, volver a la pantalla no la cierra | Test `given no share was launched, when the screen resumes, then it does not navigate back` | GREEN (JVM en cloud) |
| DEF-17 | Tras enviar con Teams, ¿vuelve a la app? | Ver nota | Sin cambio de código |

## Nota DEF-17
`ShareCompat.IntentBuilder.startChooser()` lanza el selector del sistema desde nuestra actividad y sin `NEW_TASK`; `MainActivity` no declara `launchMode` ni `taskAffinity`. Lo que pasa al enviar lo decide la app destino: Teams (como WhatsApp) se queda en su propia conversación tras enviar y no devuelve el control. Android no avisa de que el envío terminó (el `IntentSender` del selector solo dice qué app se eligió), así que la app no puede forzar el regreso. El usuario vuelve con «Atrás» o desde recientes, y entonces DEF-16 cierra la pantalla de marca de agua.

Cloud JVM: Watermark 24/24 (RED 2 fallos), Viewer 26/26 (RED 1), Library 99/99 (RED 1). Compose, Gradle y lint PENDIENTE (local).
