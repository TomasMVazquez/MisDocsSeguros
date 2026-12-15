# Pruebas de HU-7: Accesibilidad base

- Historia: docs/historias/INI-1.md (HU-7) · rama `HU-7-accesibilidad-base` → `sprint/04`
- Ejecutado por: QA, 2026-12-08
- Evidencias: `AccessibilityPolicyTest` en verde en la nube (kotlinc + JUnit, 5/5); compilación local `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug` en verde (Toms, 2026-12-08); capturas del emulador de Toms (2026-12-08, tema oscuro, español, letra pequeña/media/máxima con tamaño de pantalla máximo); revisión `docs/specs/HU-7-accesibilidad/review.md` sin bloqueantes.

| Caso | Criterio | Pasos | Resultado esperado | Resultado obtenido |
| --- | --- | --- | --- | --- |
| TC-1 | 1 · Letra al 150 % | Ajustes > Pantalla > Tamaño de fuente al 150 %; abrir la app en vertical y en horizontal | Ningún texto cortado ni superpuesto (barra superior, título y mensaje del estado vacío) | PASA en vertical (emulador de Toms, 2026-12-08: título, estado vacío y mensaje completos, sin cortes). Horizontal PASA (emulador, letra y pantalla al máximo: el mensaje sigue al desplazar, sin superposiciones; Toms, 2026-12-08) |
| TC-2 | 1 · Datos de prueba 100 % y 200 % | Repetir TC-1 con la letra al 100 % y al 200 % | Igual que TC-1. Si el título «MisDocsSeguros» se corta al 200 %, se corrige en esta historia (spec, cambio 4) | PASA en vertical (emulador, letra máxima y tamaño de pantalla máximo: «MisDocsSeguros» completo; el cambio 4 no hace falta). Horizontal PASA (el contenido se desplaza y se lee entero) |
| TC-3 | 2 · TalkBack | Activar TalkBack y recorrer la pantalla deslizando | «MisDocsSeguros, encabezado»; después el estado vacío en una sola parada («título, mensaje, encabezado»: el bloque agrupado conserva la marca de encabezado); nada «sin etiqueta» | PASA (Toms, emulador, 2026-12-08: «lo toma todo como un bloque y lo lee completo»; el encabezado «MisDocsSeguros» también se lee bien; ningún elemento mudo ni «sin etiqueta») |
| TC-4 | 3 · Zona táctil ≥ 48 dp | Sin botones en la pantalla hoy. Revisión de código + `AccessibilityPolicyTest` (no se desactiva el tamaño mínimo) + `accessibilityClick` con `minimumInteractiveComponentSize()`. Opcional: Accessibility Scanner | Ningún elemento pulsable por debajo de 48 dp | PASA por código y prueba de política (la pantalla no tiene elementos pulsables) |

## Defectos

Ninguno por ahora.

## Resultado

HU-7 APROBADA en QA: 4/4 casos pasan (0 pendientes, 0 fallos). Pendiente la fusión en `sprint/04` con la aprobación de Toms.
