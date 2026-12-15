# Pruebas de HU-6: App en español e inglés

- Historia: docs/historias/INI-1.md (HU-6) · PR #14 (rama `HU-6-espanol-e-ingles` → `sprint/03`)
- Ejecutado por: QA, 2026-12-08
- Evidencias: compilación local `./gradlew testDebugUnitTest lintDebug assembleDebug` en verde (Toms, 2026-12-08, sobre 3349f87); app probada en el móvil en español, inglés y francés (Toms, 2026-12-08: «todo ok»); revisión `docs/specs/HU-6-idiomas/review.md` sin bloqueantes; pruebas de política (`TranslationsPolicyTest`, `HardcodedTextPolicyTest`) compiladas con kotlinc y ejecutadas con JUnit 4 desde `app/` tras las mejoras de la revisión: 4/4 en verde.
- La CI no corre en el PR de la historia (por diseño); corre en el PR `sprint/03 → develop` (QA del sprint).

| Caso | Criterio | Pasos | Resultado esperado | Resultado obtenido |
| --- | --- | --- | --- | --- |
| TC-1 | 1 · Móvil en español | Configurar el móvil en español y abrir la app; revisar `values-es/` de cada módulo | Todos los textos en español | PASA (Toms, móvil, 2026-12-08. Hoy la pantalla solo muestra la marca `MisDocsSeguros`, no traducible; los textos de error de `:core:ui` existen en `values-es` y `TranslationsPolicyTest` garantiza que cada texto traducible tiene versión en español) |
| TC-2 | 2 · Móvil en inglés | Configurar el móvil en inglés y abrir la app; revisar `values/` | Todos los textos en inglés | PASA (Toms, móvil, 2026-12-08; `values/` = inglés en `:core:ui` y `:app`) |
| TC-3 | 3 · Otro idioma → inglés | Configurar el móvil solo en francés y abrir la app; revisar `localeFilters` | Textos en inglés, sin textos de librerías en francés | PASA (Toms, móvil en francés, 2026-12-08; `androidResources.localeFilters = en, es` en `app/build.gradle.kts`, aceptado por AGP 9.5.3 en la compilación local) |
| TC-4 | 4 · Sin textos escritos a mano | Ejecutar `HardcodedTextPolicyTest` y `TranslationsPolicyTest`; buscar literales en `Text(`, `contentDescription =`… en `src/main` | Ningún texto de pantalla en Kotlin; todos en recursos | PASA (las dos pruebas en verde en local con Gradle y en la nube con JUnit; la prueba del detector cubre literales, recursos, cadenas vacías, `label` de animaciones y previews; mutación: una cadena sin traducción hace fallar `TranslationsPolicyTest`) |

Comprobaciones opcionales (sugeridas por la revisión, no bloquean): con la lista de idiomas del móvil «inglés, español» la app debe salir en inglés, y con «francés, español», en español (aclaración del criterio 3 en la spec). Se pueden repetir en el QA del sprint, cuando HU-2 añada textos traducibles visibles.

## Defectos

Ninguno.

## Resultado

HU-6 APROBADA en QA: 4/4 casos pasan (0 pendientes, 0 fallos). Fusionado en `sprint/03` con la aprobación de Toms (PR #14, b6768e8, 2026-12-08). Las mejoras de la revisión solo tocan pruebas JVM de `app/src/test` y documentación; Gradle las ejecutará en la CI del PR `sprint/03 → develop`.
