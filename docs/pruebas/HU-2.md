# Pruebas de HU-2: Pantalla de inicio

- Historia: docs/historias/INI-1.md (HU-2) · PR #15 (rama `HU-2-pantalla-de-inicio` → `sprint/03`)
- Ejecutado por: QA, 2026-12-08
- Evidencias: compilación local `./gradlew testDebugUnitTest lintDebug assembleDebug` en verde (Toms, 2026-12-08); app probada en el móvil (Toms, 2026-12-08: «todo perfecto»: claro y oscuro, español e inglés, giro y cambio de modo con la app abierta); revisión `docs/specs/HU-2-pantalla-inicio/review.md` sin bloqueantes; pruebas de política (`ThemeTokensPolicyTest`, `TranslationsPolicyTest`, `HardcodedTextPolicyTest`) en verde en local y en la nube (kotlinc + JUnit, 5/5).
- La CI no corre en el PR de la historia (por diseño); corre en el PR `sprint/03 → develop`.

| Caso | Criterio | Pasos | Resultado esperado | Resultado obtenido |
| --- | --- | --- | --- | --- |
| TC-1 | 1 · Pantalla de inicio con el nombre y el estado vacío | Instalar y abrir la app; comparar con «Biblioteca vacía» de `docs/design/preview.html` | Barra con «MisDocsSeguros», ilustración de carpeta, «Aún no tienes documentos» y el mensaje del diseño (en inglés con el móvil en inglés) | PASA (Toms, móvil, 2026-12-08. Código: `AppNavigationHost` arranca en `LibraryKey`; `LibraryScreen` con `TopAppBar(app_name)` y `EmptyState` con `library_empty_title`/`library_empty_message` en `values` y `values-es`. Sin chips ni botones, por decisión de Toms) |
| TC-2 | 2 · Giro y modo oscuro sin perder estado ni errores | Con la app abierta, girar el móvil y cambiar a modo oscuro y volver | La pantalla sigue igual, con los colores del modo, sin cierres | PASA (Toms, móvil, 2026-12-08. Código: pantalla sin estado propio, pila con `rememberNavBackStack`; contenido desplazable y centrado, sin cortes en horizontal) |

## Defectos

Ninguno.

## Resultado

HU-2 APROBADA en QA: 2/2 casos pasan (0 pendientes, 0 fallos). Fusionado en `sprint/03` con la aprobación de Toms (PR #15, e164e55, 2026-12-08).
