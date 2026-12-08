# Pruebas de HU-4: Medir la estabilidad sin enviar datos a terceros

- Historia: docs/historias/INI-1.md (HU-4) · rama `HU-4-medir-estabilidad` → `sprint/04`
- Ejecutado por: QA, 2026-12-08
- Historia en PR #20.
- Evidencias: `ThirdPartySdkPolicyTest` RED (4/4 `NotImplementedError`) → GREEN (4/4) en la nube (kotlinc + JUnit), y otra vez 4/4 tras las mejoras de la revisión; compilación local `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug` en verde (Toms, 2026-12-08); revisión `docs/specs/HU-4-estabilidad/review.md` sin bloqueantes.

| Caso | Criterio | Pasos | Resultado esperado | Resultado obtenido |
| --- | --- | --- | --- | --- |
| TC-1 | 1 · Sin SDK de analítica, crash reporting ni publicidad | `ThirdPartySdkPolicyTest` sobre `libs.versions.toml` y todos los `*.gradle.kts`; revisar el catálogo | Ninguna dependencia ni plugin prohibido | PASA (la prueba recorre los archivos reales, también `build-logic`; en verde en la nube y en la compilación local de Toms) |
| TC-2 | 2 · Tasa de crashes en Android vitals | Con la app en la pista de prueba interna, abrir Play Console → Supervisar y mejorar → Android vitals | Se ve la tasa de crashes percibida por el usuario | PENDIENTE hasta la primera subida a prueba interna (INI-6) |
| TC-3 | 3 · README | Leer la sección «Estabilidad» del README | Explica dónde consultar la tasa y el objetivo ≥ 99,5 % de sesiones sin crashes | PASA |

## Defectos

Ninguno.

## Resultado

HU-4 APROBADA en QA con 2/3 casos (TC-1, TC-3) y TC-2 PENDIENTE. Decisión de Toms (2026-12-08): HU-4 cuenta como hecha en el sprint 4 con TC-2 PENDIENTE; se ejecuta tras la primera subida a prueba interna (INI-6).
