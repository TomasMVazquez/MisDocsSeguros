# Pruebas de DEF-9: revisión de bienvenida y Ajustes (HU-28)

- Origen: Reviewer en contexto limpio sobre PR 56 (`eb7c757`), MEJORAs, fusionado en `sprint/10` (`59f8fef`).
- Compilación local de Toms sobre `eb7c757`: `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug` en verde.
- Pruebas automáticas en la nube (JVM): `WelcomeViewModelTest` (5/5 con el caso sin bloqueo), `SettingsViewModelTest` (6/6 con el caso sin bloqueo).

| Cambio | Evidencia |
| --- | --- |
| Banner de MainActivity sin doble negación | Código; decisión directa por `lockEnabled` |
| `AppLockViewModel.settings` sin cast | Código; `Flow` es covariante |
| Doble toque en la bienvenida ignorado tras la primera acción | Código (`finishing`); sin test propio |
| Activar el desbloqueo sin bloqueo de pantalla no hace nada (bienvenida y Ajustes) | `given the notice step and no screen lock…` y `given the notice is shown and no screen lock…` |
| KDoc que repetía el nombre quitado | Código |
| `UnlockAvailability` movido a `screens/unlock/components` | Código |
| `WelcomeStep` en su archivo | Código |
| `AppLock.bannerFor` eliminado (sin uso) | `AppLockTest` sin los 3 casos de banner |

Compilación local de Toms sobre `sprint/10` (`b195be5`) en verde; prueba conjunta PASA.
